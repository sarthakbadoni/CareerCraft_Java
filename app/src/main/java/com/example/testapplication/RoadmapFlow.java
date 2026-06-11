package com.example.testapplication;

import android.os.Bundle;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.card.MaterialCardView;

import org.json.JSONArray;
import org.json.JSONObject;

public class RoadmapFlow extends AppCompatActivity {

    LinearLayout container;

    @Override
    protected void onCreate(Bundle savedInstanceState) {

        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_roadmap_flow);

        container = findViewById(R.id.flowContainer);

        String roadmap =
                getIntent().getStringExtra("roadmap");

        parseRoadmap(roadmap);
    }

    private void parseRoadmap(String json){

        try{

            JSONObject obj = new JSONObject(json);

            JSONArray milestones =
                    obj.getJSONArray("milestones");

            for(int i=0;i<milestones.length();i++){

                JSONObject stage =
                        milestones.getJSONObject(i);

                addStage(stage);

            }

        }
        catch(Exception e){
            e.printStackTrace();
        }

    }

    private void addStage(JSONObject stage){

        try{

            MaterialCardView card =
                    new MaterialCardView(this);

            LinearLayout.LayoutParams params =
                    new LinearLayout.LayoutParams(
                            LinearLayout.LayoutParams.MATCH_PARENT,
                            LinearLayout.LayoutParams.WRAP_CONTENT
                    );

            params.setMargins(0,30,0,30);

            card.setLayoutParams(params);
            card.setRadius(25f);
            card.setCardElevation(8f);
            card.setCardBackgroundColor(0xFF1E1E1E);

            LinearLayout layout = new LinearLayout(this);
            layout.setOrientation(LinearLayout.VERTICAL);
            layout.setPadding(40,40,40,40);

            TextView stageTitle = new TextView(this);

            stageTitle.setText(
                    stage.getString("stage")
            );

            stageTitle.setTextColor(0xFFFFFFFF);
            stageTitle.setTextSize(18);

            layout.addView(stageTitle);

            JSONArray skills =
                    stage.getJSONArray("skills_to_learn");

            for(int i=0;i<skills.length();i++){

                TextView tv = new TextView(this);

                tv.setText("• "+skills.getString(i));
                tv.setTextColor(0xFFBBBBBB);

                layout.addView(tv);

            }

            card.addView(layout);

            container.addView(card);

        }
        catch(Exception e){
            e.printStackTrace();
        }
    }
}