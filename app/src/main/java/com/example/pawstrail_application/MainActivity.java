package com.example.pawstrail_application;

import android.os.Bundle;
import android.view.ViewGroup;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.google.android.material.bottomnavigation.BottomNavigationView;

public class MainActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);

        ViewCompat.setOnApplyWindowInsetsListener(
                findViewById(R.id.main), (v, insets) -> {

                    Insets systemBars = insets.getInsets(
                            WindowInsetsCompat.Type.systemBars()
                    );

                    v.setPadding(
                            systemBars.left,
                            systemBars.top,
                            systemBars.right,
                            0);

                    return insets;
                }
        );

        // Bottom Navigation
        BottomNavigationView bottomNavigation =
                findViewById(R.id.bottomNavigation);
        ViewCompat.setOnApplyWindowInsetsListener(bottomNavigation, (v, insets) -> {
            int bottom = insets.getInsets(
                    WindowInsetsCompat.Type.systemBars()).bottom;
            float d = getResources().getDisplayMetrics().density;

            ViewGroup.MarginLayoutParams params =
                    (ViewGroup.MarginLayoutParams) v.getLayoutParams();
            params.bottomMargin = bottom + (int) (16 * d);
            v.setLayoutParams(params);

            return insets;
        });

        bottomNavigation.setOnItemSelectedListener(item -> {

            int itemId = item.getItemId();

            if (itemId == R.id.nav_map) {

                getSupportFragmentManager()
                        .beginTransaction()
                        .replace(R.id.fragment_container,
                                new MapFragment())
                        .commit();

                return true;
            } else if (itemId == R.id.nav_report) {

                getSupportFragmentManager()
                        .beginTransaction()
                        .replace(R.id.fragment_container,
                                new ReportFragment())
                        .commit();

                return true;

            } else if (itemId == R.id.nav_about) {

                getSupportFragmentManager()
                        .beginTransaction()
                        .replace(R.id.fragment_container,
                                new AboutFragment())
                        .commit();

                return true;
            }

            return false;
        });
        // Load Map page when application starts
        bottomNavigation.setSelectedItemId(R.id.nav_map);
    }
}