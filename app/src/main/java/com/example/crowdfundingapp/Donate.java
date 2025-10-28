package com.example.crowdfundingapp;

import android.content.ContentValues;
import android.graphics.Bitmap;
import android.graphics.Color;
import android.net.Uri;
import android.os.Bundle;
import android.os.Environment;
import android.provider.MediaStore;
import android.util.Log;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.Spinner;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.cardview.widget.CardView;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.DocumentReference;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FieldValue;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.Transaction;
import com.google.zxing.BarcodeFormat;
import com.google.zxing.MultiFormatWriter;
import com.google.zxing.WriterException;
import com.google.zxing.common.BitMatrix;

import java.io.IOException;
import java.io.OutputStream;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;
import java.util.Objects;
import java.util.Random;
import android.Manifest;
import android.content.pm.PackageManager;
import android.os.Build; // Added for Build.VERSION check

public class Donate extends AppCompatActivity {

    private Spinner bankSpinner;
    private EditText amountEditText;
    private Button proceedButton;
    private CardView donationCard;
    private LinearLayout qrCodeContainer;
    private ImageView qrCodeImageView, backBtn;
    private Button downloadButton;
    private String selectedBank = "";
    private String campaignId = null; // New variable to store the campaign ID

    private FirebaseAuth mAuth;
    private FirebaseFirestore db;
    private FirebaseUser currentUser;
    private static final String TAG = "DonateActivity";

