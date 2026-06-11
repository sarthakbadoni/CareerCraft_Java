package com.example.testapplication;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.google.android.material.card.MaterialCardView;

import org.json.JSONArray;
import org.json.JSONObject;

public class RoadMap extends AppCompatActivity {

    TextView tvRoleTitle;
    TextView tvEstimatedTime;

    LinearLayout milestonesContainer;
    LinearLayout portfolioContainer;
    LinearLayout externalContainer;

    @Override
    protected void onCreate(Bundle savedInstanceState) {

        super.onCreate(savedInstanceState);

        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_road_map);

        ViewCompat.setOnApplyWindowInsetsListener(
                findViewById(R.id.roadmapRoot),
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

        tvRoleTitle = findViewById(R.id.tvRoleTitle);
        tvEstimatedTime = findViewById(R.id.tvEstimatedTime);

        milestonesContainer = findViewById(R.id.milestonesContainer);
        portfolioContainer = findViewById(R.id.portfolioContainer);
        externalContainer = findViewById(R.id.externalContainer);

        String roadmapJson = getIntent().getStringExtra("roadmap");
        String role = getIntent().getStringExtra("role");

        tvRoleTitle.setText(role);

        parseRoadmap(roadmapJson);
    }

    private void parseRoadmap(String json) {

        try {

            JSONObject roadmap = new JSONObject(json);

            tvEstimatedTime.setText(
                    "Estimated Time: " +
                            roadmap.optString(
                                    "estimated_time",
                                    "Not Available"
                            )
            );

            // =============================
            // SUPPORT BOTH STRUCTURES
            // =============================

            JSONArray milestones;

            if (roadmap.has("milestones")) {

                milestones =
                        roadmap.getJSONArray("milestones");

            } else {

                milestones =
                        roadmap.getJSONArray("roadmap_steps");
            }

            // =============================
            // LOOP THROUGH STAGES
            // =============================

            for (int i = 0; i < milestones.length(); i++) {

                JSONObject milestone =
                        milestones.getJSONObject(i);

                String stage =
                        milestone.optString(
                                "stage",
                                "Stage"
                        );

                MaterialCardView card =
                        new MaterialCardView(this);

                LinearLayout.LayoutParams params =
                        new LinearLayout.LayoutParams(
                                LinearLayout.LayoutParams.MATCH_PARENT,
                                LinearLayout.LayoutParams.WRAP_CONTENT
                        );

                params.setMargins(0,0,0,30);

                card.setLayoutParams(params);
                card.setRadius(22f);
                card.setCardElevation(8f);
                card.setCardBackgroundColor(0xFF1E1E1E);

                LinearLayout layout =
                        new LinearLayout(this);

                layout.setOrientation(
                        LinearLayout.VERTICAL
                );

                layout.setPadding(40,40,40,40);

                // =============================
                // STAGE TITLE
                // =============================

                TextView tvStage =
                        new TextView(this);

                tvStage.setText(stage);

                tvStage.setTextSize(18);

                tvStage.setTextColor(0xFFFFFFFF);

                layout.addView(tvStage);

                // =============================
                // TOPICS / SKILLS
                // =============================

                addSectionTitle(layout,
                        "Topics to Learn");

                JSONArray skills = null;

                if(milestone.has("skills_to_learn")){

                    skills =
                            milestone.getJSONArray(
                                    "skills_to_learn"
                            );

                } else if(milestone.has("topics")){

                    skills =
                            milestone.getJSONArray(
                                    "topics"
                            );
                }

                if(skills != null){

                    for(int j=0;j<skills.length();j++){

                        addBullet(
                                layout,
                                skills.getString(j)
                        );
                    }
                }

                // =============================
                // TOOLS
                // =============================

                JSONArray tools =
                        milestone.optJSONArray(
                                "tools_to_learn"
                        );

                if(tools != null){

                    addSectionTitle(
                            layout,
                            "Tools You'll Use"
                    );

                    for(int j=0;j<tools.length();j++){

                        addBullet(
                                layout,
                                tools.getString(j)
                        );
                    }
                }

                // =============================
                // PROJECTS
                // =============================

                JSONArray projects =
                        milestone.optJSONArray(
                                "projects_to_build"
                        );

                if(projects != null){

                    addSectionTitle(
                            layout,
                            "Practice Projects"
                    );

                    for(int j=0;j<projects.length();j++){

                        JSONObject project =
                                projects.getJSONObject(j);

                        addBullet(
                                layout,

                                project.optString(
                                        "project_name",
                                        "Project"
                                )

                                        + " (" +

                                        project.optString(
                                                "difficulty",
                                                "Intermediate"
                                        )

                                        + ")"
                        );
                    }
                }

                // =============================
                // RESOURCES
                // =============================

                JSONArray resources =
                        milestone.optJSONArray(
                                "resources"
                        );

                if(resources != null){

                    addSectionTitle(
                            layout,
                            "Learning Resources"
                    );

                    for(int j=0;j<resources.length();j++){

                        JSONObject resource =
                                resources.getJSONObject(j);

                        addLink(
                                layout,

                                resource.optString(
                                        "title",
                                        "Resource"
                                ),

                                resource.optString(
                                        "link",
                                        ""
                                )
                        );
                    }
                }

                // =============================
                // BOOKS
                // =============================

                JSONArray books =
                        milestone.optJSONArray(
                                "recommended_books"
                        );

                if(books != null){

                    addSectionTitle(
                            layout,
                            "Recommended Books"
                    );

                    for(int j=0;j<books.length();j++){

                        JSONObject book =
                                books.getJSONObject(j);

                        addLink(
                                layout,

                                book.optString(
                                        "title",
                                        "Book"
                                )
                                        + " - " +
                                        book.optString(
                                                "author",
                                                "Author"
                                        ),

                                book.optString(
                                        "link",
                                        ""
                                )
                        );
                    }
                }

                // =============================
                // INTERVIEW PREP
                // =============================

                JSONArray interview =
                        milestone.optJSONArray(
                                "interview_preparation_topics"
                        );

                if(interview != null){

                    addSectionTitle(
                            layout,
                            "Interview Preparation"
                    );

                    for(int j=0;j<interview.length();j++){

                        addBullet(
                                layout,
                                interview.getString(j)
                        );
                    }
                }

                card.addView(layout);

                milestonesContainer.addView(card);
            }

            // =============================
            // PORTFOLIO PROJECTS
            // =============================

            JSONArray portfolio =
                    roadmap.optJSONArray(
                            "portfolio_projects"
                    );

            if(portfolio != null){

                for(int i=0;i<portfolio.length();i++){

                    JSONObject project =
                            portfolio.getJSONObject(i);

                    addCard(
                            portfolioContainer,

                            project.optString(
                                    "name",
                                    "Project"
                            ),

                            project.optString(
                                    "description",
                                    ""
                            )
                    );
                }
            }

            // =============================
            // EXTERNAL ROADMAPS
            // =============================

            JSONArray external =
                    roadmap.optJSONArray(
                            "external_roadmaps"
                    );

            if(external != null){

                for(int i=0;i<external.length();i++){

                    JSONObject item =
                            external.getJSONObject(i);

                    addLink(
                            externalContainer,

                            item.optString(
                                    "title",
                                    "Roadmap"
                            ),

                            item.optString(
                                    "link",
                                    ""
                            )
                    );
                }
            }

        }
        catch(Exception e){

            e.printStackTrace();
        }
    }



