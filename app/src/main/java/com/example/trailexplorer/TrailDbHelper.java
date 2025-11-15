package com.example.trailexplorer;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import java.util.ArrayList;
import java.util.List;

/**
 * A helper class to manage database creation and version management for the trails data.
 * It handles all SQLite operations like creating the table, inserting, and querying trails.
 */
public class TrailDbHelper extends SQLiteOpenHelper {

    // --- Database Constants ---
    private static final String DATABASE_NAME = "trails.db";
    private static final int DATABASE_VERSION = 7; // Increment this to trigger onUpgrade()

    // --- Table and Column Constants ---
    public static final String TABLE_TRAILS = "trails";
    public static final String COLUMN_ID = "_id";
    public static final String COLUMN_NAME = "name";
    public static final String COLUMN_LOCATION = "location";
    public static final String COLUMN_DIFFICULTY = "difficulty";
    public static final String COLUMN_LAT = "latitude";
    public static final String COLUMN_LNG = "longitude";

    /**
     * Constructor for the database helper.
     * @param context The application context.
     */
    public TrailDbHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    /**
     * Called the first time the database is created. This is where we define the
     * table schema and insert any initial data.
     */
    @Override
    public void onCreate(SQLiteDatabase db) {
        // SQL statement to create the 'trails' table.
        String createTableSql =
                "CREATE TABLE " + TABLE_TRAILS + " (" +
                        COLUMN_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                        COLUMN_NAME + " TEXT NOT NULL, " +
                        COLUMN_LOCATION + " TEXT, " +
                        COLUMN_DIFFICULTY + " TEXT, " +
                        COLUMN_LAT + " REAL, " + // REAL is used for floating-point numbers
                        COLUMN_LNG + " REAL" +
                        ");";
        db.execSQL(createTableSql);

        // Populate the database with some sample trails for the user to see on first launch.
        insertInitialTrails(db);
    }

    /**
     * Seeds the database with a predefined list of trails.
     * @param db The SQLiteDatabase instance to insert into.
     */
    private void insertInitialTrails(SQLiteDatabase db) {
        insertTrail(db, "Lake Loop", "Winter Park, FL", "Easy", 28.6000, -81.3500);
        insertTrail(db, "River Ridge", "Sanford, FL", "Moderate", 28.8000, -81.3000);
        insertTrail(db, "Pine Forest Trail", "Orlando, FL", "Hard", 28.5500, -81.4000);
        insertTrail(db, "Coastal Walk", "New Smyrna Beach, FL", "Easy", 29.0200, -80.9250);
        insertTrail(db, "Cypress Grove Trail", "Kissimmee, FL", "Moderate", 28.2900, -81.4100);
        insertTrail(db, "Rock Springs Run", "Apopka, FL", "Hard", 28.7450, -81.5100);
        insertTrail(db, "Shingle Creek Path", "Kissimmee, FL", "Easy", 28.3300, -81.4300);
        insertTrail(db, "Black Bear Wilderness Loop", "Sanford, FL", "Hard", 28.8295, -81.3450);
    }

    /**
     * A private helper method to insert a single trail into the database.
     * Used by the initial data seeder.
     */
    private void insertTrail(SQLiteDatabase db,
                             String name,
                             String location,
                             String difficulty,
                             double lat,
                             double lng) {
        ContentValues values = new ContentValues();
        values.put(COLUMN_NAME, name);
        values.put(COLUMN_LOCATION, location);
        values.put(COLUMN_DIFFICULTY, difficulty);
        values.put(COLUMN_LAT, lat);
        values.put(COLUMN_LNG, lng);
        db.insert(TABLE_TRAILS, null, values);
    }

    /**
     * Called when the database needs to be upgraded (e.g., schema changes).
     * For development, a simple strategy is to drop the old table and recreate it.
     */
    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_TRAILS); // Discard old data
        onCreate(db); // Create a fresh table
    }

    /**
     * Public API method to retrieve all trails from the database.
     * @return A List of Trail objects, sorted by name.
     */
    public List<Trail> getAllTrails() {
        List<Trail> trails = new ArrayList<>();
        SQLiteDatabase db = getReadableDatabase(); // Get a read-only database instance.

        // Query the database for all columns and all rows, sorted by name.
        Cursor cursor = db.query(
                TABLE_TRAILS, null, null, null, null, null, COLUMN_NAME + " ASC"
        );

        // Loop through the cursor to read each row and create a Trail object.
        if (cursor != null) {
            while (cursor.moveToNext()) {
                String name = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_NAME));
                String location = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_LOCATION));
                String difficulty = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_DIFFICULTY));
                double lat = cursor.getDouble(cursor.getColumnIndexOrThrow(COLUMN_LAT));
                double lng = cursor.getDouble(cursor.getColumnIndexOrThrow(COLUMN_LNG));
                trails.add(new Trail(name, location, difficulty, lat, lng));
            }
            cursor.close(); // Always close the cursor to release resources.
        }
        return trails;
    }

    /**
     * Public API method to insert a new trail into the database.
     * @param trail The Trail object containing the data to insert.
     * @return The row ID of the newly inserted row, or -1 if an error occurred.
     */
    public long insertTrail(Trail trail) {
        SQLiteDatabase db = getWritableDatabase(); // Get a writable database instance.
        ContentValues values = new ContentValues(); // Use ContentValues to prevent SQL injection.
        values.put(COLUMN_NAME, trail.getName());
        values.put(COLUMN_LOCATION, trail.getLocation());
        values.put(COLUMN_DIFFICULTY, trail.getDifficulty());
        values.put(COLUMN_LAT, trail.getLatitude());
        values.put(COLUMN_LNG, trail.getLongitude());
        return db.insert(TABLE_TRAILS, null, values);
    }

    /**
     * Public API method to search for a trail by its name or location.
     * Uses a case-insensitive 'LIKE' query to find partial matches.
     * @param query The search term entered by the user.
     * @return The first matching Trail object, or null if no match is found.
     */
    public Trail findTrailByNameOrLocation(String query) {
        SQLiteDatabase db = getReadableDatabase();
        // The '%' are wildcards, so this will match if the query appears anywhere in the name/location.
        String likeQuery = "%" + query + "%";

        // Query the database for a trail where the name OR location is like the search query.
        Cursor cursor = db.query(
                TABLE_TRAILS,
                null, // null for all columns
                COLUMN_NAME + " LIKE ? OR " + COLUMN_LOCATION + " LIKE ?",
                new String[]{ likeQuery, likeQuery }, // Arguments for the '?' placeholders
                null, null, null
        );

        Trail result = null;
        if (cursor != null) {
            // Check if the cursor contains at least one result and move to it.
            if (cursor.moveToFirst()) {
                // Extract the data from the cursor row.
                String name = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_NAME));
                String location = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_LOCATION));
                String difficulty = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_DIFFICULTY));
                double lat = cursor.getDouble(cursor.getColumnIndexOrThrow(COLUMN_LAT));
                double lng = cursor.getDouble(cursor.getColumnIndexOrThrow(COLUMN_LNG));
                // Create a new Trail object with the found data.
                result = new Trail(name, location, difficulty, lat, lng);
            }
            cursor.close(); // Always close the cursor.
        }

        return result; // Return the found trail or null.
    }
}
