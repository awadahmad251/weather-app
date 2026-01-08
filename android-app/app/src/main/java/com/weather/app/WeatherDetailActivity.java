package com.weather.app;

import android.content.Intent;
import android.os.Bundle;
import android.view.MenuItem;
import android.view.View;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;

import com.weather.app.model.WeatherData;
import com.weather.app.utils.ThemeManager;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

/**
 * WeatherDetailActivity - Detailed view of weather data
 * 
 * Section 6.4: Navigate between activities using Intents
 * Section 7: WebView Integration (link to weather map)
 */
public class WeatherDetailActivity extends AppCompatActivity {
    
    // UI Components
    private Toolbar toolbar;
    private ImageView weatherIcon;
    private TextView cityNameText;
    private TextView temperatureText;
    private TextView descriptionText;
    private TextView feelsLikeText;
    private TextView humidityText;
    private TextView windSpeedText;
    private TextView pressureText;
    private TextView visibilityText;
    private TextView sunriseText;
    private TextView sunsetText;
    private TextView lastUpdatedText;
    private Button viewMapButton;
    private Button viewForecastButton;
    
    private WeatherData weatherData;
    
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        // Apply theme
        ThemeManager.applyTheme(this);
        
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_weather_detail);
        
        // Get weather data from intent
        weatherData = (WeatherData) getIntent().getSerializableExtra("weather_data");
        
        if (weatherData == null) {
            finish();
            return;
        }
        
        // Initialize views
        initializeViews();
        
        // Setup toolbar
        setupToolbar();
        
        // Display weather data
        displayWeatherData();
        
        // Setup buttons
        setupButtons();
    }
    
    /**
     * Initialize UI components
     */
    private void initializeViews() {
        toolbar = findViewById(R.id.toolbar);
        weatherIcon = findViewById(R.id.weatherIcon);
        cityNameText = findViewById(R.id.cityNameText);
        temperatureText = findViewById(R.id.temperatureText);
        descriptionText = findViewById(R.id.descriptionText);
        feelsLikeText = findViewById(R.id.feelsLikeText);
        humidityText = findViewById(R.id.humidityText);
        windSpeedText = findViewById(R.id.windSpeedText);
        pressureText = findViewById(R.id.pressureText);
        visibilityText = findViewById(R.id.visibilityText);
        sunriseText = findViewById(R.id.sunriseText);
        sunsetText = findViewById(R.id.sunsetText);
        lastUpdatedText = findViewById(R.id.lastUpdatedText);
        viewMapButton = findViewById(R.id.viewMapButton);
        viewForecastButton = findViewById(R.id.viewForecastButton);
    }
    
    /**
     * Setup toolbar with back navigation
     */
    private void setupToolbar() {
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setTitle(weatherData.getCityName());
        }
    }
    
    /**
     * Display weather data in views
     */
    private void displayWeatherData() {
        cityNameText.setText(weatherData.getLocationString());
        temperatureText.setText(weatherData.getTemperatureString());
        descriptionText.setText(weatherData.getDetailedDescription());
        feelsLikeText.setText(weatherData.getFeelsLikeString());
        humidityText.setText(weatherData.getHumidityString());
        windSpeedText.setText(weatherData.getWindSpeedString());
        pressureText.setText(weatherData.getPressure() + " hPa");
        visibilityText.setText((weatherData.getVisibility() / 1000) + " km");
        
        // Format sunrise/sunset times
        SimpleDateFormat timeFormat = new SimpleDateFormat("HH:mm", Locale.getDefault());
        if (weatherData.getSunrise() > 0) {
            sunriseText.setText(timeFormat.format(new Date(weatherData.getSunrise())));
        }
        if (weatherData.getSunset() > 0) {
            sunsetText.setText(timeFormat.format(new Date(weatherData.getSunset())));
        }
        
        // Format last updated
        SimpleDateFormat dateFormat = new SimpleDateFormat("MMM dd, yyyy HH:mm", Locale.getDefault());
        lastUpdatedText.setText("Last updated: " + dateFormat.format(new Date(weatherData.getTimestamp())));
        
        // Set weather icon
        setWeatherIcon();
    }
    
    /**
     * Set weather icon based on condition
     */
    private void setWeatherIcon() {
        String description = weatherData.getDescription();
        if (description == null) return;
        
        int iconRes;
        switch (description.toLowerCase()) {
            case "clear":
                iconRes = R.drawable.ic_weather_sunny;
                break;
            case "clouds":
                iconRes = R.drawable.ic_weather_cloudy;
                break;
            case "rain":
            case "drizzle":
                iconRes = R.drawable.ic_weather_rainy;
                break;
            case "snow":
                iconRes = R.drawable.ic_weather_snowy;
                break;
            case "thunderstorm":
                iconRes = R.drawable.ic_weather_storm;
                break;
            default:
                iconRes = R.drawable.ic_weather_cloudy;
                break;
        }
        weatherIcon.setImageResource(iconRes);
    }
    
    /**
     * Setup button click listeners
     */
    private void setupButtons() {
        // Section 7: WebView Integration - View on Map
        viewMapButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(WeatherDetailActivity.this, WebViewActivity.class);
                intent.putExtra("url", "https://openweathermap.org/weathermap?basemap=map&cities=true&layer=temperature&lat=" +
                        weatherData.getLatitude() + "&lon=" + weatherData.getLongitude() + "&zoom=10");
                intent.putExtra("title", weatherData.getCityName() + " Map");
                startActivity(intent);
            }
        });
        
        // View forecast (also WebView)
        viewForecastButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(WeatherDetailActivity.this, WebViewActivity.class);
                intent.putExtra("url", "https://openweathermap.org/city/" + weatherData.getCityName());
                intent.putExtra("title", weatherData.getCityName() + " Forecast");
                startActivity(intent);
            }
        });
    }
    
    @Override
    public boolean onOptionsItemSelected(@NonNull MenuItem item) {
        if (item.getItemId() == android.R.id.home) {
            onBackPressed();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }
}
