package com.example.womensafety;

import android.os.Bundle;
import android.text.TextUtils;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.auth.FirebaseAuth;


public class forgetpassword extends AppCompatActivity {

    private FirebaseAuth mAuth;
    private EditText emailField;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_forgetpassword);


        // Initialize Firebase Auth
        mAuth = FirebaseAuth.getInstance();

        // Link XML elements
        emailField = findViewById(R.id.emailField);
        Button resetPasswordButton = findViewById(R.id.resetPasswordButton);

        // Set OnClickListener on the Reset Button
        resetPasswordButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                String email = emailField.getText().toString().trim();

                if (TextUtils.isEmpty(email)) {
                    Toast.makeText(forgetpassword.this, "Please enter your registered email", Toast.LENGTH_SHORT).show();
                } else {
                    // Send Password Reset Email
                    mAuth.sendPasswordResetEmail(email)
                            .addOnCompleteListener(task -> {
                                if (task.isSuccessful()) {
                                    Toast.makeText(forgetpassword.this, "Password reset link sent to your email", Toast.LENGTH_LONG).show();
                                } else {
                                    Toast.makeText(forgetpassword.this, "Error: " + task.getException().getMessage(), Toast.LENGTH_LONG).show();
                                }
                            });
                }
            }
        });

    }
}