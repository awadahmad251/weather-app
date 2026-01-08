package com.weather.app.network;

import android.content.Context;
import android.net.ConnectivityManager;
import android.net.NetworkInfo;

import com.android.volley.Request;
import com.android.volley.RequestQueue;
import com.android.volley.Response;
import com.android.volley.VolleyError;
import com.android.volley.toolbox.JsonObjectRequest;
import com.android.volley.toolbox.Volley;
import com.weather.app.model.WeatherData;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

/**
 * WeatherApiService - Handles API calls to OpenWeatherMap
 * 
 * Section 3: Web Services / API Integration
 * - 3.1: Fetch data from public REST API
 * - 3.2: Use HTTP client (Volley)
 * - 3.3: Parse JSON response into model classes
 * - 3.4: Handle network failure and empty responses
 */
public class WeatherApiService {
    
    // API Configuration
    private static final String API_KEY = "9bdd701fc9c97f288504adabeefb86fb";
    private static final String BASE_URL = "https://api.openweathermap.org/data/2.5/weather";
    
    // Singleton instance
    private static WeatherApiService instance;
    
    // Volley Request Queue
    private RequestQueue requestQueue;
    private Context context;
    
    /**
     * Callback interface for API responses
     */
    public interface WeatherCallback {
        void onSuccess(WeatherData weatherData);
        void onError(String errorMessage);
    }
    
    /**
     * Get singleton instance
     */
    public static synchronized WeatherApiService getInstance(Context context) {
        if (instance == null) {
            instance = new WeatherApiService(context);
        }
        return instance;
    }
    
    /**
     * Private constructor
     */
    private WeatherApiService(Context context) {
        this.context = context.getApplicationContext();
        this.requestQueue = Volley.newRequestQueue(this.context);
    }
    
    /**
     * Section 3.1 & 3.2: Fetch weather data from OpenWeatherMap API
     * Uses Volley HTTP client for network requests
     */
    public void fetchWeatherByCity(String cityName, final WeatherCallback callback) {
        // Section 3.4: Check network availability
        if (!isNetworkAvailable()) {
            callback.onError("No internet connection. Showing offline data.");
            return;
        }
        
        // Build API URL
        String url = BASE_URL + "?q=" + cityName + "&appid=" + API_KEY;
        
        JsonObjectRequest request = new JsonObjectRequest(
            Request.Method.GET,
            url,
            null,
            new Response.Listener<JSONObject>() {
                @Override
                public void onResponse(JSONObject response) {
                    try {
                        // Section 3.3: Parse JSON response into model class
                        WeatherData weatherData = parseWeatherResponse(response);
                        callback.onSuccess(weatherData);
                    } catch (JSONException e) {
                        // Section 3.4: Handle parsing errors
                        callback.onError("Error parsing weather data: " + e.getMessage());
                    }
                }
            },
            new Response.ErrorListener() {
                @Override
                public void onErrorResponse(VolleyError error) {
                    // Section 3.4: Handle network failure
                    String errorMessage = handleVolleyError(error);
                    callback.onError(errorMessage);
                }
            }
        );
        
        // Add request to queue
        requestQueue.add(request);
    }
    
    /**
     * Fetch weather by coordinates
     */
    public void fetchWeatherByCoordinates(double lat, double lon, final WeatherCallback callback) {
        if (!isNetworkAvailable()) {
            callback.onError("No internet connection");
            return;
        }
        
        String url = BASE_URL + "?lat=" + lat + "&lon=" + lon + "&appid=" + API_KEY;
        
        JsonObjectRequest request = new JsonObjectRequest(
            Request.Method.GET,
            url,
            null,
            new Response.Listener<JSONObject>() {
                @Override
                public void onResponse(JSONObject response) {
                    try {
                        WeatherData weatherData = parseWeatherResponse(response);
                        callback.onSuccess(weatherData);
                    } catch (JSONException e) {
                        callback.onError("Error parsing weather data");
                    }
                }
            },
            new Response.ErrorListener() {
                @Override
                public void onErrorResponse(VolleyError error) {
                    callback.onError(handleVolleyError(error));
                }
            }
        );
        
        requestQueue.add(request);
    }
    
