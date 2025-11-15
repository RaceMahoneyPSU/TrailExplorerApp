package com.example.trailexplorer;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.inputmethod.EditorInfo;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.google.android.gms.maps.CameraUpdateFactory;
import com.google.android.gms.maps.GoogleMap;
import com.google.android.gms.maps.OnMapReadyCallback;
import com.google.android.gms.maps.SupportMapFragment;
import com.google.android.gms.maps.model.LatLng;
import com.google.android.gms.maps.model.MarkerOptions;

import java.util.List;

/**
 * A fragment that displays a map with trail locations.
 * It allows users to search for trails and view their details on the map.
 */
public class MapFragment extends Fragment implements OnMapReadyCallback {

    // The Google Map object that we will interact with.
    private GoogleMap googleMap;
    // The input field for searching trails.
    private EditText searchEditText;

    // --- UI elements for the trail information card ---
    private View trailInfoCard; // The card view itself.
    private TextView trailNameText; // Displays the trail's name.
    private TextView trailLocationText; // Displays the trail's location.
    private TextView trailDifficultyText; // Displays the trail's difficulty.

    private TrailDbHelper dbHelper;
    private Trail currentTrail;


    /**
     * Default constructor. Required for fragments.
     */
    public MapFragment() {
    }

    /**
     * Called to have the fragment instantiate its user interface view.
     * This is where we inflate the layout and set up UI components.
     */
    @NonNull
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        // Inflate the layout for this fragment from fragment_map.xml.
        View view = inflater.inflate(R.layout.fragment_map, container, false);

        dbHelper = new TrailDbHelper(requireContext());

        // Find the map fragment within this fragment's layout.
        SupportMapFragment mapFragment = (SupportMapFragment)
                getChildFragmentManager().findFragmentById(R.id.map_fragment);

        // If the map fragment is found, start loading the map asynchronously.
        if (mapFragment != null) {
            mapFragment.getMapAsync(this);
        }

        // --- Search Bar UI Setup ---
        // Initialize the search EditText and Button from the layout.
        searchEditText = view.findViewById(R.id.edit_search);
        ImageButton searchButton = view.findViewById(R.id.button_search);

        // Set a click listener on the search button to trigger the search.
        searchButton.setOnClickListener(v -> performSearch());

        // Also, allow searching by pressing the 'search' action on the keyboard.
        searchEditText.setOnEditorActionListener((textView, actionId, event) -> {
            if (actionId == EditorInfo.IME_ACTION_SEARCH) {
                performSearch();
                return true; // Indicate that the event was handled.
            }
            return false;
        });

        // --- Trail Info Card UI Setup ---
        // Initialize the views for the info card.
        trailInfoCard = view.findViewById(R.id.trail_info_card);
        trailNameText = view.findViewById(R.id.text_trail_name_map);
        trailLocationText = view.findViewById(R.id.text_trail_location_map);
        trailDifficultyText = view.findViewById(R.id.text_trail_difficulty_map);

        // Return the configured view for the fragment.
        return view;
    }

    /**
     * This callback is triggered when the map is ready to be used.
     * @param map The GoogleMap object.
     */
    @Override
    public void onMapReady(@NonNull GoogleMap map) {
        googleMap = map;

        // Default: first trail in DB
        List<Trail> trails = dbHelper.getAllTrails();
        if (trails.isEmpty()) {
            return;
        }

        if (currentTrail == null) {
            currentTrail = trails.get(0);
        }

        LatLng location = new LatLng(currentTrail.getLatitude(), currentTrail.getLongitude());

        googleMap.clear();
        googleMap.addMarker(new MarkerOptions()
                .position(location)
                .title(currentTrail.getName()));

        googleMap.moveCamera(CameraUpdateFactory.newLatLngZoom(location, 13f));

        updateTrailInfoCard(currentTrail);
    }

    /**
     * Performs a search for a trail based on the text entered in the search bar.
     */
    private void performSearch() {
        if (googleMap == null) {
            Toast.makeText(requireContext(),
                    "Map is still loading, please try again.",
                    Toast.LENGTH_SHORT).show();
            return;
        }

        String query = searchEditText.getText().toString().trim();
        if (query.isEmpty()) {
            Toast.makeText(requireContext(),
                    "Enter a trail name to search.",
                    Toast.LENGTH_SHORT).show();
            return;
        }

        Trail result = dbHelper.findTrailByNameOrLocation(query);
        if (result == null) {
            Toast.makeText(requireContext(),
                    "Trail not found. Try existing names.",
                    Toast.LENGTH_SHORT).show();
            return;
        }

        currentTrail = result;

        LatLng target = new LatLng(result.getLatitude(), result.getLongitude());

        googleMap.clear();
        googleMap.addMarker(new MarkerOptions()
                .position(target)
                .title(result.getName()));

        googleMap.animateCamera(CameraUpdateFactory.newLatLngZoom(target, 13f));

        updateTrailInfoCard(result);
    }


    /**
     * Updates the information displayed in the trail info card.
     * @param trail The trail object to display. If null, the card is hidden.
     */
    private void updateTrailInfoCard(@Nullable Trail trail) {
        // Safety check if the card view hasn't been initialized.
        if (trailInfoCard == null) return;

        // If the trail is null, hide the card.
        if (trail == null) {
            trailInfoCard.setVisibility(View.GONE);
            return;
        }

        // Set the text for the name, location, and difficulty.
        trailNameText.setText(trail.getName());
        trailLocationText.setText(trail.getLocation());
        trailDifficultyText.setText("Difficulty: " + trail.getDifficulty());

        // Make the card visible.
        trailInfoCard.setVisibility(View.VISIBLE);
    }
}
