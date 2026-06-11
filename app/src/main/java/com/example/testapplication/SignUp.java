package com.example.testapplication;

import android.content.Intent;
import android.os.Bundle;
import android.widget.TextView;
import android.widget.Toast;

import com.google.android.material.textfield.TextInputEditText;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

public class SignUp extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_sign_up);

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top,
                    systemBars.right, systemBars.bottom);
            return insets;
        });

        TextView backToLogin = findViewById(R.id.tvBackToLogin);
        TextView createAccount = findViewById(R.id.btnCreateAccount);

        backToLogin.setOnClickListener(v -> {
            startActivity(new Intent(SignUp.this, MainActivity.class));
            finish();
        });

        createAccount.setOnClickListener(v -> {

            String name = ((TextInputEditText)findViewById(R.id.etName)).getText().toString().trim();
            String email = ((TextInputEditText)findViewById(R.id.etEmail)).getText().toString().trim();
            String pass = ((TextInputEditText)findViewById(R.id.etPassword)).getText().toString().trim();
            String confirmPass = ((TextInputEditText)findViewById(R.id.etConfirmPass)).getText().toString().trim();

            if(name.isEmpty() || email.isEmpty() || pass.isEmpty() || confirmPass.isEmpty()){
                Toast.makeText(this, "All fields required", Toast.LENGTH_SHORT).show();
                return;
            }

            if(!pass.equals(confirmPass)){
                Toast.makeText(this, "Passwords do not match", Toast.LENGTH_SHORT).show();
                return;
            }

            Intent intent = new Intent(SignUp.this, UserDataEntry.class);
            intent.putExtra("name", name);
            intent.putExtra("email", email);
            intent.putExtra("password", pass);
            startActivity(intent);
        });
    }
}