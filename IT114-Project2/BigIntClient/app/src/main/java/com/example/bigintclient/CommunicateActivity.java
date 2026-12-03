package com.example.bigintclient;

import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.InetSocketAddress;
import java.net.Socket;

public class CommunicateActivity extends AppCompatActivity {

    private static final int CONNECT_TIMEOUT_MS = 10000;
    private static final int READ_TIMEOUT_MS = 30000;

    private Socket socket;
    private BufferedReader in;
    private PrintWriter out;

    private String host;
    private int port;

    private TextView statusText;
    private EditText operationText;
    private EditText num1Text;
    private EditText num2Text;
    private TextView resultText;
    private Button sendButton;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_communicate);

        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }

        statusText = findViewById(R.id.statusText);
        operationText = findViewById(R.id.operationText);
        num1Text = findViewById(R.id.num1Text);
        num2Text = findViewById(R.id.num2Text);
        resultText = findViewById(R.id.resultText);
        sendButton = findViewById(R.id.sendButton);
        Button backButton = findViewById(R.id.backButton);

        host = getIntent().getStringExtra(MainActivity.EXTRA_HOST);
        port = getIntent().getIntExtra(MainActivity.EXTRA_PORT, -1);

        sendButton.setOnClickListener(v -> sendRequest());
        backButton.setOnClickListener(v -> finish());

        openConnection();
    }

    @Override
    public boolean onSupportNavigateUp() {
        finish();
        return true;
    }

    private void openConnection() {
        statusText.setText(getString(R.string.status_connecting, host, port));
        new Thread(() -> {
            try {
                Socket s = new Socket();
                s.connect(new InetSocketAddress(host, port), CONNECT_TIMEOUT_MS);
                s.setSoTimeout(READ_TIMEOUT_MS);
                socket = s;
                in = new BufferedReader(new InputStreamReader(s.getInputStream()));
                out = new PrintWriter(s.getOutputStream(), true);
                runOnUiThread(() -> {
                    statusText.setText(getString(R.string.status_connected, host, port));
                    sendButton.setEnabled(true);
                });
            } catch (IOException e) {
                closeConnection();
                runOnUiThread(() -> statusText.setText(getString(R.string.status_failed, e.getMessage())));
            }
        }).start();
    }

    private void sendRequest() {
        String operation = operationText.getText().toString();
        String num1 = num1Text.getText().toString();
        String num2 = num2Text.getText().toString();

        sendButton.setEnabled(false);
        statusText.setText(R.string.status_sending);

        new Thread(() -> {
            String result;
            try {
                out.println(operation);
                out.println(num1);
                out.println(num2);
                result = in.readLine();
                if (result == null) {
                    result = getString(R.string.no_response);
                }
            } catch (IOException e) {
                result = getString(R.string.status_failed, e.getMessage());
            }
            closeConnection();
            String finalResult = result;
            runOnUiThread(() -> {
                resultText.setText(finalResult);
                statusText.setText(R.string.status_disconnected);
            });
        }).start();
    }

    private void closeConnection() {
        try {
            if (socket != null) {
                socket.close();
            }
        } catch (IOException ignored) {
        }
        socket = null;
        in = null;
        out = null;
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        new Thread(this::closeConnection).start();
    }
}
