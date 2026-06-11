package com.example.testapplication;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.ListView;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import org.json.JSONArray;
import org.json.JSONObject;

import java.util.ArrayList;

public class GenRmaps extends AppCompatActivity {

    ListView listRoles;
    ArrayList<String> roles = new ArrayList<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {

        super.onCreate(savedInstanceState);

        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_gen_rmaps);

        ViewCompat.setOnApplyWindowInsetsListener(
                findViewById(R.id.genRoot),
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

        listRoles = findViewById(R.id.listRoles);

        loadRoles();
    }

    private void loadRoles(){

        try{

            SharedPreferences prefs =
                    getSharedPreferences("UserSession",MODE_PRIVATE);

            String json =
                    prefs.getString("generated_roadmaps","[]");

            JSONArray arr = new JSONArray(json);

            for(int i=0;i<arr.length();i++){

                roles.add(arr.getJSONObject(i).getString("role"));
            }

            GenRoleAdapter adapter =
                    new GenRoleAdapter(this,roles);

            listRoles.setAdapter(adapter);

            listRoles.setOnItemClickListener((parent,view,pos,id)->{

                String role = roles.get(pos);

                String roadmap =
                        prefs.getString("roadmap_"+role,null);

                if(roadmap == null){
                    return;
                }

                Intent intent =
                        new Intent(this,RoadMap.class);

                intent.putExtra("roadmap",roadmap);
                intent.putExtra("role",role);

                startActivity(intent);

            });

        }
        catch(Exception e){
            e.printStackTrace();
        }
    }
}