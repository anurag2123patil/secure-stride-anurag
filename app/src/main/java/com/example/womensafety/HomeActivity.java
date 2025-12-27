package com.example.womensafety;
import android.location.Address;
import android.location.Geocoder;
import android.location.Location;
import android.location.LocationManager;
import android.util.Log;

import java.io.IOException;
import java.util.List;
import java.util.Locale;

import static android.content.ContentValues.TAG;

import android.bluetooth.BluetoothAdapter;
import android.bluetooth.BluetoothDevice;
import android.content.BroadcastReceiver;
import android.content.IntentFilter;
import android.os.Bundle;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;



import android.Manifest;
import android.annotation.SuppressLint;
import android.content.ActivityNotFoundException;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.location.Location;
import android.location.LocationManager;
import android.net.Uri;
import android.os.Bundle;
import android.os.Handler;
import android.provider.MediaStore;
import android.speech.RecognitionListener;
import android.speech.RecognizerIntent;
import android.speech.SpeechRecognizer;
import android.telephony.SmsManager;
import android.util.Log;
import android.view.MenuItem;
import android.view.View;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.PopupMenu;
import android.widget.TextView;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;

import com.google.android.gms.location.FusedLocationProviderClient;
import com.google.android.gms.location.LocationServices;
import com.google.android.gms.maps.CameraUpdateFactory;
import com.google.android.gms.maps.GoogleMap;
import com.google.android.gms.maps.MapView;
import com.google.android.gms.maps.OnMapReadyCallback;
import com.google.android.gms.maps.model.LatLng;
import com.google.android.gms.maps.model.MarkerOptions;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;
import com.google.firebase.firestore.auth.User;
import com.google.firebase.storage.UploadTask;

import java.io.UnsupportedEncodingException;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.Objects;
import java.util.Set;


public class HomeActivity extends AppCompatActivity implements OnMapReadyCallback {

    private SpeechRecognizer speechRecognizer;
    private Intent recognizerIntent;
    private boolean isListening = false;
    private TextView sosButton , sharedlocation , username;
    private final Handler handler = new Handler();
    private Set<String> emergencyKeywords;
    private String parentPhoneNumber,parentPhoneNumber2;

    private String cityName;
    private static  int CAMERA_PERMISSION_CODE=100;
    private static int VIDEO_RECORD_CODE=101;
    // maps
    private static final int LOCATION_PERMISSION_REQUEST_CODE = 1001;
    private MapView mapView;
    private GoogleMap googleMap;
    private FusedLocationProviderClient fusedLocationClient;
    private ImageView nav_home , nav_call , nav_vedio , nav_pdf;
    private DatabaseReference databaseReference;
    private String userId;
    private BluetoothReceiver bluetoothReceiver = new BluetoothReceiver();
    private static final String TARGET_DEVICE_NAME = "Airdopes ATOM 81";

    //maps

    public Uri videoPath;
    UploadTask uploadTask;
    ImageView menu ;

    @SuppressLint("MissingInflatedId")
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_home);

