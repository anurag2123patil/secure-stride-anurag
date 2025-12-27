package com.example.womensafety;

import android.Manifest;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.hardware.Camera;
import android.media.MediaRecorder;
import android.os.Bundle;
import android.os.Environment;
import android.util.Log;
import android.view.SurfaceHolder;
import android.view.SurfaceView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;

import com.google.android.gms.auth.api.signin.GoogleSignIn;
import com.google.android.gms.auth.api.signin.GoogleSignInAccount;
import com.google.android.gms.auth.api.signin.GoogleSignInClient;
import com.google.android.gms.auth.api.signin.GoogleSignInOptions;
import com.google.android.gms.common.api.Scope;
import com.google.api.client.googleapis.extensions.android.gms.auth.GoogleAccountCredential;
import com.google.api.client.http.FileContent;
import com.google.api.client.http.javanet.NetHttpTransport;
import com.google.api.client.json.gson.GsonFactory;
import com.google.api.services.drive.Drive;
import com.google.api.services.drive.DriveScopes;
import com.google.api.services.drive.model.File;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

import java.io.IOException;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import java.util.Objects;

public class AutoRecordActivity extends AppCompatActivity {

    private static final String TAG = "AutoRecordActivity";
    private static final int CAMERA_PERMISSION_CODE = 100;
    private static final int RC_SIGN_IN = 9001;

