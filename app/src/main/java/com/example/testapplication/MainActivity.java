package com.example.testapplication;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.android.volley.Request;
import com.android.volley.RequestQueue;
import com.android.volley.toolbox.JsonObjectRequest;
import com.android.volley.toolbox.Volley;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;

import org.json.JSONArray;
import org.json.JSONObject;

public class MainActivity extends AppCompatActivity {

    private static final String LOGIN_URL =
            "https://ky2pheqkqez6vcqbl3cgwhjfr40jvhvj.lambda-url.us-east-1.on.aws/";

    private static final String ROADMAP_URL =
            "https://ejj5ar6cn6yvwsmczxmn2w52oe0qphrf.lambda-url.us-east-1.on.aws/";

    @Override
    protected void onCreate(Bundle savedInstanceState) {

        super.onCreate(savedInstanceState);

        SharedPreferences prefs =
                getSharedPreferences("UserSession", MODE_PRIVATE);

        boolean isLoggedIn =
                prefs.getBoolean("isLoggedIn", false);

        if (isLoggedIn) {
            startActivity(new Intent(this, DashBoard.class));
            finish();
            return;
        }

        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main),
                (v, insets) -> {

                    Insets systemBars =
                            insets.getInsets(WindowInsetsCompat.Type.systemBars());

                    v.setPadding(systemBars.left, systemBars.top,
                            systemBars.right, systemBars.bottom);

                    return insets;
                });

        TextView createAccount = findViewById(R.id.tvCreateAccount);
        MaterialButton loginBtn = findViewById(R.id.btnLogin);

        createAccount.setOnClickListener(v ->
                startActivity(new Intent(MainActivity.this, SignUp.class)));

        loginBtn.setOnClickListener(v -> loginUser());
    }

    private void loginUser() {

        String email =
                ((TextInputEditText)findViewById(R.id.etEmail))
                        .getText().toString().trim();

        String password =
                ((TextInputEditText)findViewById(R.id.etPassword))
                        .getText().toString().trim();

        if(email.isEmpty() || password.isEmpty()){
            Toast.makeText(this,
                    "Email and password required",
                    Toast.LENGTH_SHORT).show();
            return;
        }

        try{

            JSONObject body = new JSONObject();
            body.put("email",email);
            body.put("password",password);

            sendLoginRequest(body);

        }
        catch(Exception e){
            e.printStackTrace();
        }
    }

    private void sendLoginRequest(JSONObject data){

        RequestQueue queue = Volley.newRequestQueue(this);

        JsonObjectRequest request = new JsonObjectRequest(

                Request.Method.POST,
                LOGIN_URL,
                data,

                response -> {

                    try{

                        SharedPreferences.Editor editor =
                                getSharedPreferences("UserSession",
                                        MODE_PRIVATE).edit();

                        editor.putBoolean("isLoggedIn",true);

                        editor.putString("email",
                                response.optString("email",""));

                        editor.putString("name",
                                response.optString("name",""));

                        editor.putString("degree",
                                response.optString("degree",""));

                        editor.putString("branch",
                                response.optString("branch",""));

                        editor.putString("degreeStatus",
                                response.optString("degreeStatus",""));

                        JSONArray skills =
                                response.optJSONArray("skills");

                        editor.putString("skills",
                                skills != null ? skills.toString() : "[]");

                        JSONArray roles =
                                response.optJSONArray("career_roles");

                        if(roles != null){
                            editor.putString("career_roles",
                                    roles.toString());
                        }

                        JSONArray generated =
                                response.optJSONArray("generated_roadmaps");

                        if(generated != null){

                            editor.putString(
                                    "generated_roadmaps",
                                    generated.toString()
                            );

                            // 🔥 Download all roadmaps automatically
                            downloadRoadmaps(generated);
                        }

                        editor.apply();

                        startActivity(new Intent(
                                MainActivity.this,
                                DashBoard.class));

                        finish();

                    }
                    catch(Exception e){
                        e.printStackTrace();
                    }
                },

                error -> Toast.makeText(this,
                        "Login failed",
                        Toast.LENGTH_LONG).show()
        );

        queue.add(request);
    }

    private void downloadRoadmaps(JSONArray roles){

        RequestQueue queue = Volley.newRequestQueue(this);

        SharedPreferences prefs =
                getSharedPreferences("UserSession", MODE_PRIVATE);

        String email = prefs.getString("email","");
        String degree = prefs.getString("degree","");
        String branch = prefs.getString("branch","");
        String degreeStatus = prefs.getString("degreeStatus","");
        String skills = prefs.getString("skills","[]");

        for(int i=0;i<roles.length();i++){

            try{

                String role =
                        roles.getJSONObject(i).getString("role");

                JSONObject body = new JSONObject();

                body.put("email",email);
                body.put("role",role);
                body.put("degree",degree);
                body.put("branch",branch);
                body.put("degreeStatus",degreeStatus);
                body.put("skills",new JSONArray(skills));

                JsonObjectRequest request =
                        new JsonObjectRequest(
                                Request.Method.POST,
                                ROADMAP_URL,
                                body,

                                roadmapResponse -> {

                                    SharedPreferences.Editor editor =
                                            getSharedPreferences("UserSession",
                                                    MODE_PRIVATE).edit();

                                    editor.putString(
                                            "roadmap_"+role,
                                            roadmapResponse.toString()
                                    );

                                    editor.apply();
                                },

                                error -> {}
                        );

                queue.add(request);

            }
            catch(Exception e){
                e.printStackTrace();
            }
        }
    }
}