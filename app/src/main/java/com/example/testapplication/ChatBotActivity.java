package com.example.testapplication;

import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.ArrayList;

public class ChatBotActivity extends AppCompatActivity {

    RecyclerView chatRecycler;
    EditText etMessage;
    Button btnSend;

    ArrayList<ChatMessage> messages =
            new ArrayList<>();

    ChatMessageAdapter adapter;

    String API_URL =
            "https://mlxgfqifpmqoubxk2bfva7plj40uwwdz.lambda-url.us-east-1.on.aws/";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_chat_bot);

        chatRecycler = findViewById(R.id.chatRecycler);
        etMessage = findViewById(R.id.etMessage);
        btnSend = findViewById(R.id.btnSend);

        chatRecycler.setLayoutManager(
                new LinearLayoutManager(this));

        adapter =
                new ChatMessageAdapter(messages);

        chatRecycler.setAdapter(adapter);

        // Welcome message

        messages.add(
                new ChatMessage(
                        "Hello! I'm your AI Career Mentor 🚀",
                        false
                )
        );

        adapter.notifyDataSetChanged();

        btnSend.setOnClickListener(v -> {

            String msg =
                    etMessage.getText()
                            .toString()
                            .trim();

            if(msg.isEmpty()) return;

            sendMessage(msg);

            etMessage.setText("");
        });
    }

    private void sendMessage(String message){

        messages.add(
                new ChatMessage(message,true)
        );

        adapter.notifyItemInserted(
                messages.size()-1
        );

        chatRecycler.scrollToPosition(
                messages.size()-1
        );

        new Thread(() -> {

            try {

                SharedPreferences prefs =
                        getSharedPreferences(
                                "UserSession",
                                MODE_PRIVATE
                        );

                JSONObject body =
                        new JSONObject();

                body.put(
                        "email",
                        prefs.getString("email","")
                );

                body.put(
                        "message",
                        message
                );

                body.put(
                        "selectedRole",
                        "Machine Learning Engineer"
                );

                body.put(
                        "degree",
                        prefs.getString("degree","")
                );

                body.put(
                        "branch",
                        prefs.getString("branch","")
                );

                body.put(
                        "degreeStatus",
                        prefs.getString(
                                "degreeStatus",
                                ""
                        )
                );

                body.put(
                        "skills",
                        new JSONArray(
                                prefs.getString(
                                        "skills",
                                        "[]"
                                )
                        )
                );

                body.put(
                        "interests",
                        new JSONArray(
                                prefs.getString(
                                        "interests",
                                        "[]"
                                )
                        )
                );

                URL url = new URL(API_URL);

                HttpURLConnection conn =
                        (HttpURLConnection)
                                url.openConnection();

                conn.setRequestMethod("POST");

                conn.setRequestProperty(
                        "Content-Type",
                        "application/json"
                );

                conn.setDoOutput(true);

                OutputStream os =
                        conn.getOutputStream();

                os.write(
                        body.toString().getBytes()
                );

                os.flush();
                os.close();

                BufferedReader reader =
                        new BufferedReader(
                                new InputStreamReader(
                                        conn.getInputStream()
                                )
                        );

                StringBuilder result =
                        new StringBuilder();

                String line;

                while((line = reader.readLine()) != null){

                    result.append(line);
                }

                reader.close();

                JSONObject response =
                        new JSONObject(
                                result.toString()
                        );

                String reply =
                        response.getString("reply");

                runOnUiThread(() -> {

                    messages.add(
                            new ChatMessage(
                                    reply,
                                    false
                            )
                    );

                    adapter.notifyItemInserted(
                            messages.size()-1
                    );

                    chatRecycler.scrollToPosition(
                            messages.size()-1
                    );
                });

            } catch (Exception e){

                e.printStackTrace();

                runOnUiThread(() ->

                        Toast.makeText(
                                ChatBotActivity.this,
                                "Failed to get AI response",
                                Toast.LENGTH_LONG
                        ).show()
                );
            }

        }).start();
    }
}