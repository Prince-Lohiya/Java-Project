package com.studentrank.ui;

import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.button.MaterialButton;
import com.studentrank.R;
import com.studentrank.db.StudentRepository;
import com.studentrank.model.ClassStatistics;
import com.studentrank.model.Student;
import com.studentrank.network.ReportTcpClient;
import com.studentrank.network.ReportTcpServer;
import com.studentrank.report.ReportHub;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * Generates polymorphic Class, Subject, and Individual reports (Lab 3 ReportHub)
 * and hosts an optional localhost TCP Report Server & Client (Lab 10).
 */
public class ReportsActivity extends AppCompatActivity {

    private StudentRepository repository;
    private Spinner spinnerStudent;
    private TextView tvReportOutput;
    private TextView tvTcpStatus;
    private TextView tvTcpResponse;
    private MaterialButton btnToggleServer;

    private List<Student> students = new ArrayList<>();
    private ReportTcpServer tcpServer;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_reports);

        repository = StudentRepository.getInstance(this);

        MaterialToolbar toolbar = findViewById(R.id.toolbarReports);
        toolbar.setNavigationOnClickListener(v -> finish());

        spinnerStudent = findViewById(R.id.spinnerReportStudent);
        tvReportOutput = findViewById(R.id.tvReportOutput);
        tvTcpStatus = findViewById(R.id.tvTcpServerStatus);
        tvTcpResponse = findViewById(R.id.tvTcpResponse);
        btnToggleServer = findViewById(R.id.btnToggleTcpServer);

        tcpServer = new ReportTcpServer(() -> repository.getClassStatistics());

        findViewById(R.id.btnShowClassReport).setOnClickListener(v -> showReport(0));
        findViewById(R.id.btnShowSubjectReport).setOnClickListener(v -> showReport(1));
        findViewById(R.id.btnShowIndividualReport).setOnClickListener(v -> showReport(2));

        btnToggleServer.setOnClickListener(v -> toggleServer());
        findViewById(R.id.btnQueryTcpRankings).setOnClickListener(v -> queryTcpServer());
    }

    @Override
    protected void onResume() {
        super.onResume();
        students = repository.getAllStudents();
        List<String> labels = new ArrayList<>();
        for (Student s : students) {
            labels.add(s.getDisplayLabel());
        }
        ArrayAdapter<String> adapter = new ArrayAdapter<>(
                this, android.R.layout.simple_spinner_dropdown_item, labels);
        spinnerStudent.setAdapter(adapter);
        showReport(0);
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (tcpServer != null) {
            tcpServer.stop();
        }
    }

    private void showReport(int index) {
        long selectedId = -1L;
        int pos = spinnerStudent.getSelectedItemPosition();
        if (pos >= 0 && pos < students.size()) {
            selectedId = students.get(pos).getDbId();
        }
        ClassStatistics stats = repository.getClassStatistics();
        ReportHub hub = new ReportHub(selectedId);
        Map<String, String> all = hub.generateAllReports(stats);
        List<String> values = new ArrayList<>(all.values());
        if (index >= 0 && index < values.size()) {
            tvReportOutput.setText(values.get(index));
        }
    }

    private void toggleServer() {
        if (tcpServer.isRunning()) {
            tcpServer.stop();
            tvTcpStatus.setText("Server stopped");
            btnToggleServer.setText("Start Server");
        } else {
            try {
                int port = tcpServer.start(ReportTcpServer.DEFAULT_PORT);
                tvTcpStatus.setText("Listening on localhost:" + port);
                btnToggleServer.setText("Stop Server");
            } catch (IOException e) {
                Toast.makeText(this, "TCP Server error: " + e.getMessage(), Toast.LENGTH_LONG).show();
            }
        }
    }

    private void queryTcpServer() {
        if (!tcpServer.isRunning()) {
            Toast.makeText(this, "Start the TCP server first", Toast.LENGTH_SHORT).show();
            return;
        }
        int port = tcpServer.getPort();
        new Thread(() -> {
            try {
                String reply = new ReportTcpClient().sendCommand("127.0.0.1", port, "TOPPER");
                runOnUiThread(() -> tvTcpResponse.setText(reply));
            } catch (IOException e) {
                runOnUiThread(() -> tvTcpResponse.setText("TCP Client Error: " + e.getMessage()));
            }
        }, "SR-TcpClientTester").start();
    }
}
