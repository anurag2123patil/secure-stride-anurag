package com.example.womensafety;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;
import android.util.Log;
import android.util.Patterns;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;

import com.google.android.gms.auth.api.signin.GoogleSignIn;
import com.google.android.gms.auth.api.signin.GoogleSignInAccount;
import com.google.android.gms.auth.api.signin.GoogleSignInClient;
import com.google.android.gms.auth.api.signin.GoogleSignInOptions;
import com.google.android.gms.common.api.ApiException;
import com.google.android.gms.common.api.Scope;
import com.google.api.services.drive.DriveScopes;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;

import java.util.HashMap;

public class RegisterActivity extends AppCompatActivity {

    private static final int REQUEST_CODE_SIGN_IN = 100;

    private EditText nameInput,emailInput, passwordInput, addressInput, parentMobile1Input, parentMobile2Input, parentMobile3Input;
    private Button  setUpdrive;
    Spinner stateSpinner, citySpinner;
    TextView registerButton;
    private FirebaseAuth mAuth;
    private DatabaseReference databaseReference;
    private GoogleSignInClient mGoogleSignInClient;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_register);

        // Find all views by their IDs
        nameInput = findViewById(R.id.nameInput);
        emailInput = findViewById(R.id.emailInput);
        passwordInput = findViewById(R.id.passwordInput);
        addressInput = findViewById(R.id.addressInput);
        parentMobile1Input = findViewById(R.id.parentMobile1Input);
        parentMobile2Input = findViewById(R.id.parentMobile2Input);
        parentMobile3Input = findViewById(R.id.parentMobile3Input);
        registerButton = findViewById(R.id.registerButton);
        setUpdrive = findViewById(R.id.setUpdrive);
        stateSpinner = findViewById(R.id.stateSpinner);
        citySpinner = findViewById(R.id.citySpinner);
        // Initialize Firebase components
        mAuth = FirebaseAuth.getInstance();
        databaseReference = FirebaseDatabase.getInstance().getReference("Users");




        // 1️⃣ State List
        String[] states = {"Select State", "Maharashtra", "Gujarat"};

        // 2️⃣ City Lists
        String[] mhCities = {"Mumbai", "Pune", "Nashik", "Nagpur", "Kolhapur"};
        String[] gjCities = {"Ahmedabad", "Surat", "Vadodara", "Rajkot", "Gandhinagar"};

        ArrayAdapter<String> stateAdapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_dropdown_item, states);

        stateSpinner.setAdapter(stateAdapter);
        // State Selection Listener
        stateSpinner.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {

                String selectedState = stateSpinner.getSelectedItem().toString();
                ArrayAdapter<String> cityAdapter;

                switch (selectedState) {

                    case "Maharashtra":
                        cityAdapter = new ArrayAdapter<>(RegisterActivity.this, android.R.layout.simple_spinner_dropdown_item, mhCities);
                        break;

                    case "Gujarat":
                        cityAdapter = new ArrayAdapter<>(RegisterActivity.this, android.R.layout.simple_spinner_dropdown_item, gjCities);
                        break;

                    default:
                        cityAdapter = new ArrayAdapter<>(RegisterActivity.this, android.R.layout.simple_spinner_dropdown_item, new String[]{"Select State First"});
                }

                citySpinner.setAdapter(cityAdapter);
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {}
        });


        // Set click listener for the register button
        registerButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                registerUser();
            }
        });

        // Set click listener for Google Drive setup
        setUpdrive.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                initializeGoogleSignIn();
            }
        });
    }

    private void registerUser() {
        String name = nameInput.getText().toString().trim();
        String email = emailInput.getText().toString().trim();
        String password = passwordInput.getText().toString().trim();
        String address = addressInput.getText().toString().trim();
        String parentMobile1 = parentMobile1Input.getText().toString().trim();
        String parentMobile2 = parentMobile2Input.getText().toString().trim();
        String parentMobile3 = parentMobile3Input.getText().toString().trim();
        String state = stateSpinner.getSelectedItem().toString().trim();
        String city = citySpinner.getSelectedItem().toString().trim();

        // Input validation
        if (name.isEmpty() || email.isEmpty() || password.isEmpty() || address.isEmpty() || parentMobile1.isEmpty() || parentMobile2.isEmpty() || parentMobile3.isEmpty()) {
            Toast.makeText(RegisterActivity.this, "Please fill all fields", Toast.LENGTH_SHORT).show();
            return;
        }

        // Email validation
        if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            Toast.makeText(RegisterActivity.this, "Please enter a valid email address", Toast.LENGTH_SHORT).show();
            return;
        }

        // Password validation
        if (password.length() < 6) {
            Toast.makeText(RegisterActivity.this, "Password must be at least 6 characters", Toast.LENGTH_SHORT).show();
            return;
        }

        // Create user with Firebase Authentication
        mAuth.createUserWithEmailAndPassword(email, password)
                .addOnCompleteListener(task -> {
                    if (task.isSuccessful()) {
                        String userId = mAuth.getCurrentUser().getUid();

                        // Save user data to Firebase Realtime Database
                        HashMap<String, Object> userMap = new HashMap<>();
                        userMap.put("name",name);
                        userMap.put("email", email);
                        userMap.put("address", address);
                        userMap.put("state", state);
                        userMap.put("city", city);
                        userMap.put("self_number", parentMobile1);
                        userMap.put("parent_number", parentMobile2);
                        userMap.put("relative_number", parentMobile3);

                        databaseReference.child(userId).setValue(userMap)
                                .addOnCompleteListener(databaseTask -> {
                                    if (databaseTask.isSuccessful()) {
                                        Toast.makeText(RegisterActivity.this, "Registration Successful", Toast.LENGTH_SHORT).show();

                                        // Redirect to MainActivity after successful registration
                                        Intent intent = new Intent(RegisterActivity.this, MainActivity.class);
                                        startActivity(intent);
                                        finish();

                                    } else {
                                        Log.e("Firebase", "Database Save Failed: " + databaseTask.getException().getMessage());
                                        Toast.makeText(RegisterActivity.this, "Failed to save data: " + databaseTask.getException().getMessage(), Toast.LENGTH_SHORT).show();
                                    }
                                });
                    } else {
                        Log.e("Firebase", "Registration Failed: " + task.getException().getMessage());
                        Toast.makeText(RegisterActivity.this, "Registration Failed: " + task.getException().getMessage(), Toast.LENGTH_SHORT).show();
                    }
                });
    }

    @SuppressWarnings("deprecation")
    private void initializeGoogleSignIn() {
        // Configure Google Sign-In to request access to Google Drive
        GoogleSignInOptions gso = new GoogleSignInOptions.Builder(GoogleSignInOptions.DEFAULT_SIGN_IN)
                .requestEmail()
                .requestScopes(new Scope(DriveScopes.DRIVE_FILE)) // Request Drive file access
                .build();

        mGoogleSignInClient = GoogleSignIn.getClient(this, gso);

        // Start sign-in intent
        Intent signInIntent = mGoogleSignInClient.getSignInIntent();
        startActivityForResult(signInIntent, REQUEST_CODE_SIGN_IN);
    }

    @Override
    @SuppressWarnings("deprecation")  // Suppress deprecation warning for GoogleSignInAccount
    protected void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        super.onActivityResult(requestCode, resultCode, data);

        if (requestCode == REQUEST_CODE_SIGN_IN) {
            try {
                GoogleSignInAccount account = GoogleSignIn.getSignedInAccountFromIntent(data).getResult(ApiException.class);
                if (account != null) {
                    Toast.makeText(this, "Google Drive Sign-In Successful!", Toast.LENGTH_SHORT).show();
                    Log.d("GoogleSignIn", "Signed in as: " + account.getEmail());
                    // TODO: Now you can use the account to initialize Google Drive API
                    // For example, build Drive service: Drive driveService = new Drive.Builder(...).setHttpRequestInitializer(account.getRequestInitializer()).build();
                }
            } catch (ApiException e) {
                Log.e("GoogleSignIn", "Sign-in failed: " + e.getStatusCode());
                Toast.makeText(this, "Google Sign-In Failed: " + e.getMessage(), Toast.LENGTH_SHORT).show();
            }
        }
    }
}
