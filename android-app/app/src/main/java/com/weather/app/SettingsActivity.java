package com.weather.app;

import android.os.Bundle;
import android.view.MenuItem;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.Spinner;
import android.widget.Switch;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;

import com.weather.app.database.DatabaseHelper;
import com.weather.app.utils.PreferenceManager;
import com.weather.app.utils.ThemeManager;

/**
 * SettingsActivity - App settings and preferences
 * 
 * Section 8: Input Controls and UI Interaction
 * - 8.1: Standard input controls (Spinner, Switch, Button)
 * - 8.3: Reflect user interactions in stored data
 */
public class SettingsActivity extends AppCompatActivity {
    
    // UI Components
    private Toolbar toolbar;
    private Spinner themeSpinner;
    private Switch notificationSwitch;
    private TextView savedCitiesCount;
    private Button clearDataButton;
    private TextView usernameText;
    private TextView appVersionText;
    
    // Services
    private PreferenceManager preferenceManager;
    private DatabaseHelper databaseHelper;
    
    // Theme options
    private String[] themeOptions = {"Light", "Dark", "Ocean Blue"};
    
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        // Apply theme
        ThemeManager.applyTheme(this);
        
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_settings);
        
        // Initialize services
        preferenceManager = new PreferenceManager(this);
        databaseHelper = DatabaseHelper.getInstance(this);
        
        // Initialize views
        initializeViews();
        
        // Setup toolbar
        setupToolbar();
        
        // Setup controls
        setupThemeSpinner();
        setupNotificationSwitch();
        setupClearDataButton();
        
        // Display info
        displayUserInfo();
    }
    
    /**
     * Initialize UI components
     */
    private void initializeViews() {
        toolbar = findViewById(R.id.toolbar);
        themeSpinner = findViewById(R.id.themeSpinner);
        notificationSwitch = findViewById(R.id.notificationSwitch);
        savedCitiesCount = findViewById(R.id.savedCitiesCount);
        clearDataButton = findViewById(R.id.clearDataButton);
        usernameText = findViewById(R.id.usernameText);
        appVersionText = findViewById(R.id.appVersionText);
    }
    
    /**
     * Setup toolbar
     */
    private void setupToolbar() {
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setTitle("Settings");
        }
    }
    
    /**
     * Section 8.1: Setup Spinner for theme selection
     */
    private void setupThemeSpinner() {
        // Create ArrayAdapter for Spinner
        ArrayAdapter<String> adapter = new ArrayAdapter<>(
                this,
                android.R.layout.simple_spinner_item,
                themeOptions
        );
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        themeSpinner.setAdapter(adapter);
        
        // Set current theme selection
        int currentTheme = preferenceManager.getTheme();
        themeSpinner.setSelection(currentTheme);
        
        // Handle theme selection
        themeSpinner.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                int currentTheme = preferenceManager.getTheme();
                if (position != currentTheme) {
                    // Section 8.3: Save user preference
                    preferenceManager.setTheme(position);
                    Toast.makeText(SettingsActivity.this, 
                            "Theme changed to " + themeOptions[position], 
                            Toast.LENGTH_SHORT).show();
                    // Recreate activity to apply theme
                    recreate();
                }
            }
            
            @Override
            public void onNothingSelected(AdapterView<?> parent) {
                // Do nothing
            }
        });
    }
    
    /**
     * Section 8.1: Setup Switch for notifications
     */
    private void setupNotificationSwitch() {
        // This is a demo switch - notifications not fully implemented
        notificationSwitch.setOnCheckedChangeListener((buttonView, isChecked) -> {
            if (isChecked) {
                Toast.makeText(this, "Notifications enabled", Toast.LENGTH_SHORT).show();
            } else {
                Toast.makeText(this, "Notifications disabled", Toast.LENGTH_SHORT).show();
            }
        });
    }
    
    /**
     * Section 8.1: Setup Button for clearing data
     */
    private void setupClearDataButton() {
        // Update saved cities count
        updateSavedCitiesCount();
        
        clearDataButton.setOnClickListener(v -> {
            new AlertDialog.Builder(this)
                    .setTitle("Clear All Data")
                    .setMessage("This will delete all saved weather data. Are you sure?")
                    .setPositiveButton("Clear", (dialog, which) -> {
                        databaseHelper.clearAllData();
                        updateSavedCitiesCount();
                        Toast.makeText(this, "All data cleared", Toast.LENGTH_SHORT).show();
                    })
                    .setNegativeButton("Cancel", null)
                    .show();
        });
    }
    
    /**
     * Update saved cities count display
     */
    private void updateSavedCitiesCount() {
        int count = databaseHelper.getCount();
        savedCitiesCount.setText("Saved cities: " + count);
    }
    
    /**
     * Display user information
     */
    private void displayUserInfo() {
        String username = preferenceManager.getUsername();
        if (username != null && !username.isEmpty()) {
            usernameText.setText("Logged in as: " + username);
        } else {
            usernameText.setText("Logged in as: Guest");
        }
        
        // App version
        try {
            String version = getPackageManager().getPackageInfo(getPackageName(), 0).versionName;
            appVersionText.setText("App Version: " + version);
        } catch (Exception e) {
            appVersionText.setText("App Version: 1.0");
        }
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