    private void addSectionTitle(LinearLayout layout,String title){

        TextView tv = new TextView(this);

        tv.setText("\n"+title);
        tv.setTextSize(16);
        tv.setTextColor(0xFFD4AF37);

        layout.addView(tv);
    }

    private void addBullet(LinearLayout layout,String text){

        TextView tv = new TextView(this);

        tv.setText("• "+text);
        tv.setTextColor(0xFFBBBBBB);
        tv.setTextSize(15);

        layout.addView(tv);
    }

    private void addLink(LinearLayout layout,String title,String url){

        TextView link = new TextView(this);

        link.setText("• "+title);
        link.setTextSize(15);
        link.setTextColor(0xFF4FD1C5); // same color as theme

        link.setOnClickListener(v -> {

            Intent browser =
                    new Intent(Intent.ACTION_VIEW, Uri.parse(url));

            startActivity(browser);
        });

        layout.addView(link);
    }

    private void addCard(LinearLayout container,String title,String content){

        MaterialCardView card = new MaterialCardView(this);

        LinearLayout.LayoutParams params =
                new LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.MATCH_PARENT,
                        LinearLayout.LayoutParams.WRAP_CONTENT);

        params.setMargins(0,0,0,30);

        card.setLayoutParams(params);
        card.setRadius(22f);
        card.setCardElevation(8f);
        card.setCardBackgroundColor(0xFF1E1E1E);

        LinearLayout layout = new LinearLayout(this);
        layout.setOrientation(LinearLayout.VERTICAL);
        layout.setPadding(40,40,40,40);

        TextView tvTitle = new TextView(this);
        tvTitle.setText(title);
        tvTitle.setTextColor(0xFFFFFFFF);
        tvTitle.setTextSize(18);

        TextView tvContent = new TextView(this);
        tvContent.setText(content);
        tvContent.setTextColor(0xFFBBBBBB);
        tvContent.setTextSize(15);

        layout.addView(tvTitle);
        layout.addView(tvContent);

        card.addView(layout);

        container.addView(card);
    }
}