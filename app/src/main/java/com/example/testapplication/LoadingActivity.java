package com.example.testapplication;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.util.Log;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;

public class LoadingActivity extends AppCompatActivity {

    String API_URL = "https://pwv46yjzrxsi3qji6exyluydla0yzbfg.lambda-url.us-east-1.on.aws";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_loading);

        fetchJobs();
    }

    private void fetchJobs() {

        new Thread(() -> {

            try {

                SharedPreferences prefs =
                        getSharedPreferences("UserSession", MODE_PRIVATE);

                String email = prefs.getString("email", "");
                String name = prefs.getString("name", "");
                String degree = prefs.getString("degree", "");
                String branch = prefs.getString("branch", "");
                String degreeStatus = prefs.getString("degreeStatus", "");

                JSONArray skills =
                        new JSONArray(prefs.getString("skills", "[]"));

                JSONArray interests =
                        new JSONArray(prefs.getString("interests", "[]"));

                JSONArray tools =
                        new JSONArray(prefs.getString("tools", "[]"));

                boolean forceRegenerate =
                        getIntent().getBooleanExtra("forceRegenerate", false);

                URL url = new URL(API_URL);

                HttpURLConnection conn =
                        (HttpURLConnection) url.openConnection();

                conn.setRequestMethod("POST");
                conn.setRequestProperty("Content-Type", "application/json");
                conn.setConnectTimeout(60000);
                conn.setReadTimeout(60000);
                conn.setDoOutput(true);

                JSONObject body = new JSONObject();

                body.put("email", email);
                body.put("name", name);
                body.put("degree", degree);
                body.put("branch", branch);
                body.put("degreeStatus", degreeStatus);
                body.put("skills", skills);
                body.put("interests", interests);
                body.put("tools", tools);
                body.put("forceRegenerate", forceRegenerate);

                OutputStream os = conn.getOutputStream();
                os.write(body.toString().getBytes("UTF-8"));
                os.flush();
                os.close();

                int responseCode = conn.getResponseCode();

                BufferedReader reader;

                if (responseCode >= 200 && responseCode < 300) {

                    reader = new BufferedReader(
                            new InputStreamReader(conn.getInputStream())
                    );

                } else {

                    reader = new BufferedReader(
                            new InputStreamReader(conn.getErrorStream())
                    );
                }

                StringBuilder result = new StringBuilder();
                String line;

                while ((line = reader.readLine()) != null) {
                    result.append(line);
                }

                reader.close();

                Log.d("API_RESPONSE", result.toString());

                if (responseCode >= 200 && responseCode < 300) {

                    JSONObject response =
                            new JSONObject(result.toString());

                    JSONArray roles =
                            response.getJSONArray("career_roles");

                    // 🔥 Save roles locally
                    SharedPreferences.Editor editor =
                            getSharedPreferences("UserSession", MODE_PRIVATE).edit();

                    editor.putString("career_roles", roles.toString());
                    editor.apply();

                    Intent intent =
                            new Intent(LoadingActivity.this, JobList.class);

                    intent.putExtra("roles", roles.toString());

                    runOnUiThread(() -> {

                        startActivity(intent);
                        finish();

                    });

                } else {

                    runOnUiThread(() ->
                            Toast.makeText(
                                    LoadingActivity.this,
                                    "Server error: " + responseCode,
                                    Toast.LENGTH_LONG
                            ).show());
                }

            } catch (Exception e) {

                e.printStackTrace();

                runOnUiThread(() ->
                        Toast.makeText(
                                LoadingActivity.this,
                                "Failed to fetch roles",
                                Toast.LENGTH_LONG
                        ).show());
            }

        }).start();
    }
}