//        if (isTargetDeviceConnected()) {
//            Toast.makeText(this, TARGET_DEVICE_NAME + " is already connected", Toast.LENGTH_LONG).show();
//            sendSOS1(); // Call function if already connected
//        }

        IntentFilter filter = new IntentFilter(BluetoothDevice.ACTION_ACL_CONNECTED);
        registerReceiver(bluetoothReceiver, filter);

        Toast.makeText(this, "Bluetooth Receiver Registered", Toast.LENGTH_SHORT).show();

        sosButton = findViewById(R.id.sosButton);
        menu = findViewById(R.id.menu);

        mapView = findViewById(R.id.map_view);
        mapView.onCreate(savedInstanceState);
        mapView.getMapAsync(this);

        // Initialize location services
        fusedLocationClient = LocationServices.getFusedLocationProviderClient(this);

        nav_home = findViewById(R.id.nav_home);
        nav_call = findViewById(R.id.nav_call);
        nav_vedio = findViewById(R.id.nav_video);
        nav_pdf = findViewById(R.id.nav_guidelines);
        sharedlocation = findViewById(R.id.sharedlocation);
        username = findViewById(R.id.username);
        sharedlocation.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                sendSOS1();
                Toast.makeText(HomeActivity.this, "shared location clicked", Toast.LENGTH_SHORT).show();
            }
        });


        nav_call.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                callEmergencyNumber(parentPhoneNumber);
            }
        });

        nav_vedio.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                sendSOS();
            }
        });

        nav_pdf.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                Toast.makeText(HomeActivity.this, "pdf button clicked", Toast.LENGTH_SHORT).show();
                Intent intent = new Intent(HomeActivity.this , guidlines.class);
                startActivity(intent);
            }
        });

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
                    String name = snapshot.child("name").getValue(String.class);

                    Log.d(TAG, "onDataChange user name = " + name);
                    username.setText(name);


                } else {
                    Log.e("UserName", "onDataChange: No data found for user " + userId);
                }
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                Log.e(TAG, "onCancelled: Database error: " + error.getMessage());

            }
        });






        // Check if permission is granted
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.RECORD_AUDIO) != PackageManager.PERMISSION_GRANTED) {
            ActivityCompat.requestPermissions(this, new String[]{Manifest.permission.RECORD_AUDIO}, 1);
        }

        if (ContextCompat.checkSelfPermission(this, Manifest.permission.SEND_SMS) != PackageManager.PERMISSION_GRANTED) {
            ActivityCompat.requestPermissions(this, new String[]{Manifest.permission.SEND_SMS}, 1);
        }

        String userId = Objects.requireNonNull(FirebaseAuth.getInstance().getCurrentUser()).getUid(); // Get current user ID
        Log.d("EmergencyAction", "User ID: " + userId);




        // Initialize SpeechRecognizer
        if (SpeechRecognizer.isRecognitionAvailable(this)) {
            speechRecognizer = SpeechRecognizer.createSpeechRecognizer(this);
        } else {
            Log.e("SpeechRecognition", "SpeechRecognizer not available on this device.");
            return;
        }

        recognizerIntent = new Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH);
        recognizerIntent.putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM);
        recognizerIntent.putExtra(RecognizerIntent.EXTRA_CALLING_PACKAGE, getPackageName());
        // Initialize emergency keywords
        emergencyKeywords = new HashSet<>();
        emergencyKeywords.add("help");
        emergencyKeywords.add("bacho");
        emergencyKeywords.add("koi hai");
        emergencyKeywords.add("please help");
        emergencyKeywords.add("save me");

        // Fetch parent phone number from Firebase
        DatabaseReference parentPhoneRef = FirebaseDatabase.getInstance().getReference("Users/" + userId + "/parent_number");
        DatabaseReference parentPhoneRef2 = FirebaseDatabase.getInstance().getReference("Users/" + userId + "/relative_number");
        DatabaseReference cityNameRef = FirebaseDatabase.getInstance().getReference("Users/" + userId + "/city");

        parentPhoneRef.addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot dataSnapshot) {
                parentPhoneNumber = dataSnapshot.getValue(String.class);
            }

            @Override
            public void onCancelled(@NonNull DatabaseError databaseError) {
                Log.e("Firebase", "Error fetching parent phone number: " + databaseError.getMessage());
            }
        });

        parentPhoneRef2.addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot dataSnapshot) {
                parentPhoneNumber2 = dataSnapshot.getValue(String.class);
            }

            @Override
            public void onCancelled(@NonNull DatabaseError databaseError) {
                Log.e("Firebase", "Error fetching parent phone number: " + databaseError.getMessage());
            }
        });

        cityNameRef.addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot dataSnapshot) {
                cityName = dataSnapshot.getValue(String.class);
            }

            @Override
            public void onCancelled(@NonNull DatabaseError databaseError) {
                Log.e("Firebase", "Error fetching City Name: " + databaseError.getMessage());
            }
        });

        // Set RecognitionListener
        speechRecognizer.setRecognitionListener(new RecognitionListener() {
            @Override
            public void onReadyForSpeech(Bundle params) {}

            @Override
            public void onBeginningOfSpeech() {}

            @Override
            public void onRmsChanged(float rmsdB) {}

            @Override
            public void onBufferReceived(byte[] buffer) {}

            @Override
            public void onEndOfSpeech() {
                if (isListening) {
                    restartListeningWithDelay();
                }
            }

            @Override
            public void onError(int error) {
                Log.e("SpeechRecognition", "Error occurred: " + error);
                // Error handling
                if (isListening) {
                    restartListeningWithDelay();
                }
            }

            @Override
            public void onResults(Bundle results) {
                ArrayList<String> matches = results.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION);
                if (matches != null && !matches.isEmpty()) {
                    Log.d("SpeechRecognition", "Matches: " + matches);
                    for (String result : matches) {
                        if (emergencyKeywords.contains(result.trim().toLowerCase())) {
                            Toast.makeText(HomeActivity.this, "Emergency keyword detected: " + result, Toast.LENGTH_SHORT).show();
                            sendSOS();
//                            Intent intent = new Intent(HomeActivity.this, AutoRecordActivity.class);
//                            startActivity(intent);
//                            finish();
                            break;
                        }
                    }
                } else {
                    Log.e("SpeechRecognition", "No results found.");
                }
                if (isListening) {
                    restartListeningWithDelay();
                }
            }

            @Override
            public void onPartialResults(Bundle partialResults) {}

            @Override
            public void onEvent(int eventType, Bundle params) {}
        });

        // SOS Button Listener
        sosButton.setOnClickListener(v -> {
            if (isListening) {
                stopListening();
            } else {
                startListening();
            }
        });

        menu.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                showPopupMenu(view);
            }
        });


    }


    private boolean isTargetDeviceConnected() {
        BluetoothAdapter bluetoothAdapter = BluetoothAdapter.getDefaultAdapter();
        if (bluetoothAdapter != null && bluetoothAdapter.isEnabled()) {
            Set<BluetoothDevice> pairedDevices = bluetoothAdapter.getBondedDevices();
            for (BluetoothDevice device : pairedDevices) {
                if (TARGET_DEVICE_NAME.equals(device.getName())) {
                    return true;
                }
            }
        }
        return false;
    }


    private class BluetoothReceiver extends BroadcastReceiver {
        @Override
        public void onReceive(Context context, Intent intent) {
            String action = intent.getAction();
            if (BluetoothDevice.ACTION_ACL_CONNECTED.equals(action)) {
                BluetoothDevice device = intent.getParcelableExtra(BluetoothDevice.EXTRA_DEVICE);
                if (device != null && TARGET_DEVICE_NAME.equals(device.getName())) {
                    Toast.makeText(context, TARGET_DEVICE_NAME + " is now connected", Toast.LENGTH_LONG).show();

                    sendSOS1(); // Call the send() function when the target device connects
                    callEmergencyNumber(parentPhoneNumber);
                }
            }
        }
    }


    @SuppressLint("SetTextI18n")
    private void startListening() {
        Log.d("SpeechRecognition", "Starting to listen...");
        isListening = true;
        speechRecognizer.startListening(recognizerIntent);
        sosButton.setText("Stop SOS");
        Toast.makeText(this, "Listening for emergency keywords...", Toast.LENGTH_SHORT).show();
    }

    @SuppressLint("SetTextI18n")
    private void stopListening() {
        isListening = false;
        speechRecognizer.stopListening();
        sosButton.setText("Start SOS");
        Toast.makeText(this, "Stopped listening.", Toast.LENGTH_SHORT).show();
    }

    private void restartListeningWithDelay() {
        handler.postDelayed(() -> {
            if (isListening) {
                speechRecognizer.startListening(recognizerIntent);
            }
        }, 500);
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        unregisterReceiver(bluetoothReceiver);
        if (speechRecognizer != null) {
            speechRecognizer.destroy();
        }
    }
    private void sendSosToSameCityUsers(String cityName, String message) {

        DatabaseReference usersRef = FirebaseDatabase.getInstance().getReference("Users");

        usersRef.addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {

                for (DataSnapshot userSnapshot : snapshot.getChildren()) {

                    String city = userSnapshot.child("city").getValue(String.class);
                    String phone = userSnapshot.child("self_number").getValue(String.class);

                    if (city != null && city.equalsIgnoreCase(cityName)) {

                        if (phone != null && !phone.isEmpty()) {
                            SmsManager sms = SmsManager.getDefault();
                            sms.sendTextMessage(phone, null, message, null, null);
                            Log.d("SOS", "Sent SOS to: " + phone);
                        }
                    }
                }
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {}
        });
    }

    private void sendSOS() {
        if (parentPhoneNumber != null && !parentPhoneNumber.isEmpty()) {
            try {
                LocationManager locationManager = (LocationManager) getSystemService(Context.LOCATION_SERVICE);
                if (ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED && ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_COARSE_LOCATION) != PackageManager.PERMISSION_GRANTED) {
                    // TODO: Consider calling
                    //    ActivityCompat#requestPermissions

                    return;
                }
                Location location = locationManager.getLastKnownLocation(LocationManager.GPS_PROVIDER);

                String locationString = "";
                String locationOfPolice="";
                if (location != null) {
                    locationString += " My location: https://maps.google.com/?q=" + location.getLatitude() + "," + location.getLongitude();
                    locationOfPolice += "https://maps.google.com/?q=" + location.getLatitude() + "," + location.getLongitude();

                }

                SmsManager smsManager = SmsManager.getDefault();
                smsManager.sendTextMessage(parentPhoneNumber, null, "I am in danger! " + locationString + " Please help!", null, null);
                smsManager.sendTextMessage(parentPhoneNumber2, null, "I am in danger! " + locationString + " Please help!", null, null);
                sendSosToSameCityUsers(cityName, locationString);
                Toast.makeText(this, "SOS message sent to parent.", Toast.LENGTH_SHORT).show();
                Intent intent = new Intent(HomeActivity.this, AutoRecordActivity.class);
                intent.putExtra("location",locationOfPolice);
                startActivity(intent);
                finish();
//                callEmergencyNumber(parentPhoneNumber);
            } catch (Exception e) {
                Log.e("SMS", "Error sending SMS: " + e.getMessage());
                Toast.makeText(this, "Failed to send SOS message.", Toast.LENGTH_SHORT).show();
            }
        } else {
            Toast.makeText(this, "Parent phone number not found.", Toast.LENGTH_SHORT).show();
        }
    }

    private void sendSOS1() {
        if (parentPhoneNumber != null && !parentPhoneNumber.isEmpty()) {
            try {
                LocationManager locationManager = (LocationManager) getSystemService(Context.LOCATION_SERVICE);
                if (ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED && ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_COARSE_LOCATION) != PackageManager.PERMISSION_GRANTED) {
                    // TODO: Consider calling
                    //    ActivityCompat#requestPermissions

                    return;
                }
                Location location = locationManager.getLastKnownLocation(LocationManager.GPS_PROVIDER);

                String locationString = "";
                if (location != null) {
                    locationString += " My location: https://maps.google.com/?q=" + location.getLatitude() + "," + location.getLongitude();

                }

                SmsManager smsManager = SmsManager.getDefault();
                smsManager.sendTextMessage(parentPhoneNumber, null, "I am in danger! " + locationString + " Please help!", null, null);
                smsManager.sendTextMessage(parentPhoneNumber2, null, "I am in danger! " + locationString + " Please help!", null, null);
                sendSosToSameCityUsers(cityName, locationString);
                Toast.makeText(this, "SOS message sent to parent.", Toast.LENGTH_SHORT).show();
            } catch (Exception e) {
                Log.e("SMS", "Error sending SMS: " + e.getMessage());
                Toast.makeText(this, "Failed to send SOS message.", Toast.LENGTH_SHORT).show();
            }
        } else {
            Toast.makeText(this, "Parent phone number not found.", Toast.LENGTH_SHORT).show();
        }
    }
    private void callEmergencyNumber(String number) {
        Intent callIntent = new Intent(Intent.ACTION_CALL);
        callIntent.setData(Uri.parse("tel:" + number));

        if (ActivityCompat.checkSelfPermission(this, Manifest.permission.CALL_PHONE) != PackageManager.PERMISSION_GRANTED) {
            Toast.makeText(this, "Call permission not granted!", Toast.LENGTH_LONG).show();
            return;
        }

        startActivity(callIntent);
    }


    private void showPopupMenu(View anchor) {
        PopupMenu popupMenu = new PopupMenu(HomeActivity.this, anchor);
        popupMenu.getMenu().add("Profile");
        popupMenu.getMenu().add("Edit");
        popupMenu.getMenu().add("Logout");
        popupMenu.getMenu().add("Delete account");

        popupMenu.setOnMenuItemClickListener(item -> {
            if (item.getTitle().equals("Profile")) {
                fetchUserData();
            } else if (item.getTitle().equals("Edit")) {
                Toast.makeText(this, "Edit Clicked", Toast.LENGTH_SHORT).show();
                Intent intent = new Intent(HomeActivity.this , EditUserData.class);
                startActivity(intent);
            } else if (item.getTitle().equals("Delete account")) {
                Toast.makeText(this, "Delete account", Toast.LENGTH_SHORT).show();
                logoutAndDeleteUserData();
            } else if (item.getTitle().equals("Logout")) {
                Toast.makeText(this, "Logot button clicked", Toast.LENGTH_SHORT).show();
                // Sign out the user from Firebase Authentication
                FirebaseAuth.getInstance().signOut();
                // Redirect to Login Activity
                redirectToLoginActivity();
            }
            return true;
        });

        popupMenu.show();
    }


    private void logoutAndDeleteUserData() {
        String userId = Objects.requireNonNull(FirebaseAuth.getInstance().getCurrentUser()).getUid();
        // Reference to the user's data in Firebase Realtime Database
        DatabaseReference userRef = FirebaseDatabase.getInstance().getReference("Users").child(userId);

        // Delete user data from Firebase
        userRef.removeValue().addOnCompleteListener(task -> {
            if (task.isSuccessful()) {
                // Sign out the user from Firebase Authentication
                FirebaseAuth.getInstance().signOut();

                // Redirect to Login Activity
                redirectToLoginActivity();
            } else {
                Toast.makeText(HomeActivity.this, "Failed to delete user data", Toast.LENGTH_SHORT).show();
            }
        });
    }

    public void redirectToLoginActivity(){
        // Redirect to Login Activity
        Intent intent = new Intent(HomeActivity.this, MainActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        finish();
    }


    private void fetchUserData() {
        String userId = Objects.requireNonNull(FirebaseAuth.getInstance().getCurrentUser()).getUid();
        DatabaseReference nameRef = FirebaseDatabase.getInstance().getReference("Users/" + userId + "/email");

        nameRef.addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                String name = snapshot.exists() ? snapshot.getValue(String.class) : "N/A";
                fetchMobileData(userId , name);
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                Log.e("Firebase", "Error fetching name: " + error.getMessage());
            }
        });
    }

    private void fetchMobileData(String userId , String name) {
        DatabaseReference mobileRef = FirebaseDatabase.getInstance().getReference("Users/" + userId + "/self_number");

        mobileRef.addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                String mobile = snapshot.exists() ? snapshot.getValue(String.class) : "N/A";
                fetchParentData(userId , name, mobile);
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                Log.e("Firebase", "Error fetching mobile: " + error.getMessage());
            }
        });
    }

    private void fetchParentData( String userId , String name, String mobile) {

        DatabaseReference parentRef = FirebaseDatabase.getInstance().getReference("Users/" + userId + "/parent_number");

        parentRef.addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                String parent = snapshot.exists() ? snapshot.getValue(String.class) : "N/A";
                fetchRelativeData(userId , name, mobile, parent);
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                Log.e("Firebase", "Error fetching parent number: " + error.getMessage());
            }
        });
    }

    private void fetchRelativeData(String userId , String name, String mobile, String parent) {
        DatabaseReference relativeRef = FirebaseDatabase.getInstance().getReference("Users/" + userId + "/relative_number");

        relativeRef.addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                String relative = snapshot.exists() ? snapshot.getValue(String.class) : "N/A";
                showProfileDialog(name, mobile, parent, relative);
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                Log.e("Firebase", "Error fetching relative number: " + error.getMessage());
            }
        });
    }






    private void showProfileDialog(String name, String mobile, String parent, String relative) {
        new androidx.appcompat.app.AlertDialog.Builder(this)
                .setTitle("User Profile")
                .setMessage("Name: " + name + "\nMobile: " + mobile + "\nParent: " + parent + "\nRelative: " + relative)
                .setPositiveButton("OK", (dialog, which) -> dialog.dismiss())
                .show();
    }



    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions, @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == 1) {
            if (grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                if (permissions[0].equals(Manifest.permission.RECORD_AUDIO)) {
                    Toast.makeText(this, "Permission granted for audio recording", Toast.LENGTH_SHORT).show();
                } else if (permissions[0].equals(Manifest.permission.SEND_SMS)) {
                    Toast.makeText(this, "Permission granted for sending SMS", Toast.LENGTH_SHORT).show();
                }
            } else {
                if (permissions[0].equals(Manifest.permission.RECORD_AUDIO)) {
                    Toast.makeText(this, "Permission denied for audio recording", Toast.LENGTH_SHORT).show();
                } else if (permissions[0].equals(Manifest.permission.SEND_SMS)) {
                    Toast.makeText(this, "Permission denied for sending SMS", Toast.LENGTH_SHORT).show();
                }
            }
        }
        if (requestCode == LOCATION_PERMISSION_REQUEST_CODE) {
            if (grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                enableMyLocation();
            } else {
                Toast.makeText(this, "Location permission denied", Toast.LENGTH_SHORT).show();
            }
        }
    }
    @Override
    public void onMapReady(@NonNull GoogleMap map) {
        googleMap = map;

        // Enable my location button if permission is granted
        if (checkLocationPermission()) {
            enableMyLocation();
        } else {
            requestLocationPermission();
        }
    }

    private boolean checkLocationPermission() {
        return ContextCompat.checkSelfPermission(this,
                Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED;
    }

    private void requestLocationPermission() {
        ActivityCompat.requestPermissions(this,
                new String[]{Manifest.permission.ACCESS_FINE_LOCATION},
                LOCATION_PERMISSION_REQUEST_CODE);
    }

    private void enableMyLocation() {
        if (googleMap != null && checkLocationPermission()) {
            googleMap.setMyLocationEnabled(true);

            // Get last known location and move camera there
            fusedLocationClient.getLastLocation()
                    .addOnSuccessListener(this, location -> {
                        if (location != null) {
                            LatLng currentLocation = new LatLng(
                                    location.getLatitude(),
                                    location.getLongitude()
                            );

                            // Add marker for current location
                            googleMap.addMarker(new MarkerOptions()
                                    .position(currentLocation)
                                    .title("Current Location"));

                            // Move camera to current location with zoom level 15
                            googleMap.moveCamera(CameraUpdateFactory.newLatLngZoom(
                                    currentLocation, 15f));
                        }
                    });
        }
    }



    @Override
    public void onPointerCaptureChanged(boolean hasCapture) {
        super.onPointerCaptureChanged(hasCapture);
    }
}