    private Camera camera;
    private SurfaceView surfaceView;
    private MediaRecorder mediaRecorder;
    private boolean isRecording = false;
    private String videoFilePath,locationString;
    private String selfPhoneNumber,selfaddress,parentnumber,name;
    private FirebaseAuth mAuth;
    private DatabaseReference databaseReference;
    private GoogleSignInClient mGoogleSignInClient;
    private Drive driveService;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_auto_record);
        Bundle bundle = getIntent().getExtras();
        if(bundle.getString("location")!= null)
        {
            locationString = bundle.getString("location");
//            Toast.makeText(this,locationString,Toast.LENGTH_SHORT).show();
        }
        String userId = Objects.requireNonNull(FirebaseAuth.getInstance().getCurrentUser()).getUid(); // Get current user ID
        DatabaseReference selfPhoneRef = FirebaseDatabase.getInstance().getReference("Users/" + userId + "/self_number");
        DatabaseReference selfaddressRef = FirebaseDatabase.getInstance().getReference("Users/" + userId + "/address");
        DatabaseReference parentnumberref = FirebaseDatabase.getInstance().getReference("Users/" + userId + "/parent_number");
        DatabaseReference nameref = FirebaseDatabase.getInstance().getReference("Users/" + userId + "/name");


        selfPhoneRef.addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot dataSnapshot) {
                selfPhoneNumber = dataSnapshot.getValue(String.class);


            }

            @Override
            public void onCancelled(@NonNull DatabaseError databaseError) {
                Log.e("Firebase", "Error fetching self phone number: " + databaseError.getMessage());
            }
        });
        selfaddressRef.addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot dataSnapshot) {
                selfaddress = dataSnapshot.getValue(String.class);


            }

            @Override
            public void onCancelled(@NonNull DatabaseError databaseError) {
                Log.e("Firebase", "address: " + databaseError.getMessage());
            }
        });

        parentnumberref.addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot dataSnapshot) {
                parentnumber = dataSnapshot.getValue(String.class);


            }

            @Override
            public void onCancelled(@NonNull DatabaseError databaseError) {
                Log.e("Firebase", "address: " + databaseError.getMessage());
            }
        });

        nameref.addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot dataSnapshot) {
                name = dataSnapshot.getValue(String.class);


            }

            @Override
            public void onCancelled(@NonNull DatabaseError databaseError) {
                Log.e("Firebase", "address: " + databaseError.getMessage());
            }
        });

        surfaceView = findViewById(R.id.surfaceView);
        surfaceView.getHolder().addCallback(surfaceCallback);

        initializeGoogleSignIn();
        checkPermissions();
    }
    @SuppressWarnings("deprecation")
    private void initializeGoogleSignIn() {
        GoogleSignInOptions gso = new GoogleSignInOptions.Builder(GoogleSignInOptions.DEFAULT_SIGN_IN)
                .requestEmail()
                .requestScopes(new Scope(DriveScopes.DRIVE_FILE))
                .build();

        mGoogleSignInClient = GoogleSignIn.getClient(this, gso);
    }

    private void checkPermissions() {
        String[] requiredPermissions = {
                Manifest.permission.CAMERA,
                Manifest.permission.RECORD_AUDIO,
                Manifest.permission.WRITE_EXTERNAL_STORAGE,
                Manifest.permission.INTERNET
        };

        if (!hasPermissions(requiredPermissions)) {
            ActivityCompat.requestPermissions(this, requiredPermissions, CAMERA_PERMISSION_CODE);
        }
    }

    private boolean hasPermissions(String[] permissions) {
        for (String permission : permissions) {
            if (ContextCompat.checkSelfPermission(this, permission) != PackageManager.PERMISSION_GRANTED) {
                return false;
            }
        }
        return true;
    }

    private final SurfaceHolder.Callback surfaceCallback = new SurfaceHolder.Callback() {
        @Override
        public void surfaceCreated(@NonNull SurfaceHolder holder) {
            try {
                setupCamera(holder);
            } catch (Exception e) {
                Log.e(TAG, "Camera setup error", e);
                Toast.makeText(AutoRecordActivity.this, "Failed to set up camera", Toast.LENGTH_SHORT).show();
            }
        }

        @Override
        public void surfaceChanged(@NonNull SurfaceHolder holder, int format, int width, int height) {
            restartCameraPreview(holder);
        }

        @Override
        public void surfaceDestroyed(@NonNull SurfaceHolder holder) {
            releaseCamera();
        }
    };
    @SuppressWarnings("deprecation")
    private void setupCamera(SurfaceHolder holder) throws IOException {
        releaseCamera();

        camera = Camera.open();
        if (camera == null) {
            throw new IOException("Camera unavailable");
        }

        camera.setDisplayOrientation(90);
        camera.setPreviewDisplay(holder);
        camera.startPreview();

        surfaceView.postDelayed(this::startRecording, 1000); // Delay for camera initialization
    }
    @SuppressWarnings("deprecation")
    private void restartCameraPreview(SurfaceHolder holder) {
        if (camera != null) {
            camera.stopPreview();
            try {
                camera.setPreviewDisplay(holder);
                camera.startPreview();
            } catch (IOException e) {
                Log.e(TAG, "Error restarting camera preview", e);
            }
        }
    }
    @SuppressWarnings("deprecation")
    private void startRecording() {
        if (camera == null || isRecording) return;

        try {
            camera.unlock();
            mediaRecorder = new MediaRecorder();
            configureMediaRecorder();

            mediaRecorder.prepare();
            mediaRecorder.start();
            isRecording = true;

            surfaceView.postDelayed(this::stopRecording, 5000); // Stop recording after 10 seconds
        } catch (Exception e) {
            Log.e(TAG, "Error starting recording", e);
        }
    }
    @SuppressWarnings("deprecation")
    private void configureMediaRecorder() throws IOException {
        mediaRecorder.setCamera(camera);
        mediaRecorder.setAudioSource(MediaRecorder.AudioSource.CAMCORDER);
        mediaRecorder.setVideoSource(MediaRecorder.VideoSource.CAMERA);
        mediaRecorder.setOutputFormat(MediaRecorder.OutputFormat.MPEG_4);
        mediaRecorder.setAudioEncoder(MediaRecorder.AudioEncoder.AAC);
        mediaRecorder.setVideoEncoder(MediaRecorder.VideoEncoder.H264);
        mediaRecorder.setOrientationHint(90);

        java.io.File outputFile = new java.io.File(Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_MOVIES),
                "video_" + System.currentTimeMillis() + ".mp4");
        videoFilePath = outputFile.getAbsolutePath();
        mediaRecorder.setOutputFile(videoFilePath);
        mediaRecorder.setPreviewDisplay(surfaceView.getHolder().getSurface());
    }

    private void stopRecording() {
        if (!isRecording) return;

        try {
            mediaRecorder.stop();
            Toast.makeText(this, "Video recorded, preparing to upload...", Toast.LENGTH_SHORT).show();
            startDriveUpload();
        } catch (Exception e) {
            Log.e(TAG, "Error stopping recording", e);
        } finally {
            releaseMediaRecorder();
            releaseCamera();
            isRecording = false;
        }
    }
    @SuppressWarnings("deprecation")
    private void startDriveUpload() {
        GoogleSignInAccount account = GoogleSignIn.getLastSignedInAccount(this);

        if (account != null && account.getGrantedScopes().contains(new Scope(DriveScopes.DRIVE_FILE))) {
            setupDriveAndUpload(account);
        } else {
            mGoogleSignInClient.silentSignIn()
                    .addOnSuccessListener(this::setupDriveAndUpload)
                    .addOnFailureListener(e -> {
                        signIn();
                    });
        }
    }
    private void makeVideoPublic(String fileId) {
        new Thread(() -> {
            try {
                com.google.api.services.drive.model.Permission permission = new com.google.api.services.drive.model.Permission()
                        .setType("anyone")
                        .setRole("reader");

                driveService.permissions().create(fileId, permission).execute();
                Log.d(TAG, "Video is now public!");


            } catch (Exception e) {
                Log.e(TAG, "Failed to make video public", e);
            }
        }).start();
    }
    private void saveToDatabase(String mobileNumber, String videoLink,String name, String address, String parent_number) {
        FirebaseDatabase database = FirebaseDatabase.getInstance();
        DatabaseReference ref = database.getReference("links");

        // Creating a unique ID for each entry
        String entryId = ref.push().getKey();

        // Creating a HashMap to store data
        Map<String, Object> dataMap = new HashMap<>();
        dataMap.put("mobileNumber", mobileNumber);
        dataMap.put("videoLink", videoLink);
        dataMap.put("name", name);
        dataMap.put("address", address);
        dataMap.put("parentNumber", parent_number);
        dataMap.put("Location", locationString);
        // Saving data to Firebase
        if (entryId != null) {
            ref.child(entryId).setValue(dataMap)
                    .addOnSuccessListener(aVoid ->
                            Toast.makeText(this, "Data saved successfully!", Toast.LENGTH_SHORT).show()
                    )
                    .addOnFailureListener(e ->
                            Toast.makeText(this, "Failed to save data!", Toast.LENGTH_SHORT).show()
                    );
        }
    }

    @SuppressWarnings("deprecation")
    private void signIn() {
        Intent signInIntent = mGoogleSignInClient.getSignInIntent();
        startActivityForResult(signInIntent, RC_SIGN_IN);
    }
    @SuppressWarnings("deprecation")
    @Override
    public void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == RC_SIGN_IN && resultCode == RESULT_OK) {
            Log.d(TAG, "Sign-in successful, proceeding with Google Drive setup");
            GoogleSignIn.getSignedInAccountFromIntent(data)
                    .addOnSuccessListener(this::setupDriveAndUpload)
                    .addOnFailureListener(e -> {
                        Log.e(TAG, "Sign-in failed", e);
                        gotohomeactivity();
                    });
        } else {
            Log.e(TAG, "Sign-in failed with resultCode: " + resultCode);
        }
    }
    @SuppressWarnings("deprecation")
    private void setupDriveAndUpload(GoogleSignInAccount account) {
        Log.d(TAG, "Setting up Google Drive with account: " + account.getEmail());

        GoogleAccountCredential credential = GoogleAccountCredential.usingOAuth2(
                this,
                Collections.singleton(DriveScopes.DRIVE_FILE)
        );
        credential.setSelectedAccount(account.getAccount());

        driveService = new Drive.Builder(
                new NetHttpTransport(),
                new GsonFactory(),
                credential)
                .setApplicationName("WomenSafety")
                .build();


        Log.d(TAG, "Drive service initialized, starting video upload...");
        uploadVideo();
    }

    private void uploadVideo() {
        new Thread(() -> {
            try {
                Log.d(TAG, "Starting video upload process");

                java.io.File videoFile = new java.io.File(videoFilePath);
                if (!videoFile.exists()) {
                    Log.e(TAG, "Video file does not exist at: " + videoFilePath);
                    runOnUiThread(() -> {
                        Toast.makeText(this, "Video file not found", Toast.LENGTH_SHORT).show();
                        gotohomeactivity();
                    });
                    return;
                }
                Log.d(TAG, "Video file found: " + videoFile.getAbsolutePath());

                File fileMetadata = new File();
                fileMetadata.setName("safety_video_" + System.currentTimeMillis() + ".mp4");

                FileContent mediaContent = new FileContent("video/mp4", videoFile);
                Log.d(TAG, "Preparing to upload the video to Google Drive");

                File uploadedFile = driveService.files().create(fileMetadata, mediaContent)
                        .setFields("id, webViewLink")
                        .execute();

                Log.d(TAG, "Video uploaded successfully, File ID: " + uploadedFile.getId());
                String fileLink = uploadedFile.getWebViewLink();
                Log.d(TAG, "File link: " + fileLink);
                makeVideoPublic(uploadedFile.getId());
                runOnUiThread(() -> {
                    Toast.makeText(this, "Video uploaded successfully", Toast.LENGTH_LONG).show();
                    saveToDatabase(selfPhoneNumber, fileLink, name, selfaddress, parentnumber);

//                    Toast.makeText(this, "Video uploaded successfully!\nLink: " + fileLink, Toast.LENGTH_LONG).show();
                    gotohomeactivity();
                });

            } catch (Exception e) {
                Log.e(TAG, "Failed to upload video", e);
                runOnUiThread(() -> {
                    Toast.makeText(this, "Failed to upload video", Toast.LENGTH_SHORT).show();
                    gotohomeactivity();
                });
            }
        }).start();
    }


    private void releaseCamera() {
        if (camera != null) {
            camera.release();
            camera = null;
        }
    }

    private void releaseMediaRecorder() {
        if (mediaRecorder != null) {
            mediaRecorder.release();
            mediaRecorder = null;
        }
    }

    @Override
    protected void onPause() {
        super.onPause();
        releaseCamera();
        releaseMediaRecorder();
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        releaseCamera();
        releaseMediaRecorder();
    }

    public void gotohomeactivity() {
        Intent intent = new Intent(AutoRecordActivity.this, HomeActivity.class);
        startActivity(intent);
        finish();
    }
}