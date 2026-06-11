package com.example.testapplication;

import android.content.Intent;
import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.AutoCompleteTextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.android.volley.Request;
import com.android.volley.RequestQueue;
import com.android.volley.toolbox.JsonObjectRequest;
import com.android.volley.toolbox.Volley;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.chip.Chip;
import com.google.android.material.chip.ChipGroup;
import com.google.android.material.textfield.TextInputEditText;

import org.json.JSONArray;
import org.json.JSONObject;

public class UserDataEntry extends AppCompatActivity {

    private AutoCompleteTextView degree, branch, status;
    private AutoCompleteTextView skills, interests, tools;
    private ChipGroup skillChips, interestChips, toolChips;

    private static final String LAMBDA_URL =
            "https://pjupjkf7p4spu47lle5o2a6wee0fwyar.lambda-url.us-east-1.on.aws/";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_user_data_entry);

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top,
                    systemBars.right, systemBars.bottom);
            return insets;
        });

        initializeViews();
        setupDropdowns();
        setupChipInputs();

        MaterialButton submit = findViewById(R.id.btnSubmit);
        submit.setOnClickListener(v -> submitData());
    }

    // ================= SUBMIT =================

    private void submitData() {
        MaterialButton submit = findViewById(R.id.btnSubmit);
        submit.setClickable(false);

        String name = getIntent().getStringExtra("name");
        String email = getIntent().getStringExtra("email");
        String password = getIntent().getStringExtra("password");

        if (name == null || email == null || password == null) {
            Toast.makeText(this, "Signup session expired. Please try again.",
                    Toast.LENGTH_LONG).show();
            finish();
            return;
        }

        String tenth = ((TextInputEditText) findViewById(R.id.et10th))
                .getText().toString().trim();

        String twelfth = ((TextInputEditText) findViewById(R.id.et12th))
                .getText().toString().trim();

        JSONArray skillArray = getChipData(skillChips);
        JSONArray interestArray = getChipData(interestChips);
        JSONArray toolArray = getChipData(toolChips);

        try {

            JSONObject body = new JSONObject();
            body.put("name", name);
            body.put("email", email);
            body.put("password", password);
            body.put("tenth", tenth);
            body.put("twelfth", twelfth);
            body.put("degree", degree.getText().toString());
            body.put("branch", branch.getText().toString());
            body.put("degreeStatus", status.getText().toString());
            body.put("skills", skillArray);
            body.put("interests", interestArray);
            body.put("tools", toolArray);

            sendToLambda(body);

        } catch (Exception e) {
            e.printStackTrace();
            Toast.makeText(this, "Error preparing data",
                    Toast.LENGTH_LONG).show();
        }
    }

    // ================= LAMBDA CALL =================

    private void sendToLambda(JSONObject data) {

        RequestQueue queue = Volley.newRequestQueue(this);

        JsonObjectRequest request = new JsonObjectRequest(
                Request.Method.POST,
                LAMBDA_URL,
                data,

                // SUCCESS (200)
                response -> {
                    try {
                        String message = response.getString("message");

                        Toast.makeText(this, message,
                                Toast.LENGTH_LONG).show();

                        goToLogin();

                    } catch (Exception e) {
                        e.printStackTrace();
                        Toast.makeText(this,
                                "Unexpected server response",
                                Toast.LENGTH_LONG).show();
                    }
                },

                // ERROR (400, 500 etc)
                error -> {

                    if (error.networkResponse != null &&
                            error.networkResponse.data != null) {

                        try {
                            String responseData =
                                    new String(error.networkResponse.data);

                            JSONObject obj =
                                    new JSONObject(responseData);

                            String message =
                                    obj.optString("message",
                                            "Server error");

                            Toast.makeText(this,
                                    message,
                                    Toast.LENGTH_LONG).show();

                            goToLogin();

                        } catch (Exception e) {
                            Toast.makeText(this,
                                    "Server error",
                                    Toast.LENGTH_LONG).show();
                        }

                    } else {
                        Toast.makeText(this,
                                "Network error: " + error.toString(),
                                Toast.LENGTH_LONG).show();
                    }
                }
        );

        queue.add(request);
    }

    private void goToLogin() {
        startActivity(new Intent(UserDataEntry.this,
                MainActivity.class));
        finish();
    }

    // ================= CHIP DATA =================

    private JSONArray getChipData(ChipGroup group) {
        JSONArray array = new JSONArray();
        for (int i = 0; i < group.getChildCount(); i++) {
            Chip chip = (Chip) group.getChildAt(i);
            array.put(chip.getText().toString());
        }
        return array;
    }

    // ================= INITIALIZATION =================

    private void initializeViews() {

        degree = findViewById(R.id.dropDegree);
        branch = findViewById(R.id.dropBranch);
        status = findViewById(R.id.dropDegreeStatus);

        skills = findViewById(R.id.dropSkills);
        interests = findViewById(R.id.dropInterests);
        tools = findViewById(R.id.dropTools);

        skillChips = findViewById(R.id.skillChipGroup);
        interestChips = findViewById(R.id.interestChipGroup);
        toolChips = findViewById(R.id.toolChipGroup);
    }

    private void setupDropdowns() {

        String[] degreeStatusList = {"Pursuing", "Completed"};

        setAdapter(degree, new String[]{
                "B.Tech","B.E","BCA","B.Sc","B.Com","BBA","BA", "B.Arch","B.Des","B.Pharm","B.Ed","LLB","MBBS",
                "BDS","BHM","BFA","M.Tech","MCA","MBA","M.Sc", "MA","M.Com","M.Pharm","LLM","PhD","None"
        });

        setAdapter(branch, new String[]{
                "Computer Science", "Computer Science & Engineering", "CSE", "Information Technology", "Mechanical", "Civil", "Electrical", "Electronics",
                "Artificial Intelligence", "Data Science", "Finance", "Marketing", "Human Resources", "Biotechnology", "Physics", "Chemistry", "Mathematics",
                "Yogic Science", "PCM", "None"
        });

        setAdapter(status, degreeStatusList);
    }

    private void setupChipInputs() {

        setupChipSelection(skills, skillChips,
                new String[]{"Java","Python","C","C++","C#","JavaScript","TypeScript","Kotlin", "Swift","Go","Rust","PHP","SQL","NoSQL","MongoDB","Firebase",
                        "Data Structures","Algorithms","Machine Learning","Deep Learning", "Artificial Intelligence","Data Science","Cyber Security",
                        "Cloud Computing","DevOps","Docker","Kubernetes","Git", "GitHub","REST APIs","GraphQL","UI/UX Design","Android Development", "Web Development",
                        "Backend Development","Frontend Development", "React","Angular","Vue","Node.js","Spring Boot", "Problem Solving","Critical Thinking",
                        "Communication", "Leadership","Team Management","Public Speaking", "Research Skills","Time Management","Analytical Skills"});

        setupChipSelection(interests, interestChips,
                new String[]{"Technology","Business","Finance","Healthcare","Education", "Government Jobs","Entrepreneurship","Startups", "Artificial Intelligence",
                        "Robotics","Blockchain", "Stock Market","Digital Marketing","Design", "Photography","Content Creation","YouTube", "Writing","Teaching",
                        "Research","Civil Services", "Law","Architecture","Data Analytics", "Software Engineering","Cyber Security", "Game Development",
                        "Mobile App Development", "Web Development","Product Management", "Consulting","Investment Banking","Accounting", "Human Resources",
                        "Psychology","Biotechnology", "Environmental Science","Aerospace", "Mechanical Engineering","Electrical Engineering", "Public Policy",
                        "NGO Work","Social Impact", "Fashion","Music","Film Making", "Sports Management","Hospitality", "Travel Industry","E-commerce","Cloud Computing"});

        setupChipSelection(tools, toolChips,
                new String[]{"Android Studio","VS Code","IntelliJ","Eclipse", "Figma","Adobe XD","Photoshop","Illustrator", "Excel","Power BI","Tableau",
                        "MATLAB", "AutoCAD","SolidWorks","Blender","Git", "GitHub","GitLab","Bitbucket","Docker", "Kubernetes","Postman","Jira","Trello",
                        "Slack","Notion","Canva","After Effects", "Premiere Pro","WordPress","Shopify","Firebase", "AWS","Google Cloud","Azure","MySQL",
                        "PostgreSQL","MongoDB","PyCharm","Xcode", "NetBeans","Selenium","PowerPoint", "Google Sheets","Linux","Unix","Terminal", "ChatGPT",
                        "Midjourney","Stable Diffusion", "Unity","Unreal Engine"});
    }

    private void setAdapter(AutoCompleteTextView view, String[] data) {
        ArrayAdapter<String> adapter =
                new ArrayAdapter<>(this,
                        android.R.layout.simple_list_item_1,
                        data);

        view.setAdapter(adapter);
        view.setThreshold(1);
        view.setOnClickListener(v -> view.showDropDown());
    }

    private void setupChipSelection(AutoCompleteTextView input,
                                    ChipGroup chipGroup,
                                    String[] data) {

        setAdapter(input, data);

        input.setOnItemClickListener((parent, view, position, id) -> {
            String selectedItem =
                    parent.getItemAtPosition(position).toString();
            addChipIfNotExists(selectedItem, chipGroup);
            input.setText("");
        });

        input.setOnEditorActionListener((v, actionId, event) -> {

            String typedText =
                    input.getText().toString().trim();

            if (!typedText.isEmpty()) {
                addChipIfNotExists(typedText, chipGroup);
                input.setText("");
                return true;
            }

            return false;
        });
    }

    private void addChipIfNotExists(String text,
                                    ChipGroup chipGroup) {

        for (int i = 0; i < chipGroup.getChildCount(); i++) {
            Chip existing =
                    (Chip) chipGroup.getChildAt(i);

            if (existing.getText().toString()
                    .equalsIgnoreCase(text)) {
                return;
            }
        }

        Chip chip = new Chip(this);
        chip.setText(text);
        chip.setCloseIconVisible(true);
        chip.setClickable(true);
        chip.setCheckable(false);

        chip.setChipBackgroundColorResource(R.color.gold_chip);
        chip.setTextColor(
                ContextCompat.getColor(this,
                        android.R.color.black)
        );

        chip.setOnCloseIconClickListener(v ->
                chipGroup.removeView(chip));

        chipGroup.addView(chip);
    }
}