package com.example.trailexplorer;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

/**
 * An adapter for the RecyclerView that displays a list of trails. This class
 * is the bridge between the trail data (a List) and the UI (the RecyclerView).
 */
public class TrailAdaptor extends RecyclerView.Adapter<TrailAdaptor.TrailViewHolder> {

    // The list of trails that this adapter will display.
    private final List<Trail> trails;

    /**
     * Constructor for the TrailAdaptor.
     * @param trails The initial list of trails to be displayed.
     */
    public TrailAdaptor(List<Trail> trails) {
        this.trails = trails;
    }

    /**
     * Updates the data set of the adapter and notifies the RecyclerView to refresh.
     * @param newTrails The new list of trails to display.
     */
    public void updateTrails(List<Trail> newTrails) {
        this.trails.clear(); // Remove all old trails.
        this.trails.addAll(newTrails); // Add all the new trails.
        notifyDataSetChanged(); // Tell the RecyclerView that the entire data set has changed and it needs to redraw.
    }

    /**
     * Called when the RecyclerView needs a new ViewHolder to represent an item.
     * This is where we inflate the layout for a single list item.
     */
    @NonNull
    @Override
    public TrailViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        // Inflate the custom layout (item_trail_card.xml) for a single list item.
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_trail_card, parent, false);
        // Create and return a new ViewHolder with the inflated view.
        return new TrailViewHolder(view);
    }

    /**
     * Called by RecyclerView to display the data at the specified position.
     * This method updates the contents of the ViewHolder's view.
     */
    @Override
    public void onBindViewHolder(@NonNull TrailViewHolder holder, int position) {
        // Get the Trail object at the current position in the list.
        Trail trail = trails.get(position);
        // Use the holder to set the text of the TextViews with the trail's data.
        holder.nameTextView.setText(trail.getName());
        holder.locationTextView.setText(trail.getLocation());
        holder.difficultyTextView.setText(trail.getDifficulty());
    }

    /**
     * Returns the total number of items in the data set held by the adapter.
     */
    @Override
    public int getItemCount() {
        return trails.size();
    }

    /**
     * A ViewHolder describes an item view and holds references to the UI elements
     * within that view (e.g., the TextViews). This is a performance optimization.
     */
    static class TrailViewHolder extends RecyclerView.ViewHolder {
        // UI components for a single trail card.
        TextView nameTextView;
        TextView locationTextView;
        TextView difficultyTextView;

        /**
         * Constructor for the ViewHolder.
         * @param itemView The root view for a single list item (the inflated card layout).
         */
        TrailViewHolder(@NonNull View itemView) {
            super(itemView);
            // Find and cache the TextViews from the item's layout.
            nameTextView = itemView.findViewById(R.id.text_trail_name);
            locationTextView = itemView.findViewById(R.id.text_trail_location);
            difficultyTextView = itemView.findViewById(R.id.text_trail_difficulty);
        }
    }
}
