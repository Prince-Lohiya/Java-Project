package com.studentrank.network;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.InetSocketAddress;
import java.net.Socket;

/**
 * TCP client that queries a running ReportTcpServer over localhost or LAN.
 * Demonstrates Lab 10 (Socket, BufferedReader, PrintWriter).
 */
public class ReportTcpClient {

    public String sendCommand(String host, int port, String command) throws IOException {
        try (Socket socket = new Socket()) {
            socket.connect(new InetSocketAddress(host, port), 3000);
            socket.setSoTimeout(3000);

            BufferedReader in = new BufferedReader(new InputStreamReader(socket.getInputStream()));
            PrintWriter out = new PrintWriter(socket.getOutputStream(), true);

            // Read greeting line
            String greeting = in.readLine();

            StringBuilder response = new StringBuilder();
            if (greeting != null) {
                response.append(greeting).append("\n\n");
            }

            out.println(command);
            String line;
            while ((line = in.readLine()) != null) {
                if ("END".equals(line)) {
                    break;
                }
                response.append(line).append("\n");
            }

            out.println("BYE");
            return response.toString().trim();
        }
    }
}
