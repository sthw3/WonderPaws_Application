package com.example.pawstrail_application;

import android.Manifest;
import android.content.pm.PackageManager;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.drawable.Drawable;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;
import androidx.core.content.res.ResourcesCompat;
import androidx.fragment.app.Fragment;

import com.google.android.gms.maps.CameraUpdateFactory;
import com.google.android.gms.maps.GoogleMap;
import com.google.android.gms.maps.OnMapReadyCallback;
import com.google.android.gms.maps.SupportMapFragment;
import com.google.android.gms.maps.model.BitmapDescriptor;
import com.google.android.gms.maps.model.BitmapDescriptorFactory;
import com.google.android.gms.maps.model.LatLng;
import com.google.android.gms.maps.model.Marker;
import com.google.android.gms.maps.model.MarkerOptions;

public class MapFragment extends Fragment implements OnMapReadyCallback {

    private GoogleMap googleMap;

    private final ActivityResultLauncher<String[]> permissionRequest =
            registerForActivityResult(
                    new ActivityResultContracts.RequestMultiplePermissions(),
                    result -> enableMyLocation());

    public MapFragment() {
        // Required empty public constructor
    }

    @Nullable
    @Override
    public View onCreateView(
            @NonNull LayoutInflater inflater,
            @Nullable ViewGroup container,
            @Nullable Bundle savedInstanceState) {

        return inflater.inflate(R.layout.fragment_map, container, false);
    }

    @Override
    public void onViewCreated(
            @NonNull View view,
            @Nullable Bundle savedInstanceState) {

        super.onViewCreated(view, savedInstanceState);

        SupportMapFragment mapFragment =
                (SupportMapFragment) getChildFragmentManager()
                        .findFragmentById(R.id.map_container);

        if (mapFragment == null) {
            mapFragment = SupportMapFragment.newInstance();

            getChildFragmentManager()
                    .beginTransaction()
                    .replace(R.id.map_container, mapFragment)
                    .commitNow();
        }

        view.findViewById(R.id.btnRefresh).setOnClickListener(v -> {
            if (googleMap != null) {
                loadReports();
                android.widget.Toast.makeText(requireContext(),
                        "Map refreshed", android.widget.Toast.LENGTH_SHORT).show();
            }
        });

        mapFragment.getMapAsync(this);
    }

    @Override
    public void onMapReady(@NonNull GoogleMap map) {

        googleMap = map;

        // Map settings
        googleMap.setMapType(GoogleMap.MAP_TYPE_NORMAL);
        googleMap.getUiSettings().setZoomControlsEnabled(true);
        googleMap.getUiSettings().setCompassEnabled(true);

        // Keep map controls above the bottom nav
        View nav = requireActivity().findViewById(R.id.bottomNavigation);
        nav.post(() -> map.setPadding(0, 0, 0,
                ((View) nav.getParent()).getHeight() - nav.getTop()));

        loadReports();

        // Centre the map around the sample reports
        googleMap.moveCamera(CameraUpdateFactory.newLatLngZoom(
                new LatLng(6.19, 100.39), 10f));

        googleMap.setOnMarkerClickListener(marker -> {
            int icon = R.drawable.adoption;
            if ("Needs Help".equals(marker.getTitle())) {
                icon = R.drawable.help;
            } else if ("Feeding Spot".equals(marker.getTitle())) {
                icon = R.drawable.feed;
            }

            new com.google.android.material.dialog.MaterialAlertDialogBuilder(
                    requireContext(), R.style.PawDialog)
                    .setIcon(icon)
                    .setTitle(marker.getTitle())
                    .setMessage((String) marker.getTag())
                    .setPositiveButton("Close", null)
                    .show();
            return true;
        });

        // Show the user's current location
        if (!enableMyLocation()) {
            permissionRequest.launch(new String[]{
                    Manifest.permission.ACCESS_FINE_LOCATION,
                    Manifest.permission.ACCESS_COARSE_LOCATION});
        }
    }

    private void addReport(double lat, double lng, String category,
                           String description, String reporter, String date) {
        int icon;
        if (category.equals("Needs Help")) {
            icon = R.drawable.help;
        } else if (category.equals("Feeding Spot")) {
            icon = R.drawable.feed;
        } else {
            icon = R.drawable.adoption;
        }

        Marker marker = googleMap.addMarker(new MarkerOptions()
                .position(new LatLng(lat, lng))
                .title(category)
                .icon(vectorToBitmap(icon)));

        if (marker != null) {
            marker.setTag("Description: " + description
                    + "\nReported by: " + reporter
                    + "\nDate: " + date);
        }
    }

    private boolean enableMyLocation() {
        boolean granted = ContextCompat.checkSelfPermission(requireContext(),
                Manifest.permission.ACCESS_FINE_LOCATION)
                == PackageManager.PERMISSION_GRANTED
                || ContextCompat.checkSelfPermission(requireContext(),
                Manifest.permission.ACCESS_COARSE_LOCATION)
                == PackageManager.PERMISSION_GRANTED;

        if (granted && googleMap != null) {
            googleMap.setMyLocationEnabled(true);
        }
        return granted;
    }

    private BitmapDescriptor vectorToBitmap(int drawableId) {

        Drawable drawable = ResourcesCompat.getDrawable(
                getResources(), drawableId, null);

        if (drawable == null) {
            return BitmapDescriptorFactory.defaultMarker();
        }

        float density = getResources().getDisplayMetrics().density;
        int size = (int) (48 * density);

        Bitmap bitmap = Bitmap.createBitmap(
                size, size, Bitmap.Config.ARGB_8888);
        Canvas canvas = new Canvas(bitmap);

        float scale = Math.min(
                (float) size / drawable.getIntrinsicWidth(),
                (float) size / drawable.getIntrinsicHeight());
        int width = (int) (drawable.getIntrinsicWidth() * scale);
        int height = (int) (drawable.getIntrinsicHeight() * scale);
        int left = (size - width) / 2;
        int top = (size - height) / 2;

        drawable.setBounds(left, top, left + width, top + height);
        drawable.draw(canvas);

        return BitmapDescriptorFactory.fromBitmap(bitmap);
    }

    private void loadReports() {
        googleMap.clear(); // buang marker lama supaya tak bertindih

        addReport(6.2667, 100.4200, "Up for Adoption",
                "Friendly grey cat", "Ali", "5 December 2026");
        addReport(6.1210, 100.3600, "Needs Help",
                "Injured brown dog", "Siti", "2 December 2026");
        addReport(6.1900, 100.3900, "Feeding Spot",
                "Colony of 5 cats", "Aina", "6 December 2026");
    }
}