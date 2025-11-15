package com.example.trailexplorer;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

/**
 * A fragment that displays the list of trails from the SQLite database
 * using a RecyclerView.
 */
public class TrailsFragment extends Fragment {

    // Helper for interacting with the SQLite database.
    private TrailDbHelper dbHelper;
    // The UI component for displaying a scrollable list.
    private RecyclerView recyclerView;

    /**
     * Required empty public constructor for fragment instantiation.
     */
    public TrailsFragment() {
    }

    /**
     * Called to have the fragment instantiate its user interface view.
     * This is where we set up the layout and initialize UI components.
     */
    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        // Inflate the XML layout for this fragment.
        View view = inflater.inflate(R.layout.fragment_trails, container, false);

        // Initialize the database helper.
        dbHelper = new TrailDbHelper(requireContext());

        // --- RecyclerView Setup ---
        recyclerView = view.findViewById(R.id.recycler_trails);
        // A LinearLayoutManager arranges items in a single vertical column.
        recyclerView.setLayoutManager(new LinearLayoutManager(getContext()));

        // Perform the initial load of data from the database when the view is first created.
        loadTrailsFromDb();

        return view;
    }

    /**
     * Called when the fragment becomes visible and active to the user.
     * This is the ideal lifecycle method to refresh data to ensure the list is always up-to-date.
     */
    @Override
    public void onResume() {
        super.onResume();
        // Refresh the list every time the fragment is shown (e.g., after adding a new trail).
        loadTrailsFromDb();
    }

    /**
     * Queries the database for all trails and binds a fresh adapter to the RecyclerView.
     */
    private void loadTrailsFromDb() {
        // Safety check to ensure UI components are ready.
        if (dbHelper == null || recyclerView == null) return;

        // Fetch the latest list of trails from the database.
        List<Trail> trails = dbHelper.getAllTrails();
        // Create a new adapter with the fresh data.
        TrailAdaptor adaptor = new TrailAdaptor(trails);
        // Set the adapter on the RecyclerView to display the data.
        recyclerView.setAdapter(adaptor);
    }

    /**
     * A public method that can be called from MainActivity to force a refresh
     * of the trail list after a new trail has been added.
     */
    public void refreshTrails() {
        loadTrailsFromDb();
    }
}
