package com.weather.app.database;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import com.weather.app.model.WeatherData;

import java.util.ArrayList;
import java.util.List;

/**
 * DatabaseHelper - SQLite database implementation
 * 
 * Section 4: Local Data Persistence (SQLite)
 * - 4.1: Design SQLite database schema
 * - 4.2: Store API response data
 * - 4.3: Retrieve data when offline
 * - 4.4: Implement CRUD operations
 */
public class DatabaseHelper extends SQLiteOpenHelper {
    
    // Database Info
    private static final String DATABASE_NAME = "WeatherAppDB";
    private static final int DATABASE_VERSION = 1;
    
    // Table Name
    private static final String TABLE_WEATHER = "weather_data";
    
    // Column Names - Section 4.1: Database Schema
    private static final String COL_ID = "id";
    private static final String COL_CITY_NAME = "city_name";
    private static final String COL_COUNTRY = "country";
    private static final String COL_LATITUDE = "latitude";
    private static final String COL_LONGITUDE = "longitude";
    private static final String COL_TEMPERATURE = "temperature";
    private static final String COL_FEELS_LIKE = "feels_like";
    private static final String COL_HUMIDITY = "humidity";
    private static final String COL_WIND_SPEED = "wind_speed";
    private static final String COL_DESCRIPTION = "description";
    private static final String COL_DETAILED_DESC = "detailed_description";
    private static final String COL_ICON_CODE = "icon_code";
    private static final String COL_PRESSURE = "pressure";
    private static final String COL_VISIBILITY = "visibility";
    private static final String COL_TIMESTAMP = "timestamp";
    private static final String COL_SUNRISE = "sunrise";
    private static final String COL_SUNSET = "sunset";
    
    // Singleton instance
    private static DatabaseHelper instance;
    
    /**
     * Get singleton instance
     */
    public static synchronized DatabaseHelper getInstance(Context context) {
        if (instance == null) {
            instance = new DatabaseHelper(context.getApplicationContext());
        }
        return instance;
    }
    
