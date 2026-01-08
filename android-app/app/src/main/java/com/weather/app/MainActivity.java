package com.weather.app;

import android.content.DialogInterface;
import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.ContextMenu;
import android.view.Menu;
import android.view.MenuInflater;
import android.view.MenuItem;
import android.view.View;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout;

import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.weather.app.adapter.WeatherAdapter;
import com.weather.app.database.DatabaseHelper;
import com.weather.app.model.WeatherData;
import com.weather.app.network.WeatherApiService;
import com.weather.app.utils.PreferenceManager;
import com.weather.app.utils.ThemeManager;

import java.util.ArrayList;
import java.util.List;

/**
 * MainActivity - Main weather list screen
 * 
 * Implements:
 * - Section 1: Theme Management (runtime switching)
 * - Section 3: API Integration
 * - Section 4: SQLite data persistence (offline mode)
 * - Section 5: RecyclerView with custom adapter
 * - Section 6: All menu types (Options, Context, Popup)
 * - Section 9: Activity lifecycle and state management
 */
public class MainActivity extends AppCompatActivity implements
        WeatherAdapter.OnItemClickListener,
        WeatherAdapter.OnItemLongClickListener,
        WeatherAdapter.OnPopupMenuClickListener {

    // UI Components
    private Toolbar toolbar;
    private RecyclerView recyclerView;
    private SwipeRefreshLayout swipeRefreshLayout;
    private FloatingActionButton fabAdd;
    private TextView emptyStateText;
    private LinearLayout emptyStateLayout;

    // Adapter and Data
    private WeatherAdapter weatherAdapter;
    private List<WeatherData> weatherList;

    // Services
    private DatabaseHelper databaseHelper;
    private WeatherApiService apiService;
    private PreferenceManager preferenceManager;

    // State management
    private static final String KEY_SELECTED_POSITION = "selected_position";
    private int selectedPosition = -1;
    private WeatherData contextMenuWeather;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        // Section 1.4: Apply saved theme BEFORE setContentView
        ThemeManager.applyTheme(this);

        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        // Initialize services
        initializeServices();

        // Initialize UI
        initializeViews();

        // Setup toolbar
        setupToolbar();

        // Setup RecyclerView
        setupRecyclerView();

        // Setup SwipeRefresh
        setupSwipeRefresh();

        // Setup FAB
        setupFab();

        // Section 9.2: Restore state after configuration change
        if (savedInstanceState != null) {
            selectedPosition = savedInstanceState.getInt(KEY_SELECTED_POSITION, -1);
        }

        // Load data - Section 4.3: Retrieve from SQLite when offline
        loadWeatherData();
    }

    /**
     * Initialize services and helpers
     */
    private void initializeServices() {
        databaseHelper = DatabaseHelper.getInstance(this);
        apiService = WeatherApiService.getInstance(this);
        preferenceManager = new PreferenceManager(this);
    }

    /**
     * Initialize UI components
     */
    private void initializeViews() {
        toolbar = findViewById(R.id.toolbar);
        recyclerView = findViewById(R.id.recyclerView);
        swipeRefreshLayout = findViewById(R.id.swipeRefreshLayout);
        fabAdd = findViewById(R.id.fabAdd);
        emptyStateLayout = findViewById(R.id.emptyStateLayout);
        emptyStateText = findViewById(R.id.emptyStateText);
    }

    /**
     * Setup toolbar with title
     */
    private void setupToolbar() {
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            String username = preferenceManager.getUsername();
            if (!TextUtils.isEmpty(username)) {
                getSupportActionBar().setTitle("Weather - " + username);
            } else {
                getSupportActionBar().setTitle("Weather App");
            }
        }
    }

    /**
     * Section 5: Setup RecyclerView with custom adapter
     */
    private void setupRecyclerView() {
        weatherList = new ArrayList<>();
        weatherAdapter = new WeatherAdapter(this, weatherList);

        // Section 5.4: Set click listeners
        weatherAdapter.setOnItemClickListener(this);
        weatherAdapter.setOnItemLongClickListener(this);
        weatherAdapter.setOnPopupMenuClickListener(this);

        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        recyclerView.setAdapter(weatherAdapter);

        // Section 6.2: Register for context menu
        registerForContextMenu(recyclerView);
    }

    /**
     * Setup SwipeRefreshLayout
     */
    private void setupSwipeRefresh() {
        swipeRefreshLayout.setColorSchemeResources(
                R.color.primary_light,
                R.color.secondary_light
        );

        swipeRefreshLayout.setOnRefreshListener(new SwipeRefreshLayout.OnRefreshListener() {
            @Override
            public void onRefresh() {
                refreshAllWeatherData();
            }
        });
    }

    /**
     * Setup FAB for adding new city
     */
    private void setupFab() {
        fabAdd.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                showAddCityDialog();
            }
        });
    }

    /**
     * Section 4.3: Load weather data from SQLite
     */
    private void loadWeatherData() {
        weatherList.clear();
        weatherList.addAll(databaseHelper.getAllWeatherData());
        weatherAdapter.notifyDataSetChanged();
        updateEmptyState();

        // If no data and online, add default cities
        if (weatherList.isEmpty() && apiService.isNetworkAvailable()) {
            addDefaultCities();
        }
    }

    /**
     * Add some default cities on first launch
     */
    private void addDefaultCities() {
        String[] defaultCities = {"London", "Tokyo", "New York"};
        for (String city : defaultCities) {
            fetchAndSaveWeather(city);
        }
    }

    /**
     * Section 3: Fetch weather from API and save to SQLite
     */
    private void fetchAndSaveWeather(String cityName) {
        apiService.fetchWeatherByCity(cityName, new WeatherApiService.WeatherCallback() {
            @Override
            public void onSuccess(WeatherData weatherData) {
                // Section 4.2: Store API response in SQLite
                databaseHelper.insertWeatherData(weatherData);
                loadWeatherData();
                swipeRefreshLayout.setRefreshing(false);
            }

            @Override
            public void onError(String errorMessage) {
                Toast.makeText(MainActivity.this, errorMessage, Toast.LENGTH_SHORT).show();
                swipeRefreshLayout.setRefreshing(false);
            }
        });
    }

    /**
     * Refresh all weather data
     */
    private void refreshAllWeatherData() {
        if (!apiService.isNetworkAvailable()) {
            Toast.makeText(this, "No internet connection. Showing offline data.", Toast.LENGTH_SHORT).show();
            swipeRefreshLayout.setRefreshing(false);
            return;
        }

        for (WeatherData weather : weatherList) {
            fetchAndSaveWeather(weather.getCityName());
        }
    }

    /**
     * Show dialog to add new city
     * Section 8: Input Controls and UI Interaction
     */
    private void showAddCityDialog() {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("Add City");

        // Create EditText for input
        final EditText input = new EditText(this);
        input.setHint("Enter city name");
        input.setPadding(50, 30, 50, 30);
        builder.setView(input);

        builder.setPositiveButton("Add", new DialogInterface.OnClickListener() {
            @Override
            public void onClick(DialogInterface dialog, int which) {
                String cityName = input.getText().toString().trim();
                
                // Section 8.2: Validate user input
                if (TextUtils.isEmpty(cityName)) {
                    Toast.makeText(MainActivity.this, "Please enter a city name", Toast.LENGTH_SHORT).show();
                    return;
                }

                // Check if city already exists
                if (databaseHelper.cityExists(cityName)) {
                    Toast.makeText(MainActivity.this, "City already added", Toast.LENGTH_SHORT).show();
                    return;
                }

                fetchAndSaveWeather(cityName);
            }
        });

        builder.setNegativeButton("Cancel", null);
        builder.show();
    }

    /**
     * Update empty state visibility
     */
    private void updateEmptyState() {
        if (weatherList.isEmpty()) {
            emptyStateLayout.setVisibility(View.VISIBLE);
            recyclerView.setVisibility(View.GONE);
        } else {
            emptyStateLayout.setVisibility(View.GONE);
            recyclerView.setVisibility(View.VISIBLE);
        }
    }

    // ==================== SECTION 6.1: OPTIONS MENU ====================

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        MenuInflater inflater = getMenuInflater();
        inflater.inflate(R.menu.menu_main, menu);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(@NonNull MenuItem item) {
        int itemId = item.getItemId();

        if (itemId == R.id.menu_search) {
            showAddCityDialog();
            return true;
        } else if (itemId == R.id.menu_refresh) {
            swipeRefreshLayout.setRefreshing(true);
            refreshAllWeatherData();
            return true;
        } else if (itemId == R.id.theme_light) {
            changeTheme(PreferenceManager.THEME_LIGHT);
            return true;
        } else if (itemId == R.id.theme_dark) {
            changeTheme(PreferenceManager.THEME_DARK);
            return true;
        } else if (itemId == R.id.theme_ocean) {
            changeTheme(PreferenceManager.THEME_OCEAN);
            return true;
        } else if (itemId == R.id.menu_settings) {
            startActivity(new Intent(this, SettingsActivity.class));
            return true;
        } else if (itemId == R.id.menu_about) {
            showAboutDialog();
            return true;
        } else if (itemId == R.id.menu_logout) {
            logout();
            return true;
        }

        return super.onOptionsItemSelected(item);
    }

    /**
     * Section 1.2: Change theme at runtime
     */
    private void changeTheme(int themeId) {
        preferenceManager.setTheme(themeId);
        recreate(); // Restart activity to apply theme
    }

    /**
     * Show about dialog
     */
    private void showAboutDialog() {
        new AlertDialog.Builder(this)
                .setTitle("About Weather App")
                .setMessage("Weather App v1.0\n\n" +
                        "A comprehensive weather application demonstrating:\n" +
                        "• Theme Management\n" +
                        "• SQLite Database\n" +
                        "• REST API Integration\n" +
                        "• RecyclerView Adapters\n" +
                        "• Menu Implementations\n" +
                        "• WebView Integration\n\n" +
                        "Built for Android Development Course")
                .setPositiveButton("OK", null)
                .show();
    }

    /**
     * Logout user
     */
    private void logout() {
        new AlertDialog.Builder(this)
                .setTitle("Logout")
                .setMessage("Are you sure you want to logout?")
                .setPositiveButton("Logout", new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int which) {
                        preferenceManager.logout();
                        Intent intent = new Intent(MainActivity.this, LoginActivity.class);
                        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                        startActivity(intent);
                        finish();
                    }
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    // ==================== SECTION 6.2: CONTEXT MENU ====================

    @Override
    public void onCreateContextMenu(ContextMenu menu, View v, ContextMenu.ContextMenuInfo menuInfo) {
        super.onCreateContextMenu(menu, v, menuInfo);
        
        if (contextMenuWeather != null) {
            menu.setHeaderTitle(contextMenuWeather.getCityName());
            MenuInflater inflater = getMenuInflater();
            inflater.inflate(R.menu.context_menu_weather, menu);
        }
    }

    @Override
    public boolean onContextItemSelected(@NonNull MenuItem item) {
        if (contextMenuWeather == null) return false;

        int itemId = item.getItemId();

        if (itemId == R.id.context_refresh) {
            fetchAndSaveWeather(contextMenuWeather.getCityName());
            return true;
        } else if (itemId == R.id.context_edit) {
            showEditCityDialog(contextMenuWeather, selectedPosition);
            return true;
        } else if (itemId == R.id.context_share) {
            shareWeather(contextMenuWeather);
            return true;
        } else if (itemId == R.id.context_delete) {
            deleteWeather(contextMenuWeather, selectedPosition);
            return true;
        }

        return super.onContextItemSelected(item);
    }

    /**
     * Share weather data using Intent
     */
    private void shareWeather(WeatherData weather) {
        String shareText = "Weather in " + weather.getLocationString() + ":\n" +
                "Temperature: " + weather.getTemperatureString() + "\n" +
                "Condition: " + weather.getDescription() + "\n" +
                "Humidity: " + weather.getHumidityString() + "\n" +
                "Wind: " + weather.getWindSpeedString();

        Intent shareIntent = new Intent(Intent.ACTION_SEND);
        shareIntent.setType("text/plain");
        shareIntent.putExtra(Intent.EXTRA_SUBJECT, "Weather in " + weather.getCityName());
        shareIntent.putExtra(Intent.EXTRA_TEXT, shareText);
        startActivity(Intent.createChooser(shareIntent, "Share Weather"));
    }

    /**
     * Show edit city dialog
     */
    private void showEditCityDialog(WeatherData weather, int position) {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("Edit Location");

        final EditText input = new EditText(this);
        input.setText(weather.getCityName());
        input.setPadding(50, 30, 50, 30);
        builder.setView(input);

        builder.setPositiveButton("Update", new DialogInterface.OnClickListener() {
            @Override
            public void onClick(DialogInterface dialog, int which) {
                String newCity = input.getText().toString().trim();
                if (!TextUtils.isEmpty(newCity)) {
                    // Delete old and fetch new
                    databaseHelper.deleteWeatherData(weather.getId());
                    fetchAndSaveWeather(newCity);
                }
            }
        });

        builder.setNegativeButton("Cancel", null);
        builder.show();
    }

    /**
     * Delete weather data
     */
    private void deleteWeather(WeatherData weather, int position) {
        new AlertDialog.Builder(this)
                .setTitle("Delete")
                .setMessage("Remove " + weather.getCityName() + " from your list?")
                .setPositiveButton("Delete", new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int which) {
                        databaseHelper.deleteWeatherData(weather.getId());
                        weatherAdapter.removeItem(position);
                        updateEmptyState();
                        Toast.makeText(MainActivity.this, "Deleted", Toast.LENGTH_SHORT).show();
                    }
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    // ==================== SECTION 5.4: ADAPTER CLICK LISTENERS ====================

    @Override
    public void onItemClick(WeatherData weatherData, int position) {
        // Navigate to detail activity
        Intent intent = new Intent(this, WeatherDetailActivity.class);
        intent.putExtra("weather_data", weatherData);
        startActivity(intent);
    }

    @Override
    public void onItemLongClick(WeatherData weatherData, int position, View view) {
        selectedPosition = position;
        contextMenuWeather = weatherData;
        openContextMenu(view);
    }

    // ==================== SECTION 6.3: POPUP MENU LISTENERS ====================

    @Override
    public void onRefresh(WeatherData weatherData, int position) {
        fetchAndSaveWeather(weatherData.getCityName());
    }

    @Override
    public void onDelete(WeatherData weatherData, int position) {
        deleteWeather(weatherData, position);
    }

    @Override
    public void onViewDetails(WeatherData weatherData, int position) {
        onItemClick(weatherData, position);
    }

    @Override
    public void onViewMap(WeatherData weatherData, int position) {
        // Section 7: Open WebView with map
        Intent intent = new Intent(this, WebViewActivity.class);
        intent.putExtra("url", "https://openweathermap.org/weathermap?basemap=map&cities=true&layer=temperature&lat=" +
                weatherData.getLatitude() + "&lon=" + weatherData.getLongitude() + "&zoom=10");
        intent.putExtra("title", weatherData.getCityName() + " Map");
        startActivity(intent);
    }

    // ==================== SECTION 9: LIFECYCLE MANAGEMENT ====================

    @Override
    protected void onSaveInstanceState(@NonNull Bundle outState) {
        super.onSaveInstanceState(outState);
        outState.putInt(KEY_SELECTED_POSITION, selectedPosition);
    }

    @Override
    protected void onResume() {
        super.onResume();
        // Reload data in case it was modified elsewhere
        loadWeatherData();
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        // Cancel pending network requests
        if (apiService != null) {
            apiService.cancelAllRequests();
        }
    }
}
