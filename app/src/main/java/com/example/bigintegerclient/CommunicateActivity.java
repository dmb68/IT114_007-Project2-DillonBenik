package com.example.bigintegerclient;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.EditText;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.Socket;
import java.util.Scanner;

public class CommunicateActivity extends AppCompatActivity {

    private Socket socket = null;
    private Scanner in = null;
    private PrintWriter out = null;
    private TextView tv = null;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_communicate);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });
        String hostname;
        int port;
        Intent intent;
        tv = (TextView) findViewById(R.id.text_main);

        // get socket data from intent
        intent = getIntent();
        hostname = intent.getStringExtra("HOST_NAME");
        port = intent.getIntExtra("PORT", 4000);

        try {
            // create socket
            socket = new Socket(hostname, port);

            // setup streams
            in = new Scanner(new InputStreamReader(socket.getInputStream()));
            out = new PrintWriter(socket.getOutputStream(), true);

            // feedback
            tv.setText("Connected to server.");
        }
        catch (IOException e) {
            // feedback
            tv.setText("Socket Errror: " + e.toString());
            socket = null;
        }
    }

    public void processInput(View view){
        EditText etOp;
        EditText etInt1;
        EditText etInt2;
        String op;
        String int1;
        String int2;
        String result;

        if (socket == null){
            tv.setText("Not connected.");
        }
        else {
            // get input from user
            etOp = (EditText) findViewById(R.id.edit_operation);
            etInt1 = (EditText) findViewById(R.id.edit_int1);
            etInt2 = (EditText) findViewById(R.id.edit_int2);

            op = etOp.getText().toString();
            int1 = etInt1.getText().toString();
            int2 = etInt2.getText().toString();

            // send data
            out.print(op + "\n" + int1 + "\n" + int2 + "\n");
            out.flush();

            // receive data
            result = in.nextLine();

            // display data
            tv.setText(result);

            // close all
            try { socket.close();}
            catch (IOException e){}
            in.close();
            out.close();
            socket = null;
        }
    }
}