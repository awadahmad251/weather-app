package com.weather.app;

import android.os.Bundle;
import android.view.KeyEvent;
import android.view.View;
import android.view.inputmethod.EditorInfo;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.android.volley.Request;
import com.android.volley.RequestQueue;
import com.android.volley.Response;
import com.android.volley.VolleyError;
import com.android.volley.toolbox.JsonObjectRequest;
import com.android.volley.toolbox.Volley;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

public class MainActivity extends AppCompatActivity {

    // UI Elements
    private EditText searchInput;
    private TextView locationText;
    private TextView temperatureText;
    private TextView descriptionText;
    private TextView feelsLikeText;
    private TextView humidityText;
    private TextView windSpeedText;
    private LinearLayout bottomContainer;

    // API Configuration
    private static final String API_KEY = "9bdd701fc9c97f288504adabeefb86fb";
    private static final String BASE_URL = "https://api.openweathermap.org/data/2.5/weather";

    // Volley Request Queue
    private RequestQueue requestQueue;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        // Initialize Volley Request Queue
        requestQueue = Volley.newRequestQueue(this);

        // Initialize UI elements
        initializeViews();

        // Set up search functionality
        setupSearchListener();

        // Initially hide the bottom container until data is loaded
        bottomContainer.setVisibility(View.INVISIBLE);
    }

    private void initializeViews() {
        searchInput = findViewById(R.id.searchInput);
        locationText = findViewById(R.id.locationText);
        temperatureText = findViewById(R.id.temperatureText);
        descriptionText = findViewById(R.id.descriptionText);
        feelsLikeText = findViewById(R.id.feelsLikeText);
        humidityText = findViewById(R.id.humidityText);
        windSpeedText = findViewById(R.id.windSpeedText);
        bottomContainer = findViewById(R.id.bottomContainer);
    }

    private void setupSearchListener() {
        // Listen for Enter key press (similar to onKeyPress in React)
        searchInput.setOnEditorActionListener(new TextView.OnEditorActionListener() {
            @Override
            public boolean onEditorAction(TextView v, int actionId, KeyEvent event) {
                if (actionId == EditorInfo.IME_ACTION_SEARCH ||
                    actionId == EditorInfo.IME_ACTION_DONE ||
                    (event != null && event.getKeyCode() == KeyEvent.KEYCODE_ENTER && 
                     event.getAction() == KeyEvent.ACTION_DOWN)) {
                    
                    String location = searchInput.getText().toString().trim();
                    if (!location.isEmpty()) {
                        searchLocation(location);
                        searchInput.setText(""); // Clear input after search
                    }
                    return true;
                }
                return false;
            }
        });
    }

    private void searchLocation(String location) {
        // Build the API URL (similar to axios.get in React)
        String url = BASE_URL + "?q=" + location + "&appid=" + API_KEY;

        JsonObjectRequest jsonObjectRequest = new JsonObjectRequest(
            Request.Method.GET,
            url,
            null,
            new Response.Listener<JSONObject>() {
                @Override
                public void onResponse(JSONObject response) {
                    // Parse and display weather data
                    parseWeatherData(response);
                }
            },
            new Response.ErrorListener() {
                @Override
                public void onErrorResponse(VolleyError error) {
                    Toast.makeText(MainActivity.this, 
                        "Location not found. Please try again.", 
                        Toast.LENGTH_SHORT).show();
                }
            }
        );

        // Add request to queue
        requestQueue.add(jsonObjectRequest);
    }

    private void parseWeatherData(JSONObject response) {
        try {
            // Get location name
            String name = response.getString("name");
            locationText.setText(name);

            // Get main weather data
            JSONObject main = response.getJSONObject("main");
            
            // Temperature (convert from Kelvin to Celsius)
            double tempKelvin = main.getDouble("temp");
            int tempCelsius = (int) Math.round(tempKelvin - 273.15);
            temperatureText.setText(tempCelsius + "°C");

            // Feels like temperature
            double feelsLikeKelvin = main.getDouble("feels_like");
            int feelsLikeCelsius = (int) Math.round(feelsLikeKelvin - 273.15);
            feelsLikeText.setText(feelsLikeCelsius + "°C");

            // Humidity
            int humidity = main.getInt("humidity");
            humidityText.setText(humidity + "%");

            // Weather description
            JSONArray weatherArray = response.getJSONArray("weather");
            if (weatherArray.length() > 0) {
                JSONObject weather = weatherArray.getJSONObject(0);
                String description = weather.getString("main");
                descriptionText.setText(description);
            }

            // Wind speed
            JSONObject wind = response.getJSONObject("wind");
            double windSpeed = wind.getDouble("speed");
            windSpeedText.setText((int) Math.round(windSpeed) + " MPH");

            // Show the bottom container with weather details
            bottomContainer.setVisibility(View.VISIBLE);

        } catch (JSONException e) {
            e.printStackTrace();
            Toast.makeText(this, "Error parsing weather data", Toast.LENGTH_SHORT).show();
        }
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        // Cancel all pending requests when activity is destroyed
        if (requestQueue != null) {
            requestQueue.cancelAll(this);
        }
    }
}
