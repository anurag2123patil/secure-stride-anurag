package com.example.womensafety;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;  // Import Log for debugging
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

import java.util.HashMap;
import java.util.Map;

public class EditUserData extends AppCompatActivity {
    private static final String TAG = "EditUserData";  // Tag for logs

    private EditText parentNumber;
    private EditText relativeNumber;
    private Button save;
    private DatabaseReference databaseReference;
    private String userId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_edit_user_data);

        Log.d(TAG, "onCreate: Activity started");

        // Initialize UI elements
        parentNumber = findViewById(R.id.parentMobile2Input);
        relativeNumber = findViewById(R.id.parentMobile3Input);
        save = findViewById(R.id.SaveButton);

        // Get the current user ID
        FirebaseUser user = FirebaseAuth.getInstance().getCurrentUser();
        if (user != null) {
            userId = user.getUid();
            databaseReference = FirebaseDatabase.getInstance().getReference("Users").child(userId);
            Log.d(TAG, "onCreate: User ID = " + userId);
        } else {
            Log.e(TAG, "onCreate: User is null. Authentication issue.");
            Toast.makeText(this, "User not authenticated!", Toast.LENGTH_SHORT).show();
            return;
        }

        // Fetch and display user data in real-time
        databaseReference.addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                if (snapshot.exists()) {
                    Log.d(TAG, "onDataChange: Data exists, retrieving user data");

                    // Retrieve existing user data safely
                    String parent = snapshot.child("parent_number").getValue(String.class);
                    String relative = snapshot.child("relative_number").getValue(String.class);

                    Log.d(TAG, "onDataChange: parent_number = " + parent);
                    Log.d(TAG, "onDataChange: relative_number = " + relative);

                    // Handle null values
                    if (parent != null) parentNumber.setText(parent);
                    if (relative != null) relativeNumber.setText(relative);
                } else {
                    Log.e(TAG, "onDataChange: No data found for user " + userId);
                }
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                Log.e(TAG, "onCancelled: Database error: " + error.getMessage());
                Toast.makeText(EditUserData.this, "Failed to load data!", Toast.LENGTH_SHORT).show();
            }
        });

        // Update button click listener
        save.setOnClickListener(v -> updateProfile());
    }

    // Update profile data in Firebase
    private void updateProfile() {
        Log.d(TAG, "updateProfile: Updating profile...");

        String parentNum = parentNumber.getText().toString().trim();
        String relativeNum = relativeNumber.getText().toString().trim();

        Log.d(TAG, "updateProfile: Parent Number Entered = " + parentNum);
        Log.d(TAG, "updateProfile: Relative Number Entered = " + relativeNum);

        if (!parentNum.isEmpty() && !relativeNum.isEmpty()) {
            Map<String, Object> updates = new HashMap<>();
            updates.put("parent_number", parentNum);  // ✅ Correct key
            updates.put("relative_number", relativeNum);  // ✅ Correct key

            Log.d(TAG, "updateProfile: Sending updates to Firebase...");

            databaseReference.updateChildren(updates)
                    .addOnSuccessListener(aVoid -> {
                        Log.d(TAG, "updateProfile: Profile successfully updated.");
                        Toast.makeText(getApplicationContext(), "Profile Updated!", Toast.LENGTH_SHORT).show();
                        Intent intent = new Intent(EditUserData.this , HomeActivity.class);
                        startActivity(intent);
                        finish();
                    })
                    .addOnFailureListener(e -> {
                        Log.e(TAG, "updateProfile: Update Failed! Error: " + e.getMessage());
                        Toast.makeText(getApplicationContext(), "Update Failed!", Toast.LENGTH_SHORT).show();

                    });
        } else {
            Log.e(TAG, "updateProfile: Fields cannot be empty!");
            Toast.makeText(getApplicationContext(), "Fields cannot be empty!", Toast.LENGTH_SHORT).show();
        }
    }
}
