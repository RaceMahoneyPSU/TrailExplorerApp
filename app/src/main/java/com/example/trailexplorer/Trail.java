package com.example.trailexplorer;

/**
 * A simple data model class that represents a single hiking trail.
 * It holds all the information related to a trail, such as its name, location, and coordinates.
 */
public class Trail {
    // --- Private fields to store trail properties ---

    // The name of the trail (e.g., "Eagle Peak Loop").
    private final String name;
    // The general location of the trail (e.g., "Mount Diablo State Park").
    private final String location;
    // The difficulty rating of the trail (e.g., "Easy", "Moderate", "Hard").
    private final String difficulty;
    // The geographic latitude of the trail's starting point.
    private final double lattitude;
    // The geographic longitude of the trail's starting point.
    private final double longitude;


    /**
     * Constructs a new Trail object with the specified details.
     * @param name The name of the trail.
     * @param location The location of the trail.
     * @param difficulty The difficulty rating.
     * @param lattitude The latitude coordinate.
     * @param longitude The longitude coordinate.
     */
    public Trail(String name, String location, String difficulty, double lattitude, double longitude) {
        this.name = name;
        this.location = location;
        this.difficulty = difficulty;
        this.lattitude = lattitude;
        this.longitude = longitude;
    }

    // --- Getter methods to access the private fields ---

    /**
     * @return The name of the trail.
     */
    public String getName() {
        return name;
    }

    /**
     * @return The general location of the trail.
     */
    public String getLocation() {
        return location;
    }

    /**
     * @return The difficulty rating of the trail.
     */
    public String getDifficulty() {
        return difficulty;
    }

    /**
     * @return The latitude coordinate of the trail.
     */
    public double getLatitude() {
        return lattitude;
    }

    /**
     * @return The longitude coordinate of the trail.
     */
    public double getLongitude() {
        return longitude;
    }
}
