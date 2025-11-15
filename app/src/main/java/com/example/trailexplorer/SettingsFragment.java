package com.example.trailexplorer;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.CheckBox;
import android.widget.Toast;

import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

/**
 * A fragment that displays application settings to the user.
 * It currently includes options for filtering trails and managing notifications.
 */
public class SettingsFragment extends Fragment {

    /**
     * Default constructor. Required for instantiating the fragment.
     */
    public SettingsFragment() {}

    /**
     * Called to have the fragment instantiate its user interface view.
     * This is where the layout is inflated and UI components are configured.
     * @param inflater The LayoutInflater object used to inflate the layout.
     * @param container The parent view that the fragment's UI should be attached to.
     * @param savedInstanceState If non-null, this fragment is being re-constructed from a previous saved state.
     * @return The View for the fragment's UI.
     */
    @Nullable
    @Override
    public View onCreateView(LayoutInflater inflater,
                             ViewGroup container,
                             Bundle savedInstanceState) {

        // Inflate the layout for this fragment from fragment_settings.xml.
        View view = inflater.inflate(R.layout.fragment_settings, container, false);

        // --- Initialize UI Components ---
        // Find the checkbox for filtering difficult trails.
        CheckBox difficultTrails = view.findViewById(R.id.checkbox_show_difficult_trails);
        // Find the checkbox for enabling notifications.
        CheckBox notifications = view.findViewById(R.id.checkbox_enable_notifications);

        // --- Set Listeners for Checkbox Changes ---
        // Add a listener to the 'difficult trails' checkbox.
        difficultTrails.setOnCheckedChangeListener((buttonView, isChecked) -> {
            // Determine the message based on whether the box is checked.
            String msg = isChecked ? "Showing only difficult trails (not implemented)" : "Showing all trails";
            // Show a temporary message (Toast) to the user.
            Toast.makeText(getContext(), msg, Toast.LENGTH_SHORT).show();
        });

        // Add a listener to the 'notifications' checkbox.
        notifications.setOnCheckedChangeListener((buttonView, isChecked) -> {
            // Determine the message based on the checkbox state.
            String msg = isChecked ? "Notifications enabled (not implemented)" : "Notifications disabled";
            // Show a Toast message to confirm the action.
            Toast.makeText(getContext(), msg, Toast.LENGTH_SHORT).show();
        });

        // Return the configured view for the fragment.
        return view;
    }
}
