package com.example.trailexplorer;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.fragment.app.Fragment;

import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.google.android.material.snackbar.Snackbar;

/**
 * The main and only activity of the application. It hosts the UI container,
 * manages fragment transactions, and handles the main user interactions like
 * bottom navigation and the Floating Action Button.
 */
public class MainActivity extends AppCompatActivity {

    // The Floating Action Button for adding new trails.
    private FloatingActionButton fab;

    // --- Fragment Instances ---
    // We create single instances of fragments to reuse them, which is efficient.
    private final TrailsFragment trailsFragment = new TrailsFragment();
    private final MapFragment mapFragment = new MapFragment();
    private final SettingsFragment settingsFragment = new SettingsFragment();

    /**
     * This method is called when the activity is first created.
     * It's where we set up the layout, listeners, and initial state.
     */
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        // Sets the layout for this activity from activity_main.xml.
        setContentView(R.layout.activity_main);

        // --- Window Insets for Edge-to-Edge Display ---
        // This makes sure the app content doesn't get hidden behind system bars (like status and navigation bars).
        View root = findViewById(R.id.root_layout);
        ViewCompat.setOnApplyWindowInsetsListener(root, (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        // --- Toolbar Setup ---
        MaterialToolbar toolBar = findViewById(R.id.topAppBar);
        setSupportActionBar(toolBar); // Sets our custom toolbar as the app's action bar.

        // --- Bottom Navigation Setup ---
        BottomNavigationView bottomNav = findViewById(R.id.bottom_nav);
        bottomNav.setOnItemSelectedListener(item -> {
            int id = item.getItemId(); // Get the ID of the clicked item.
            // Use if-else to determine which fragment to show based on the selection.
            if (id == R.id.nav_trails) {
                showFragment(trailsFragment);
                if (fab != null) fab.show(); // Show the FAB on the Trails screen.
                return true; // Return true to indicate the event was handled.
            } else if (id == R.id.nav_map) {
                showFragment(mapFragment);
                if (fab != null) fab.hide(); // Hide the FAB on other screens.
                return true;
            } else if (id == R.id.nav_settings) {
                showFragment(settingsFragment);
                if (fab != null) fab.hide(); // Hide the FAB on other screens.
                return true;
            }
            return false; // Return false if the item is not recognized.
        });

        // --- Set Default Tab on App Start ---
        // Show the TrailsFragment and highlight its icon in the nav bar by default.
        showFragment(trailsFragment);
        bottomNav.setSelectedItemId(R.id.nav_trails);

        // --- Floating Action Button (FAB) Setup ---
        fab = findViewById(R.id.fab_add_trail);
        // Set a listener to open the "Add Trail" dialog when the FAB is clicked.
        fab.setOnClickListener(v -> showAddTrailDialog());
    }

    /**
     * Helper method to replace the current fragment in the 'content_container' view.
     * @param fragment The fragment instance to display.
     */
    private void showFragment(Fragment fragment) {
        getSupportFragmentManager()
                .beginTransaction()
                .replace(R.id.content_container, fragment) // Replaces the content of the container.
                .commit(); // Applies the change.
    }

    /**
     * Creates and displays an AlertDialog for adding a new trail.
     * Handles user input, validation, and database insertion.
     */
    private void showAddTrailDialog() {
        // Use an inflater to create the dialog's custom layout from XML.
        LayoutInflater inflater = LayoutInflater.from(this);
        View dialogView = inflater.inflate(R.layout.dialog_add_trail, null);

        // Find all the input fields within the dialog's custom layout.
        final EditText nameInput = dialogView.findViewById(R.id.edit_trail_name);
        final EditText locationInput = dialogView.findViewById(R.id.edit_trail_location);
        final EditText difficultyInput = dialogView.findViewById(R.id.edit_trail_difficulty);
        final EditText latitudeInput = dialogView.findViewById(R.id.edit_trail_latitude);
        final EditText longitudeInput = dialogView.findViewById(R.id.edit_trail_longitude);

        // Create the AlertDialog using a builder for easy configuration.
        new AlertDialog.Builder(this)
                .setTitle("Add New Trail")
                .setView(dialogView) // Set the custom inflated view.
                .setPositiveButton("Add", (dialog, which) -> {
                    // This code runs when the "Add" button is clicked.
                    String name = nameInput.getText().toString().trim();
                    String location = locationInput.getText().toString().trim();
                    String difficulty = difficultyInput.getText().toString().trim();
                    String latStr = latitudeInput.getText().toString().trim();
                    String lngStr = longitudeInput.getText().toString().trim();

                    // --- Input Validation ---
                    if (name.isEmpty() || location.isEmpty() || difficulty.isEmpty() || latStr.isEmpty() || lngStr.isEmpty()) {
                        Toast.makeText(this, "Please fill in all fields", Toast.LENGTH_SHORT).show();
                        return; // Stop processing if any field is empty.
                    }

                    // --- Database Insertion ---
                    try {
                        // Convert coordinate strings to numbers and create the Trail object.
                        double lat = Double.parseDouble(latStr);
                        double lng = Double.parseDouble(lngStr);
                        Trail newTrail = new Trail(name, location, difficulty, lat, lng);

                        // Get a helper instance and insert the new trail into the database.
                        TrailDbHelper dbHelper = new TrailDbHelper(this);
                        dbHelper.insertTrail(newTrail);

                        // --- UI Feedback ---
                        // Manually tell the TrailsFragment to refresh its list from the database.
                        trailsFragment.refreshTrails();

                        // Show a confirmation message at the bottom of the screen.
                        Snackbar.make(findViewById(R.id.root_layout), "Trail added successfully!", Snackbar.LENGTH_SHORT)
                                .setAnchorView(R.id.bottom_nav) // Anchor it above the bottom nav bar.
                                .show();

                    } catch (NumberFormatException e) {
                        Toast.makeText(this, "Latitude and Longitude must be valid numbers.", Toast.LENGTH_SHORT).show();
                    }
                })
                .setNegativeButton("Cancel", (dialog, which) -> {
                    // Just dismiss the dialog if "Cancel" is clicked.
                    dialog.dismiss();
                })
                .show(); // Finally, display the configured dialog.
    }
}