    /**
     * Private constructor for singleton
     */
    private DatabaseHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }
    
    /**
     * Create database table
     * Section 4.1: Design SQLite database schema
     */
    @Override
    public void onCreate(SQLiteDatabase db) {
        String CREATE_WEATHER_TABLE = "CREATE TABLE " + TABLE_WEATHER + " (" +
                COL_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                COL_CITY_NAME + " TEXT NOT NULL, " +
                COL_COUNTRY + " TEXT, " +
                COL_LATITUDE + " REAL, " +
                COL_LONGITUDE + " REAL, " +
                COL_TEMPERATURE + " REAL, " +
                COL_FEELS_LIKE + " REAL, " +
                COL_HUMIDITY + " INTEGER, " +
                COL_WIND_SPEED + " REAL, " +
                COL_DESCRIPTION + " TEXT, " +
                COL_DETAILED_DESC + " TEXT, " +
                COL_ICON_CODE + " TEXT, " +
                COL_PRESSURE + " INTEGER, " +
                COL_VISIBILITY + " INTEGER, " +
                COL_TIMESTAMP + " INTEGER, " +
                COL_SUNRISE + " INTEGER, " +
                COL_SUNSET + " INTEGER, " +
                "UNIQUE(" + COL_CITY_NAME + ") ON CONFLICT REPLACE" +
                ")";
        
        db.execSQL(CREATE_WEATHER_TABLE);
    }
    
    /**
     * Upgrade database
     */
    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_WEATHER);
        onCreate(db);
    }
    
    // ==================== CRUD OPERATIONS (Section 4.4) ====================
    
    /**
     * CREATE - Insert or update weather data
     * Section 4.2: Store API response data into SQLite
     */
    public long insertWeatherData(WeatherData weather) {
        SQLiteDatabase db = this.getWritableDatabase();
        
        ContentValues values = new ContentValues();
        values.put(COL_CITY_NAME, weather.getCityName());
        values.put(COL_COUNTRY, weather.getCountry());
        values.put(COL_LATITUDE, weather.getLatitude());
        values.put(COL_LONGITUDE, weather.getLongitude());
        values.put(COL_TEMPERATURE, weather.getTemperature());
        values.put(COL_FEELS_LIKE, weather.getFeelsLike());
        values.put(COL_HUMIDITY, weather.getHumidity());
        values.put(COL_WIND_SPEED, weather.getWindSpeed());
        values.put(COL_DESCRIPTION, weather.getDescription());
        values.put(COL_DETAILED_DESC, weather.getDetailedDescription());
        values.put(COL_ICON_CODE, weather.getIconCode());
        values.put(COL_PRESSURE, weather.getPressure());
        values.put(COL_VISIBILITY, weather.getVisibility());
        values.put(COL_TIMESTAMP, weather.getTimestamp());
        values.put(COL_SUNRISE, weather.getSunrise());
        values.put(COL_SUNSET, weather.getSunset());
        
        // Insert with replace on conflict (UPSERT)
        long id = db.insertWithOnConflict(TABLE_WEATHER, null, values, 
                SQLiteDatabase.CONFLICT_REPLACE);
        
        return id;
    }
    
    /**
     * READ - Get weather data by city name
     * Section 4.3: Retrieve data from SQLite when offline
     */
    public WeatherData getWeatherByCity(String cityName) {
        SQLiteDatabase db = this.getReadableDatabase();
        
        Cursor cursor = db.query(TABLE_WEATHER,
                null,
                COL_CITY_NAME + " = ?",
                new String[]{cityName},
                null, null, null);
        
        WeatherData weather = null;
        if (cursor.moveToFirst()) {
            weather = cursorToWeatherData(cursor);
        }
        cursor.close();
        
        return weather;
    }
    
    /**
     * READ - Get all saved weather data
     * Section 4.3: Retrieve data from SQLite when offline
     */
    public List<WeatherData> getAllWeatherData() {
        List<WeatherData> weatherList = new ArrayList<>();
        
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.query(TABLE_WEATHER,
                null, null, null, null, null,
                COL_TIMESTAMP + " DESC"); // Order by most recent
        
        if (cursor.moveToFirst()) {
            do {
                WeatherData weather = cursorToWeatherData(cursor);
                weatherList.add(weather);
            } while (cursor.moveToNext());
        }
        cursor.close();
        
        return weatherList;
    }
    
    /**
     * READ - Get weather data by ID
     */
    public WeatherData getWeatherById(long id) {
        SQLiteDatabase db = this.getReadableDatabase();
        
        Cursor cursor = db.query(TABLE_WEATHER,
                null,
                COL_ID + " = ?",
                new String[]{String.valueOf(id)},
                null, null, null);
        
        WeatherData weather = null;
        if (cursor.moveToFirst()) {
            weather = cursorToWeatherData(cursor);
        }
        cursor.close();
        
        return weather;
    }
    
    /**
     * UPDATE - Update existing weather data
     */
    public int updateWeatherData(WeatherData weather) {
        SQLiteDatabase db = this.getWritableDatabase();
        
        ContentValues values = new ContentValues();
        values.put(COL_TEMPERATURE, weather.getTemperature());
        values.put(COL_FEELS_LIKE, weather.getFeelsLike());
        values.put(COL_HUMIDITY, weather.getHumidity());
        values.put(COL_WIND_SPEED, weather.getWindSpeed());
        values.put(COL_DESCRIPTION, weather.getDescription());
        values.put(COL_DETAILED_DESC, weather.getDetailedDescription());
        values.put(COL_TIMESTAMP, weather.getTimestamp());
        
        return db.update(TABLE_WEATHER, values,
                COL_ID + " = ?",
                new String[]{String.valueOf(weather.getId())});
    }
    
    /**
     * DELETE - Delete weather data by ID
     */
    public int deleteWeatherData(long id) {
        SQLiteDatabase db = this.getWritableDatabase();
        return db.delete(TABLE_WEATHER,
                COL_ID + " = ?",
                new String[]{String.valueOf(id)});
    }
    
    /**
     * DELETE - Delete weather data by city name
     */
    public int deleteWeatherByCity(String cityName) {
        SQLiteDatabase db = this.getWritableDatabase();
        return db.delete(TABLE_WEATHER,
                COL_CITY_NAME + " = ?",
                new String[]{cityName});
    }
    
    /**
     * DELETE - Clear all weather data
     */
    public void clearAllData() {
        SQLiteDatabase db = this.getWritableDatabase();
        db.delete(TABLE_WEATHER, null, null);
    }
    
    /**
     * Get count of saved locations
     */
    public int getCount() {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT COUNT(*) FROM " + TABLE_WEATHER, null);
        int count = 0;
        if (cursor.moveToFirst()) {
            count = cursor.getInt(0);
        }
        cursor.close();
        return count;
    }
    
    /**
     * Check if city exists in database
     */
    public boolean cityExists(String cityName) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.query(TABLE_WEATHER,
                new String[]{COL_ID},
                COL_CITY_NAME + " = ?",
                new String[]{cityName},
                null, null, null);
        boolean exists = cursor.getCount() > 0;
        cursor.close();
        return exists;
    }
    
    /**
     * Get cursor for SimpleCursorAdapter
     * Section 5.1: For default adapter implementation
     */
    public Cursor getAllWeatherCursor() {
        SQLiteDatabase db = this.getReadableDatabase();
        return db.query(TABLE_WEATHER,
                null, null, null, null, null,
                COL_TIMESTAMP + " DESC");
    }
    
    // ==================== HELPER METHODS ====================
    
    /**
     * Convert cursor row to WeatherData object
     */
    private WeatherData cursorToWeatherData(Cursor cursor) {
        WeatherData weather = new WeatherData();
        
        weather.setId(cursor.getLong(cursor.getColumnIndexOrThrow(COL_ID)));
        weather.setCityName(cursor.getString(cursor.getColumnIndexOrThrow(COL_CITY_NAME)));
        weather.setCountry(cursor.getString(cursor.getColumnIndexOrThrow(COL_COUNTRY)));
        weather.setLatitude(cursor.getDouble(cursor.getColumnIndexOrThrow(COL_LATITUDE)));
        weather.setLongitude(cursor.getDouble(cursor.getColumnIndexOrThrow(COL_LONGITUDE)));
        weather.setTemperature(cursor.getDouble(cursor.getColumnIndexOrThrow(COL_TEMPERATURE)));
        weather.setFeelsLike(cursor.getDouble(cursor.getColumnIndexOrThrow(COL_FEELS_LIKE)));
        weather.setHumidity(cursor.getInt(cursor.getColumnIndexOrThrow(COL_HUMIDITY)));
        weather.setWindSpeed(cursor.getDouble(cursor.getColumnIndexOrThrow(COL_WIND_SPEED)));
        weather.setDescription(cursor.getString(cursor.getColumnIndexOrThrow(COL_DESCRIPTION)));
        weather.setDetailedDescription(cursor.getString(cursor.getColumnIndexOrThrow(COL_DETAILED_DESC)));
        weather.setIconCode(cursor.getString(cursor.getColumnIndexOrThrow(COL_ICON_CODE)));
        weather.setPressure(cursor.getInt(cursor.getColumnIndexOrThrow(COL_PRESSURE)));
        weather.setVisibility(cursor.getInt(cursor.getColumnIndexOrThrow(COL_VISIBILITY)));
        weather.setTimestamp(cursor.getLong(cursor.getColumnIndexOrThrow(COL_TIMESTAMP)));
        weather.setSunrise(cursor.getLong(cursor.getColumnIndexOrThrow(COL_SUNRISE)));
        weather.setSunset(cursor.getLong(cursor.getColumnIndexOrThrow(COL_SUNSET)));
        
        return weather;
    }
}
