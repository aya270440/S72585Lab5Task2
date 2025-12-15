package com.umt.actioncalllab;

import android.Manifest;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.net.Uri;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;

public class MainActivity extends AppCompatActivity {

    private static final int PERMISSION_REQUEST_CODE = 1;
    EditText etPhone;
    Button btnCall;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        etPhone = findViewById(R.id.edtPhone);
        btnCall = findViewById(R.id.btnCall);

        btnCall.setOnClickListener(v -> {
            String number = etPhone.getText().toString().trim();
            if (number.isEmpty()) {
                Toast.makeText(this, "Please enter a phone number", Toast.LENGTH_SHORT).show();
                return;
            }
            // Start the process: check permission before making the call
            checkCallPermission();
        });
    }

    // -----------------------------------------------------------
    // 1. PERMISSION CHECKING AND REQUESTING
    // -----------------------------------------------------------

    private void checkCallPermission() {
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.CALL_PHONE) != PackageManager.PERMISSION_GRANTED) {
            // Permission is NOT granted, request it
            ActivityCompat.requestPermissions(this,
                    new String[]{Manifest.permission.CALL_PHONE},
                    PERMISSION_REQUEST_CODE);
        } else {
            // Permission is already granted, proceed to call
            makePhoneCall();
        }
    }

    // -----------------------------------------------------------
    // 2. HANDLING THE PERMISSION RESULT
    // -----------------------------------------------------------

    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions, @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);

        if (requestCode == PERMISSION_REQUEST_CODE) {
            if (grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                // Permission was granted by the user
                makePhoneCall();
            } else {
                // Permission was denied by the user
                Toast.makeText(this, "Call Permission Denied. Cannot place call.", Toast.LENGTH_LONG).show();
            }
        }
    }

    // -----------------------------------------------------------
    // 3. CORE ACTION_CALL IMPLEMENTATION
    // -----------------------------------------------------------

    private void makePhoneCall() {
        String number = etPhone.getText().toString().trim();

        // Final check before placing the call
        if (number.isEmpty()) {
            Toast.makeText(this, "Error: Phone number is missing.", Toast.LENGTH_SHORT).show();
            return;
        }

        // ACTION_CALL requires CALL_PHONE permission and initiates the call immediately
        Intent callIntent = new Intent(Intent.ACTION_CALL);
        callIntent.setData(Uri.parse("tel:" + number));

        try {
            startActivity(callIntent);
        } catch (SecurityException e) {
            // This catch block handles cases where the system mistakenly missed the permission check
            Toast.makeText(this, "Security Error: Permission check failed.", Toast.LENGTH_SHORT).show();
            e.printStackTrace();
        }
    }
}