package com.weather.app.model;

import java.io.Serializable;

/**
 * WeatherData - Model class for weather information
 * 
 * Section 3.3: Parse JSON response into model classes
 * Section 4: Used for SQLite storage
 */
public class WeatherData implements Serializable {
    
    // Primary key for SQLite
    private long id;
    
    // Location info
    private String cityName;
    private String country;
    private double latitude;
    private double longitude;
    
    // Weather data
    private double temperature;      // in Celsius
    private double feelsLike;        // in Celsius
    private int humidity;            // percentage
    private double windSpeed;        // in m/s
    private String description;      // e.g., "Clear", "Clouds"
    private String detailedDescription; // e.g., "clear sky"
    private String iconCode;         // Weather icon code
    private int pressure;            // hPa
    private int visibility;          // meters
    
    // Timestamps
    private long timestamp;          // When data was fetched
    private long sunrise;            // Sunrise time
    private long sunset;             // Sunset time
    
    // Default constructor for SQLite
    public WeatherData() {}
    
    // Constructor with essential fields
    public WeatherData(String cityName, double temperature, String description) {
        this.cityName = cityName;
        this.temperature = temperature;
        this.description = description;
        this.timestamp = System.currentTimeMillis();
    }
    
    // ==================== GETTERS ====================
    
    public long getId() { return id; }
    public String getCityName() { return cityName; }
    public String getCountry() { return country; }
    public double getLatitude() { return latitude; }
    public double getLongitude() { return longitude; }
    public double getTemperature() { return temperature; }
    public double getFeelsLike() { return feelsLike; }
    public int getHumidity() { return humidity; }
    public double getWindSpeed() { return windSpeed; }
    public String getDescription() { return description; }
    public String getDetailedDescription() { return detailedDescription; }
    public String getIconCode() { return iconCode; }
    public int getPressure() { return pressure; }
    public int getVisibility() { return visibility; }
    public long getTimestamp() { return timestamp; }
    public long getSunrise() { return sunrise; }
    public long getSunset() { return sunset; }
    
    // ==================== SETTERS ====================
    
    public void setId(long id) { this.id = id; }
    public void setCityName(String cityName) { this.cityName = cityName; }
    public void setCountry(String country) { this.country = country; }
    public void setLatitude(double latitude) { this.latitude = latitude; }
    public void setLongitude(double longitude) { this.longitude = longitude; }
    public void setTemperature(double temperature) { this.temperature = temperature; }
    public void setFeelsLike(double feelsLike) { this.feelsLike = feelsLike; }
    public void setHumidity(int humidity) { this.humidity = humidity; }
    public void setWindSpeed(double windSpeed) { this.windSpeed = windSpeed; }
    public void setDescription(String description) { this.description = description; }
    public void setDetailedDescription(String detailedDescription) { this.detailedDescription = detailedDescription; }
    public void setIconCode(String iconCode) { this.iconCode = iconCode; }
    public void setPressure(int pressure) { this.pressure = pressure; }
    public void setVisibility(int visibility) { this.visibility = visibility; }
    public void setTimestamp(long timestamp) { this.timestamp = timestamp; }
    public void setSunrise(long sunrise) { this.sunrise = sunrise; }
    public void setSunset(long sunset) { this.sunset = sunset; }
    
    // ==================== HELPER METHODS ====================
    
    /**
     * Get formatted temperature string
     */
    public String getTemperatureString() {
        return Math.round(temperature) + "°C";
    }
    
    /**
     * Get formatted feels like string
     */
    public String getFeelsLikeString() {
        return Math.round(feelsLike) + "°C";
    }
    
    /**
     * Get formatted humidity string
     */
    public String getHumidityString() {
        return humidity + "%";
    }
    
    /**
     * Get formatted wind speed string
     */
    public String getWindSpeedString() {
        return Math.round(windSpeed) + " m/s";
    }
    
    /**
     * Get location display string
     */
    public String getLocationString() {
        if (country != null && !country.isEmpty()) {
            return cityName + ", " + country;
        }
        return cityName;
    }
    
    /**
     * Check if data is stale (older than 30 minutes)
     */
    public boolean isStale() {
        long thirtyMinutes = 30 * 60 * 1000;
        return (System.currentTimeMillis() - timestamp) > thirtyMinutes;
    }
    
    @Override
    public String toString() {
        return "WeatherData{" +
                "cityName='" + cityName + '\'' +
                ", temperature=" + temperature +
                ", description='" + description + '\'' +
                '}';
    }
}