    private static final int PERMISSION_REQUEST_CODE = 100;
    private static final String KARMA_PAYMENT_ID = "This is a test transaction from DrukDonation app.";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.donate);

        // 1. Initialize UI components
        bankSpinner = findViewById(R.id.bank_spinner);
        amountEditText = findViewById(R.id.edittext_amount_entered);
        proceedButton = findViewById(R.id.proceed_button);
        donationCard = findViewById(R.id.donation_card);
        qrCodeContainer = findViewById(R.id.qr_code_container);
        qrCodeImageView = findViewById(R.id.qr_code_image_view);
        downloadButton = findViewById(R.id.download_button);
        backBtn = findViewById(R.id.back_button);
        backBtn.setOnClickListener(v -> {
            finish();
        });

        // for updating amount
        mAuth = FirebaseAuth.getInstance();
        db = FirebaseFirestore.getInstance();
        currentUser = mAuth.getCurrentUser();

        if (currentUser == null) {
            Toast.makeText(this, "User not logged in.", Toast.LENGTH_LONG).show();
            // Optionally redirect to login screen
            return;
        }

        // >>> GET CAMPAIGN ID FROM INTENT <<<
        if (getIntent().getExtras() != null) {
            campaignId = getIntent().getStringExtra("CAMPAIGN_ID");
            if (campaignId == null) {
                Log.e(TAG, "No CAMPAIGN_ID found in Intent extras.");
            }
        } else {
            Log.e(TAG, "Intent extras are null. Cannot retrieve CAMPAIGN_ID.");
        }


        // 2. Setup Preset Button Listeners
        findViewById(R.id.hundred).setOnClickListener(v -> amountEditText.setText("100.00"));
        findViewById(R.id.twoHundred).setOnClickListener(v -> amountEditText.setText("200.00"));
        findViewById(R.id.fiveHundred).setOnClickListener(v -> amountEditText.setText("500.00"));
        findViewById(R.id.oneThousand).setOnClickListener(v -> amountEditText.setText("1000.00"));

        // 3. Setup the Bank Spinner
        setupBankSpinner();

        // 4. Setup the Proceed Button Listener
        proceedButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                handleProceedClick();
            }
        });

        // 5. Setup Download Button Listener
        downloadButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                checkStoragePermissionAndSaveQr();
            }
        });

        // 6. Setup Cancel Button
        Button cancelButton = findViewById(R.id.cancel_button);
        if (cancelButton != null) {
            cancelButton.setOnClickListener(v -> finish());
        }
    }

    private void setupBankSpinner() {
        ArrayAdapter<CharSequence> adapter = ArrayAdapter.createFromResource(
                this,
                R.array.bank_options,
                android.R.layout.simple_spinner_item
        );
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        bankSpinner.setAdapter(adapter);

        bankSpinner.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                if (position > 0) {
                    selectedBank = parent.getItemAtPosition(position).toString();
                } else {
                    selectedBank = "";
                }
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {
                selectedBank = "";
            }
        });
    }

    private void handleProceedClick() {
        String amountStr = amountEditText.getText().toString().trim();

        if (amountStr.equals("0.00")) {
            amountStr = "0";
        }

        if (amountStr.isEmpty() || amountStr.equals("0")) {
            Toast.makeText(this, "Please enter a valid donation amount.", Toast.LENGTH_SHORT).show();
            return;
        }

        double donationAmount;
        try {
            donationAmount = Double.parseDouble(amountStr.trim());
            if (donationAmount <= 0) {
                Toast.makeText(this, "Donation amount must be greater than 0.", Toast.LENGTH_SHORT).show();
                return;
            }
        } catch (NumberFormatException e) {
            Toast.makeText(this, "Invalid number format for donation amount.", Toast.LENGTH_SHORT).show();
            return;
        }

        if (selectedBank.isEmpty()) {
            Toast.makeText(this, "Please select a bank.", Toast.LENGTH_SHORT).show();
            return;
        }

        String qrData = String.format("PAYMENT_REQUEST|ID=%s|AMOUNT=%.2f|BANK=%s",
                KARMA_PAYMENT_ID, donationAmount, selectedBank);

        Bitmap qrBitmap = generateQRCode(qrData);

        if (qrBitmap != null) {
            qrCodeImageView.setImageBitmap(qrBitmap);

            if (donationCard != null) {
                donationCard.setVisibility(View.GONE);
            }
            qrCodeContainer.setVisibility(View.VISIBLE);

            Toast.makeText(this, "QR Code generated. Please scan to complete payment.", Toast.LENGTH_LONG).show();
            updateDonationInFirestore(donationAmount, selectedBank);
        } else {
            Toast.makeText(this, "Failed to create QR code bitmap.", Toast.LENGTH_SHORT).show();
        }
    }

    private Bitmap generateQRCode(String content) {
        // used zxing library to encode it into bitmap
        try {
            // takes the text data and applis QR code generation algorithm
            BitMatrix bitMatrix = new MultiFormatWriter().encode(
                    content, // this is payment string
                    BarcodeFormat.QR_CODE, // specify that desired output is QR code.
                    500,  // width
                    500   // height in pixels
            );
            // result is a bit matrix. 2D array of boolean values. True = black, false = white

            // converting bit matrix into  bitmap
            int width = bitMatrix.getWidth(); // Retrieves width
            int height = bitMatrix.getHeight(); // Retrieves height
            int[] pixels = new int[width * height];// single array of integers

            // outer loop for y coordinate of bit matrix
            for (int y = 0; y < height; y++) {
                int offset = y * width;
                for (int x = 0; x < width; x++) {
                    pixels[offset + x] = bitMatrix.get(x, y) ? Color.BLACK : Color.WHITE;
                }
            }

            Bitmap bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888);
            bitmap.setPixels(pixels, 0, width, 0, 0, width, height);
            return bitmap;

        } catch (WriterException e) {
            e.printStackTrace();
            return null;
        }
    }

    /**
     * Checks storage permission based on Android version.
     * Uses Scoped Storage (no permission needed) for API 29+,
     * and requests WRITE_EXTERNAL_STORAGE for older devices.
     */
    private void checkStoragePermissionAndSaveQr() {
        // If the device is running Android 10 (API 29) or higher,
        // MediaStore access to public directories doesn't require WRITE_EXTERNAL_STORAGE permission.
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            saveQrCodeToStorage();
        } else if (ContextCompat.checkSelfPermission(this, Manifest.permission.WRITE_EXTERNAL_STORAGE)
                == PackageManager.PERMISSION_GRANTED) {
            // Permission already granted on older device
            saveQrCodeToStorage();
        } else {
            // Request permission on older device
            ActivityCompat.requestPermissions(this,
                    new String[]{Manifest.permission.WRITE_EXTERNAL_STORAGE},
                    PERMISSION_REQUEST_CODE);
        }
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, String[] permissions, int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        // Only handle the permission result for older devices (< API 29)
        if (requestCode == PERMISSION_REQUEST_CODE && Build.VERSION.SDK_INT < Build.VERSION_CODES.Q) {
            if (grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                saveQrCodeToStorage();
            } else {
                Toast.makeText(this, "Permission denied. Cannot download image.", Toast.LENGTH_SHORT).show();
            }
        }
    }

    /**
     * Saves the QR code Bitmap to the device's Pictures directory using MediaStore (modern Android practice).
     */
    private void saveQrCodeToStorage() {
        // Retrieve the Bitmap from the ImageView
        Bitmap qrBitmap = ((android.graphics.drawable.BitmapDrawable) qrCodeImageView.getDrawable()).getBitmap();
        if (qrBitmap == null) {
            Toast.makeText(this, "QR Code is not ready to be saved.", Toast.LENGTH_SHORT).show();
            return;
        }

        // 1. Define image properties and file name
        String fileName = "DrukFunding_QR_" + new Random().nextInt(100000) + ".png";
        ContentValues values = new ContentValues();
        values.put(MediaStore.Images.Media.DISPLAY_NAME, fileName);
        values.put(MediaStore.Images.Media.MIME_TYPE, "image/png");
        // Use MediaStore.Images.Media.RELATIVE_PATH for scoped storage (Android 10+)
        values.put(MediaStore.Images.Media.RELATIVE_PATH, Environment.DIRECTORY_PICTURES);

        // 2. Insert the image placeholder into MediaStore
        Uri uri = getContentResolver().insert(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, values);

        if (uri == null) {
            Toast.makeText(this, "Failed to create new MediaStore record.", Toast.LENGTH_SHORT).show();
            return;
        }

        // 3. Write the Bitmap data to the Uri using try-with-resources for auto-closing
        try (OutputStream outputStream = getContentResolver().openOutputStream(uri)) {
            if (outputStream != null) {
                qrBitmap.compress(Bitmap.CompressFormat.PNG, 100, outputStream);
                // The stream is automatically closed by try-with-resources
                Toast.makeText(this, "QR Code saved to Gallery!", Toast.LENGTH_LONG).show();
            } else {
                Toast.makeText(this, "Failed to open output stream for saving.", Toast.LENGTH_SHORT).show();
            }
        } catch (IOException e) {
            e.printStackTrace();
            Toast.makeText(this, "Failed to save QR code: " + e.getMessage(), Toast.LENGTH_SHORT).show();
        }
    }

    private void updateDonationInFirestore(double donationAmount, String bankUsed) {
        if (currentUser == null) {
            return;
        }

        // Get a reference to the user's document
        if (campaignId != null) {
            final DocumentReference campaignRef = db.collection("campaigns").document(campaignId);

            // Use a transaction for the campaign update as well for safety
            db.runTransaction((Transaction.Function<Void>) transaction -> {
                DocumentSnapshot campaignSnapshot = transaction.get(campaignRef);
                if (campaignSnapshot.exists()) {
                    // This line updates the currentFunds field!
                    transaction.update(campaignRef, "currentFunds", FieldValue.increment(donationAmount));

                    // This line also adds the donation record to the campaign's document (optional but good for tracking)
                    //transaction.update(campaignRef, "donations", FieldValue.arrayUnion(donationRecord));
                }
                return null;
            }).addOnSuccessListener(aVoid -> {
                Log.d(TAG, "Campaign funds updated successfully.");
            }).addOnFailureListener(e -> {
                Log.e(TAG, "Error updating campaign funds: " + e.getMessage());
            });
        }
    }
}