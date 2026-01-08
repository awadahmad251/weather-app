package com.weather.app;

import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.weather.app.utils.PreferenceManager;
import com.weather.app.utils.ThemeManager;

/**
 * LoginActivity - Welcome/Login screen
 * 
 * Section 2: User State and Authentication Flag
 * - 2.1: Basic login/welcome screen
 * - 2.2: Store authentication flag in SharedPreferences
 * - 2.3: Check flag and redirect using Intent
 * - 2.4: Maintain state during configuration changes
 */
public class LoginActivity extends AppCompatActivity {
    
    // UI Elements
    private EditText usernameInput;
    private EditText passwordInput;
    private Button loginButton;
    private Button guestButton;
    private ProgressBar progressBar;
    private TextView errorText;
    
    // Preferences
    private PreferenceManager preferenceManager;
    
    // State keys for configuration change handling
    private static final String KEY_USERNAME = "saved_username";
    private static final String KEY_ERROR = "saved_error";
    
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        // Apply saved theme BEFORE setContentView
        ThemeManager.applyTheme(this);
        
        super.onCreate(savedInstanceState);
        
        // Initialize preference manager
        preferenceManager = new PreferenceManager(this);
        
        // Section 2.3: Check login flag and redirect if already logged in
        if (preferenceManager.isLoggedIn()) {
            navigateToMain();
            return;
        }
        
        setContentView(R.layout.activity_login);
        
        // Initialize views
        initializeViews();
        
        // Restore state after configuration change (rotation)
        if (savedInstanceState != null) {
            restoreState(savedInstanceState);
        }
        
        // Setup click listeners
        setupListeners();
    }
    
    /**
     * Initialize UI components
     */
    private void initializeViews() {
        usernameInput = findViewById(R.id.usernameInput);
        passwordInput = findViewById(R.id.passwordInput);
        loginButton = findViewById(R.id.loginButton);
        guestButton = findViewById(R.id.guestButton);
        progressBar = findViewById(R.id.progressBar);
        errorText = findViewById(R.id.errorText);
    }
    
    /**
     * Setup button click listeners
     */
    private void setupListeners() {
        // Login button click
        loginButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                attemptLogin();
            }
        });
        
        // Guest login button click
        guestButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                loginAsGuest();
            }
        });
    }
    
    /**
     * Attempt to login with credentials
     * Section 8.2: Validate user input before processing
     */
    private void attemptLogin() {
        // Reset errors
        errorText.setVisibility(View.GONE);
        usernameInput.setError(null);
        passwordInput.setError(null);
        
        // Get input values
        String username = usernameInput.getText().toString().trim();
        String password = passwordInput.getText().toString().trim();
        
        boolean hasError = false;
        
        // Validate username
        if (TextUtils.isEmpty(username)) {
            usernameInput.setError("Username is required");
            hasError = true;
        } else if (username.length() < 3) {
            usernameInput.setError("Username must be at least 3 characters");
            hasError = true;
        }
        
        // Validate password
        if (TextUtils.isEmpty(password)) {
            passwordInput.setError("Password is required");
            hasError = true;
        } else if (password.length() < 4) {
            passwordInput.setError("Password must be at least 4 characters");
            hasError = true;
        }
        
        if (hasError) {
            return;
        }
        
        // Show progress
        showProgress(true);
        
        // Simulate login verification (in real app, this would be an API call)
        // For demo: accept any valid input
        loginButton.postDelayed(new Runnable() {
            @Override
            public void run() {
                showProgress(false);
                
                // Demo validation: username = password for testing
                if (username.equals(password) || password.equals("1234")) {
                    // Success - save login state
                    performLogin(username);
                } else {
                    // Show error
                    errorText.setText("Invalid credentials. Try username=password or password=1234");
                    errorText.setVisibility(View.VISIBLE);
                }
            }
        }, 1500); // Simulate network delay
    }
    
    /**
     * Login as guest user
     */
    private void loginAsGuest() {
        performLogin("Guest");
    }
    
    /**
     * Perform successful login
     * Section 2.2: Store authentication flag
     */
    private void performLogin(String username) {
        // Save login state to SharedPreferences
        preferenceManager.setLoggedIn(true);
        preferenceManager.setUsername(username);
        
        Toast.makeText(this, "Welcome, " + username + "!", Toast.LENGTH_SHORT).show();
        
        // Navigate to main activity
        navigateToMain();
    }
    
    /**
     * Navigate to MainActivity using Intent
     * Section 2.3: Redirect using Intent navigation
     */
    private void navigateToMain() {
        Intent intent = new Intent(LoginActivity.this, MainActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        finish();
    }
    
    /**
     * Show/hide progress indicator
     */
    private void showProgress(boolean show) {
        progressBar.setVisibility(show ? View.VISIBLE : View.GONE);
        loginButton.setEnabled(!show);
        guestButton.setEnabled(!show);
        usernameInput.setEnabled(!show);
        passwordInput.setEnabled(!show);
    }
    
    /**
     * Section 2.4 & 9.2: Save state during configuration changes
     */
    @Override
    protected void onSaveInstanceState(Bundle outState) {
        super.onSaveInstanceState(outState);
        
        // Save current input
        outState.putString(KEY_USERNAME, usernameInput.getText().toString());
        
        // Save error message if visible
        if (errorText.getVisibility() == View.VISIBLE) {
            outState.putString(KEY_ERROR, errorText.getText().toString());
        }
    }
    
    /**
     * Restore state after configuration change
     */
    private void restoreState(Bundle savedInstanceState) {
        // Restore username
        String savedUsername = savedInstanceState.getString(KEY_USERNAME, "");
        if (!TextUtils.isEmpty(savedUsername)) {
            usernameInput.setText(savedUsername);
        }
        
        // Restore error message
        String savedError = savedInstanceState.getString(KEY_ERROR, "");
        if (!TextUtils.isEmpty(savedError)) {
            errorText.setText(savedError);
            errorText.setVisibility(View.VISIBLE);
        }
    }
}
