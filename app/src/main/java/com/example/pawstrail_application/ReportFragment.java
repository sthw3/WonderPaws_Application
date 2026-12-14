package com.example.pawstrail_application;

import android.Manifest;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.Fragment;

import com.google.android.gms.location.LocationServices;
import com.google.android.gms.location.Priority;

import java.util.Locale;

public class ReportFragment extends Fragment {

    private Spinner spinnerAnimalType, spinnerCondition;
    private EditText etName, etSituation;
    private TextView tvSelectedLocation;
    private ImageView imgAnimal;

    private ActivityResultLauncher<String> imagePicker;
    private ActivityResultLauncher<Intent> locationPickerLauncher;

    private Uri selectedImageUri;

    // Selected location
    private double selectedLatitude;
    private double selectedLongitude;
    private boolean locationSelected = false;

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        // Image Picker
        imagePicker = registerForActivityResult(
                new ActivityResultContracts.GetContent(),
                uri -> {
                    if (uri != null) {
                        selectedImageUri = uri;
                        imgAnimal.setImageURI(uri);
                        imgAnimal.setVisibility(View.VISIBLE);
                    }
                });

        // Location Picker
        locationPickerLauncher = registerForActivityResult(
                new ActivityResultContracts.StartActivityForResult(),
                result -> {
                    if (result.getResultCode() == android.app.Activity.RESULT_OK
                            && result.getData() != null) {
                        setLocation(
                                result.getData().getDoubleExtra("latitude", 0),
                                result.getData().getDoubleExtra("longitude", 0));
                    }
                });
    }

    @Override
    public View onCreateView(
            LayoutInflater inflater,
            ViewGroup container,
            Bundle savedInstanceState) {

        View view = inflater.inflate(
                R.layout.fragment_report, container, false);

        etName = view.findViewById(R.id.etName);
        spinnerAnimalType = view.findViewById(R.id.spinnerAnimalType);
        spinnerCondition = view.findViewById(R.id.spinnerCondition);
        etSituation = view.findViewById(R.id.etSituation);
        tvSelectedLocation = view.findViewById(R.id.tvSelectedLocation);
        imgAnimal = view.findViewById(R.id.imgAnimal);

        Button btnChooseLocation = view.findViewById(R.id.btnChooseLocation);
        Button btnUploadPhoto = view.findViewById(R.id.btnUploadPhoto);
        Button btnSubmitReport = view.findViewById(R.id.btnSubmitReport);

        // Dropdowns
        setUpSpinner(spinnerAnimalType,
                "Select Animal Type", "Cat", "Dog");
        setUpSpinner(spinnerCondition,
                "Select Category", "Needs Help",
                "Feeding Spot", "Up for Adoption");

        btnUploadPhoto.setOnClickListener(v ->
                imagePicker.launch("image/*"));

        btnChooseLocation.setOnClickListener(v ->
                locationPickerLauncher.launch(new Intent(
                        requireContext(), LocationPickerActivity.class)));

        btnSubmitReport.setOnClickListener(v -> submitReport());

        fillCurrentLocation();

        return view;
    }

    private void setUpSpinner(Spinner spinner, String... items) {
        ArrayAdapter<String> adapter = new ArrayAdapter<>(
                requireContext(),
                android.R.layout.simple_spinner_item,
                items);
        adapter.setDropDownViewResource(
                android.R.layout.simple_spinner_dropdown_item);
        spinner.setAdapter(adapter);
    }

    private void submitReport() {
        String username = etName.getText().toString().trim();
        String situation = etSituation.getText().toString().trim();

        if (username.isEmpty()) {
            etName.setError("Please enter your name.");
            return;
        }
        if (spinnerAnimalType.getSelectedItemPosition() == 0) {
            showMessage("Please select an animal type.");
            return;
        }
        if (spinnerCondition.getSelectedItemPosition() == 0) {
            showMessage("Please select a category.");
            return;
        }
        if (situation.isEmpty()) {
            etSituation.setError("Please describe the situation.");
            return;
        }
        if (selectedImageUri == null) {
            showMessage("Please upload an animal picture.");
            return;
        }
        if (!locationSelected) {
            showMessage("Please select an animal location.");
            return;
        }

        // Values to send to the server later
        String animalType = spinnerAnimalType.getSelectedItem().toString();
        String category = spinnerCondition.getSelectedItem().toString();
        String deviceInfo = Build.MANUFACTURER + " " + Build.MODEL
                + ", Android " + Build.VERSION.RELEASE;

        showMessage("Report form completed successfully!");
    }

    private void showMessage(String message) {
        Toast.makeText(requireContext(), message, Toast.LENGTH_SHORT).show();
    }

    private void setLocation(double latitude, double longitude) {
        selectedLatitude = latitude;
        selectedLongitude = longitude;
        locationSelected = true;
        tvSelectedLocation.setText(String.format(
                Locale.getDefault(), "%.6f, %.6f", latitude, longitude));
    }

    private void fillCurrentLocation() {
        if (ContextCompat.checkSelfPermission(requireContext(),
                Manifest.permission.ACCESS_FINE_LOCATION)
                != PackageManager.PERMISSION_GRANTED) {
            return;
        }

        LocationServices.getFusedLocationProviderClient(requireContext())
                .getCurrentLocation(Priority.PRIORITY_HIGH_ACCURACY, null)
                .addOnSuccessListener(location -> {
                    // skip if unavailable, page closed, or already chosen
                    if (location != null && isAdded() && !locationSelected) {
                        setLocation(location.getLatitude(),
                                location.getLongitude());
                    }
                });
    }
}