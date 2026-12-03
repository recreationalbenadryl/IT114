package com.example.bigintclient;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;

import androidx.appcompat.app.AppCompatActivity;

public class MainActivity extends AppCompatActivity {

    public static final String EXTRA_HOST = "com.example.bigintclient.HOST";
    public static final String EXTRA_PORT = "com.example.bigintclient.PORT";

    private EditText hostText;
    private EditText portText;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        hostText = findViewById(R.id.hostText);
        portText = findViewById(R.id.portText);
        Button connectButton = findViewById(R.id.connectButton);

        connectButton.setOnClickListener(v -> connect());
    }

    private void connect() {
        String host = hostText.getText().toString().trim();
        String portString = portText.getText().toString().trim();

        if (host.isEmpty()) {
            hostText.setError(getString(R.string.error_host));
            return;
        }

        int port;
        try {
            port = Integer.parseInt(portString);
        } catch (NumberFormatException e) {
            port = -1;
        }
        if (port < 1 || port > 65535) {
            portText.setError(getString(R.string.error_port));
            return;
        }

        Intent intent = new Intent(this, CommunicateActivity.class);
        intent.putExtra(EXTRA_HOST, host);
        intent.putExtra(EXTRA_PORT, port);
        startActivity(intent);
    }
}
