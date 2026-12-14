package com.example.pawstrail_application;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;

import androidx.fragment.app.FragmentActivity;

import com.google.android.gms.maps.GoogleMap;
import com.google.android.gms.maps.OnMapReadyCallback;
import com.google.android.gms.maps.SupportMapFragment;
import com.google.android.gms.maps.CameraUpdateFactory;
import com.google.android.gms.maps.model.LatLng;
import com.google.android.gms.maps.model.Marker;
import com.google.android.gms.maps.model.MarkerOptions;

public class LocationPickerActivity extends FragmentActivity
        implements OnMapReadyCallback {

    private GoogleMap mMap;
    private Marker selectedMarker;

    private TextView tvPickerCoordinates;
    private Button btnConfirmLocation;

    private double selectedLatitude;
    private double selectedLongitude;

    private boolean locationSelected = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        setContentView(R.layout.activity_location_picker);

        tvPickerCoordinates =
                findViewById(R.id.tvPickerCoordinates);

        btnConfirmLocation =
                findViewById(R.id.btnConfirmLocation);

        btnConfirmLocation.setEnabled(false);

        SupportMapFragment mapFragment =
                SupportMapFragment.newInstance();

        getSupportFragmentManager()
                .beginTransaction()
                .replace(R.id.picker_map_container, mapFragment)
                .commit();

        mapFragment.getMapAsync(this);

        btnConfirmLocation.setOnClickListener(v -> {

            if (!locationSelected) {
                return;
            }

            Intent result = new Intent();

            result.putExtra("latitude", selectedLatitude);
            result.putExtra("longitude", selectedLongitude);

            setResult(RESULT_OK, result);

            finish();
        });
    }

    @Override
    public void onMapReady(GoogleMap googleMap) {

        mMap = googleMap;

        // Default map position: Malaysia
        LatLng malaysia = new LatLng(4.2105, 101.9758);

        mMap.moveCamera(
                CameraUpdateFactory.newLatLngZoom(malaysia, 6)
        );

        // User selects a location by tapping the map
        mMap.setOnMapClickListener(latLng -> {

            selectedLatitude = latLng.latitude;
            selectedLongitude = latLng.longitude;

            locationSelected = true;

            if (selectedMarker != null) {
                selectedMarker.remove();
            }

            selectedMarker = mMap.addMarker(
                    new MarkerOptions()
                            .position(latLng)
                            .title("Selected Location")
            );

            tvPickerCoordinates.setText(
                    "Latitude: " + selectedLatitude +
                            "\nLongitude: " + selectedLongitude
            );

            btnConfirmLocation.setEnabled(true);
        });
    }
}
