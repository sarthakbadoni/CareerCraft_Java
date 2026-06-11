package com.example.testapplication;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.os.Handler;
import android.view.View;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;

public class RoleSelection extends AppCompatActivity {

    RecyclerView recyclerRoles;
    ProgressBar progressBar;
    TextView tvLoading;

    ArrayList<String> roles = new ArrayList<>();

    Handler handler = new Handler();

    String[] loadingMessages = {
            "Analyzing your qualifications...",
            "Aligning roadmap to your level...",
            "Generating industry roadmap...",
            "Optimizing learning path...",
            "Finalizing roadmap..."
    };

    int loadingIndex = 0;

    Runnable loadingRunnable = new Runnable() {
        @Override
        public void run() {

            tvLoading.setText(loadingMessages[loadingIndex]);

            loadingIndex++;

            if (loadingIndex >= loadingMessages.length) {
                loadingIndex = 0;
            }

            handler.postDelayed(this, 3000);
        }
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {

        super.onCreate(savedInstanceState);

        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_role_selection);

        ViewCompat.setOnApplyWindowInsetsListener(
                findViewById(R.id.roleRoot),
                (v, insets) -> {

                    Insets systemBars =
                            insets.getInsets(WindowInsetsCompat.Type.systemBars());

                    v.setPadding(
                            systemBars.left,
                            systemBars.top,
                            systemBars.right,
                            systemBars.bottom
                    );

                    return insets;
                });

        recyclerRoles = findViewById(R.id.recyclerRoles);
        progressBar = findViewById(R.id.progressBar);
        tvLoading = findViewById(R.id.tvLoading);

        recyclerRoles.setLayoutManager(new LinearLayoutManager(this));

        loadRoles();
    }

    private void loadRoles() {

        try {

            SharedPreferences prefs =
                    getSharedPreferences("UserSession", MODE_PRIVATE);

            String rolesJson =
                    prefs.getString("career_roles", "[]");

            JSONArray rolesArray = new JSONArray(rolesJson);

            for (int i = 0; i < rolesArray.length(); i++) {

                JSONObject obj = rolesArray.getJSONObject(i);

                roles.add(obj.getString("role"));
            }

            RoleAdapter adapter =
                    new RoleAdapter(this, roles, role -> generateRoadmap(role));

            recyclerRoles.setAdapter(adapter);

        } catch (Exception e) {

            e.printStackTrace();
        }
    }

    private void generateRoadmap(String role) {

        String localRoadmap = getLocalRoadmap(role);

        if(localRoadmap != null){

            Intent intent =
                    new Intent(RoleSelection.this, RoadMap.class);

            intent.putExtra("roadmap", localRoadmap);
            intent.putExtra("role", role);

            startActivity(intent);

            return;
        }

        recyclerRoles.setVisibility(View.GONE);
        progressBar.setVisibility(View.VISIBLE);
        tvLoading.setVisibility(View.VISIBLE);

        handler.post(loadingRunnable);

        new Thread(() -> {

            try {

                SharedPreferences prefs =
                        getSharedPreferences("UserSession", MODE_PRIVATE);

                String degree = prefs.getString("degree", "");
                String branch = prefs.getString("branch", "");
                String degreeStatus = prefs.getString("degreeStatus", "");
                String skills = prefs.getString("skills", "[]");
                String email = prefs.getString("email", "");

                URL url = new URL(
                        "https://ejj5ar6cn6yvwsmczxmn2w52oe0qphrf.lambda-url.us-east-1.on.aws/"
                );

                HttpURLConnection conn =
                        (HttpURLConnection) url.openConnection();

                conn.setRequestMethod("POST");
                conn.setRequestProperty("Content-Type", "application/json");

                conn.setConnectTimeout(90000);
                conn.setReadTimeout(90000);

                conn.setDoOutput(true);

                String body = "{"
                        + "\"email\":\"" + email + "\","
                        + "\"role\":\"" + role + "\","
                        + "\"degree\":\"" + degree + "\","
                        + "\"branch\":\"" + branch + "\","
                        + "\"degreeStatus\":\"" + degreeStatus + "\","
                        + "\"skills\":" + skills
                        + "}";

                OutputStream os = conn.getOutputStream();
                os.write(body.getBytes(StandardCharsets.UTF_8));
                os.flush();
                os.close();

                int responseCode = conn.getResponseCode();

                BufferedReader br;

                if (responseCode == 200) {

                    br = new BufferedReader(
                            new InputStreamReader(conn.getInputStream())
                    );

                } else {

                    br = new BufferedReader(
                            new InputStreamReader(conn.getErrorStream())
                    );
                }

                String line;
                StringBuilder response = new StringBuilder();

                while ((line = br.readLine()) != null) {

                    response.append(line);
                }

                br.close();

                String roadmapJson = response.toString();

                // SAVE roadmap locally + update generated list
                saveRoadmapLocally(role, roadmapJson);

                runOnUiThread(() -> {

                    handler.removeCallbacks(loadingRunnable);

                    Intent intent =
                            new Intent(RoleSelection.this, RoadMap.class);

                    intent.putExtra("roadmap", roadmapJson);
                    intent.putExtra("role", role);

                    startActivity(intent);
                });

            } catch (Exception e) {

                e.printStackTrace();

                runOnUiThread(() -> {

                    handler.removeCallbacks(loadingRunnable);

                    Toast.makeText(
                            RoleSelection.this,
                            "Failed to generate roadmap",
                            Toast.LENGTH_LONG
                    ).show();

                    progressBar.setVisibility(View.GONE);
                    tvLoading.setVisibility(View.GONE);
                    recyclerRoles.setVisibility(View.VISIBLE);

                });
            }

        }).start();
    }

    private void saveRoadmapLocally(String role, String roadmapJson){

        SharedPreferences prefs =
                getSharedPreferences("UserSession", MODE_PRIVATE);

        SharedPreferences.Editor editor = prefs.edit();

        editor.putString("roadmap_" + role, roadmapJson);

        try {

            String existing =
                    prefs.getString("generated_roadmaps","[]");

            JSONArray arr = new JSONArray(existing);

            boolean alreadyExists = false;

            for(int i=0;i<arr.length();i++){

                JSONObject obj = arr.getJSONObject(i);

                if(obj.getString("role").equals(role)){
                    alreadyExists = true;
                    break;
                }
            }

            if(!alreadyExists){

                JSONObject newRole = new JSONObject();
                newRole.put("role", role);

                arr.put(newRole);

                editor.putString(
                        "generated_roadmaps",
                        arr.toString()
                );
            }

        } catch (Exception e){
            e.printStackTrace();
        }

        editor.apply();
    }

    private String getLocalRoadmap(String role){

        SharedPreferences prefs =
                getSharedPreferences("UserSession", MODE_PRIVATE);

        return prefs.getString("roadmap_" + role, null);
    }
}