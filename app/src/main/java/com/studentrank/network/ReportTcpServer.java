package com.studentrank.network;

import com.studentrank.model.ClassStatistics;
import com.studentrank.model.StudentPerformance;
import com.studentrank.report.ClassRankingReport;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.function.Supplier;

/**
 * Lightweight local TCP server serving live StudentRank performance data over sockets.
 * Demonstrates Lab 10 (ServerSocket, Socket, BufferedReader, PrintWriter).
 */
public class ReportTcpServer {
    public static final int DEFAULT_PORT = 5050;

    private final Supplier<ClassStatistics> statisticsSupplier;
    private volatile boolean running = false;
    private ServerSocket serverSocket;
    private Thread acceptThread;

    public ReportTcpServer(Supplier<ClassStatistics> statisticsSupplier) {
        this.statisticsSupplier = statisticsSupplier;
    }

    public synchronized int start(int preferredPort) throws IOException {
        if (running && serverSocket != null && !serverSocket.isClosed()) {
            return serverSocket.getLocalPort();
        }
        try {
            serverSocket = new ServerSocket(preferredPort);
        } catch (IOException ex) {
            serverSocket = new ServerSocket(0);
        }
        running = true;
        acceptThread = new Thread(this::acceptLoop, "SR-TcpServer");
        acceptThread.setDaemon(true);
        acceptThread.start();
        return serverSocket.getLocalPort();
    }

    private void acceptLoop() {
        while (running && serverSocket != null && !serverSocket.isClosed()) {
            try {
                Socket client = serverSocket.accept();
                Thread worker = new Thread(() -> handleClient(client), "SR-TcpClientHandler");
                worker.setDaemon(true);
                worker.start();
            } catch (IOException e) {
                if (running) {
                    // Socket closed during shutdown or transient accept error
                    break;
                }
            }
        }
    }

    private void handleClient(Socket client) {
        try (Socket socket = client;
             BufferedReader in = new BufferedReader(new InputStreamReader(socket.getInputStream()));
             PrintWriter out = new PrintWriter(socket.getOutputStream(), true)) {

            out.println("CONNECTED StudentRank TCP Report Server. Commands: SUMMARY | RANKINGS | TOPPER | BYE");
            String line;
            while ((line = in.readLine()) != null) {
                String cmd = line.trim().toUpperCase();
                if ("BYE".equals(cmd)) {
                    out.println("BYE");
                    out.println("END");
                    break;
                }
                ClassStatistics stats = statisticsSupplier.get();
                if ("SUMMARY".equals(cmd)) {
                    out.println(String.format("Students: %d | Evaluated: %d | Class Avg: %.2f%% | Pass: %d | Fail: %d",
                            stats.getTotalStudents(),
                            stats.getEvaluatedStudents(),
                            stats.getClassAveragePercentage(),
                            stats.getPassCount(),
                            stats.getFailCount()));
                } else if ("TOPPER".equals(cmd)) {
                    if (stats.getToppers().isEmpty()) {
                        out.println("No class topper available yet.");
                    } else {
                        for (StudentPerformance topper : stats.getToppers()) {
                            out.println(String.format("Topper: %s (%s) - %.2f%% [%s]",
                                    topper.getStudent().getName(),
                                    topper.getStudent().getUsn(),
                                    topper.getPercentage(),
                                    topper.getGrade()));
                        }
                    }
                } else if ("RANKINGS".equals(cmd)) {
                    String report = new ClassRankingReport().generateReport(stats);
                    for (String reportLine : report.split("\\R")) {
                        out.println(reportLine);
                    }
                } else {
                    out.println("Unknown command. Use SUMMARY, RANKINGS, TOPPER, or BYE.");
                }
                out.println("END");
            }
        } catch (IOException ignored) {
            // Client disconnected
        }
    }

    public boolean isRunning() {
        return running && serverSocket != null && !serverSocket.isClosed();
    }

    public int getPort() {
        return serverSocket != null ? serverSocket.getLocalPort() : -1;
    }

    public synchronized void stop() {
        running = false;
        if (serverSocket != null) {
            try {
                serverSocket.close();
            } catch (IOException ignored) {
            }
            serverSocket = null;
        }
    }
}
