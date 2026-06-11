package com.example.testapplication;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.View;
import android.widget.ImageView;
import android.widget.PopupMenu;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

public class DashBoard extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {

        super.onCreate(savedInstanceState);

        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_dash_board);

        // ✅ Handle status bar padding
        ViewCompat.setOnApplyWindowInsetsListener(
                findViewById(R.id.dashboardRoot),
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

        // Purana session
        SharedPreferences prefs =
                getSharedPreferences("UserSession", MODE_PRIVATE);

        String userName = prefs.getString("name", "User");

        // Show username
        TextView tvUserName = findViewById(R.id.tvUserName);
        tvUserName.setText(userName);

        // menu icon
        ImageView menuBtn = findViewById(R.id.btnMenu);
        menuBtn.setOnClickListener(this::showMenu);


        findViewById(R.id.cardCareerList).setOnClickListener(v -> {

            SharedPreferences prefs2 =
                    getSharedPreferences("UserSession", MODE_PRIVATE);

            String savedRoles =
                    prefs2.getString("career_roles", null);

            if(savedRoles != null){

                Intent intent =
                        new Intent(DashBoard.this, JobList.class);

                intent.putExtra("roles", savedRoles);

                startActivity(intent);

            }
            else{

                Intent intent =
                        new Intent(DashBoard.this, LoadingActivity.class);

                startActivity(intent);
            }

        });



        findViewById(R.id.cardGenerateRoadmap).setOnClickListener(v -> {

            Intent intent =
                    new Intent(DashBoard.this, RoleSelection.class);

            startActivity(intent);

        });




        findViewById(R.id.cardSavedRoadmaps).setOnClickListener(v -> {

            SharedPreferences prefs2 =
                    getSharedPreferences("UserSession", MODE_PRIVATE);

            String generated =
                    prefs2.getString("generated_roadmaps", null);

            if(generated == null || generated.equals("[]")){

                Toast.makeText(
                        DashBoard.this,
                        "No generated roadmaps yet",
                        Toast.LENGTH_SHORT
                ).show();

                return;
            }

            Intent intent =
                    new Intent(DashBoard.this, GenRmaps.class);

            startActivity(intent);

        });

        findViewById(R.id.cardCareerMentor).setOnClickListener(v -> {

            Intent intent =
                    new Intent(DashBoard.this,
                            ChatBotActivity.class);

            startActivity(intent);

        });

    }


    private void showMenu(View anchor) {

        PopupMenu popup = new PopupMenu(this, anchor);
        popup.getMenuInflater().inflate(R.menu.dashboard_menu, popup.getMenu());

        popup.setOnMenuItemClickListener(item -> {

            int id = item.getItemId();

            if (id == R.id.menu_account) {

                Toast.makeText(this,
                        "Account Clicked",
                        Toast.LENGTH_SHORT).show();

                return true;
            }

            if (id == R.id.menu_settings) {

                Toast.makeText(this,
                        "Settings Clicked",
                        Toast.LENGTH_SHORT).show();

                return true;
            }

            if (id == R.id.menu_about) {

                Toast.makeText(this,
                        "About Clicked",
                        Toast.LENGTH_SHORT).show();

                return true;
            }

            if (id == R.id.menu_logout) {

                logoutUser();
                return true;
            }

            return false;
        });

        popup.show();
    }

    private void logoutUser() {

        SharedPreferences.Editor editor =
                getSharedPreferences("UserSession", MODE_PRIVATE).edit();

        editor.clear();
        editor.apply();

        Toast.makeText(this,
                "Logged out successfully",
                Toast.LENGTH_SHORT).show();

        Intent intent =
                new Intent(DashBoard.this, MainActivity.class);

        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK |
                Intent.FLAG_ACTIVITY_CLEAR_TASK);

        startActivity(intent);

        finish();
    }
}