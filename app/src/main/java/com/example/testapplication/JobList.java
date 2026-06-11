package com.example.testapplication;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.floatingactionbutton.ExtendedFloatingActionButton;

import org.json.JSONArray;
import org.json.JSONObject;

import java.util.ArrayList;

public class JobList extends AppCompatActivity {

    RecyclerView recyclerView;
    ArrayList<Job> jobs = new ArrayList<>();
    JobAdapter adapter;

    ExtendedFloatingActionButton generateAgainBtn;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_job_list);

        recyclerView = findViewById(R.id.jobsRecycler);
        generateAgainBtn = findViewById(R.id.btnGenerateAgain);

        recyclerView.setLayoutManager(new LinearLayoutManager(this));

        adapter = new JobAdapter(jobs);
        recyclerView.setAdapter(adapter);

        loadJobs();

        // 🔥 Generate Again Button
        generateAgainBtn.setOnClickListener(v -> {

            // remove saved roles from phone
            SharedPreferences.Editor editor =
                    getSharedPreferences("UserSession", MODE_PRIVATE).edit();

            editor.remove("career_roles");
            editor.apply();

            // regenerate roles
            Intent intent =
                    new Intent(JobList.this, LoadingActivity.class);

            intent.putExtra("forceRegenerate", true);

            startActivity(intent);

            finish();
        });
    }

    private void loadJobs() {

        try {

            String rolesString =
                    getIntent().getStringExtra("roles");

            // 🔥 If not passed via intent, load from phone storage
            if (rolesString == null) {

                SharedPreferences prefs =
                        getSharedPreferences("UserSession", MODE_PRIVATE);

                rolesString =
                        prefs.getString("career_roles", null);
            }

            if (rolesString == null) return;

            JSONArray roles =
                    new JSONArray(rolesString);

            jobs.clear();

            for (int i = 0; i < roles.length(); i++) {

                JSONObject obj = roles.getJSONObject(i);

                Job job = new Job();

                job.role = obj.optString("role");
                job.match_score = obj.optInt("match_score");
                job.average_salary_india =
                        obj.optString("average_salary_india");
                job.why_recommended =
                        obj.optString("why_recommended");

                jobs.add(job);
            }

            adapter.notifyDataSetChanged();

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}