    /**
     * Section 3.3: Parse JSON response into WeatherData model
     */
    private WeatherData parseWeatherResponse(JSONObject response) throws JSONException {
        WeatherData weather = new WeatherData();
        
        // Parse location name
        weather.setCityName(response.getString("name"));
        
        // Parse sys object for country and sun times
        if (response.has("sys")) {
            JSONObject sys = response.getJSONObject("sys");
            weather.setCountry(sys.optString("country", ""));
            weather.setSunrise(sys.optLong("sunrise", 0) * 1000); // Convert to milliseconds
            weather.setSunset(sys.optLong("sunset", 0) * 1000);
        }
        
        // Parse coordinates
        if (response.has("coord")) {
            JSONObject coord = response.getJSONObject("coord");
            weather.setLatitude(coord.optDouble("lat", 0));
            weather.setLongitude(coord.optDouble("lon", 0));
        }
        
        // Parse main weather data
        if (response.has("main")) {
            JSONObject main = response.getJSONObject("main");
            
            // Convert from Kelvin to Celsius
            double tempKelvin = main.getDouble("temp");
            weather.setTemperature(tempKelvin - 273.15);
            
            double feelsLikeKelvin = main.getDouble("feels_like");
            weather.setFeelsLike(feelsLikeKelvin - 273.15);
            
            weather.setHumidity(main.getInt("humidity"));
            weather.setPressure(main.optInt("pressure", 0));
        }
        
        // Parse weather array for description
        if (response.has("weather")) {
            JSONArray weatherArray = response.getJSONArray("weather");
            if (weatherArray.length() > 0) {
                JSONObject weatherObj = weatherArray.getJSONObject(0);
                weather.setDescription(weatherObj.getString("main"));
                weather.setDetailedDescription(weatherObj.optString("description", ""));
                weather.setIconCode(weatherObj.optString("icon", ""));
            }
        }
        
        // Parse wind data
        if (response.has("wind")) {
            JSONObject wind = response.getJSONObject("wind");
            weather.setWindSpeed(wind.getDouble("speed"));
        }
        
        // Parse visibility
        weather.setVisibility(response.optInt("visibility", 0));
        
        // Set timestamp
        weather.setTimestamp(System.currentTimeMillis());
        
        return weather;
    }
    
    /**
     * Section 3.4: Handle Volley errors
     */
    private String handleVolleyError(VolleyError error) {
        if (error.networkResponse != null) {
            int statusCode = error.networkResponse.statusCode;
            switch (statusCode) {
                case 404:
                    return "City not found. Please check the spelling.";
                case 401:
                    return "API authentication failed.";
                case 429:
                    return "Too many requests. Please try again later.";
                case 500:
                case 502:
                case 503:
                    return "Server error. Please try again later.";
                default:
                    return "Network error (Code: " + statusCode + ")";
            }
        }
        
        if (error.getMessage() != null) {
            if (error.getMessage().contains("timeout")) {
                return "Request timed out. Please try again.";
            }
        }
        
        return "Network error. Please check your connection.";
    }
    
    /**
     * Check if network is available
     */
    public boolean isNetworkAvailable() {
        ConnectivityManager connectivityManager = 
            (ConnectivityManager) context.getSystemService(Context.CONNECTIVITY_SERVICE);
        
        if (connectivityManager != null) {
            NetworkInfo activeNetwork = connectivityManager.getActiveNetworkInfo();
            return activeNetwork != null && activeNetwork.isConnected();
        }
        return false;
    }
    
    /**
     * Cancel all pending requests
     */
    public void cancelAllRequests() {
        if (requestQueue != null) {
            requestQueue.cancelAll(new RequestQueue.RequestFilter() {
                @Override
                public boolean apply(Request<?> request) {
                    return true;
                }
            });
        }
    }
}
