package com.weather.app.adapter;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.MenuItem;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.PopupMenu;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.cardview.widget.CardView;
import androidx.recyclerview.widget.RecyclerView;

import com.weather.app.R;
import com.weather.app.model.WeatherData;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Locale;

/**
 * WeatherAdapter - Custom RecyclerView Adapter
 * 
 * Section 5: Adapter Implementation
 * - 5.2: Custom adapter using RecyclerView.Adapter
 * - 5.3: Bind SQLite data to UI components
 * - 5.4: Handle item click events
 * 
 * Section 6.3: Popup Menu for quick actions
 */
public class WeatherAdapter extends RecyclerView.Adapter<WeatherAdapter.WeatherViewHolder> {
    
    // Data list
    private List<WeatherData> weatherList;
    private Context context;
    
    // Click listener interface
    private OnItemClickListener itemClickListener;
    private OnItemLongClickListener itemLongClickListener;
    
    /**
     * Section 5.4: Interface for item click events
     */
    public interface OnItemClickListener {
        void onItemClick(WeatherData weatherData, int position);
    }
    
    /**
     * Interface for long click (context menu trigger)
     */
    public interface OnItemLongClickListener {
        void onItemLongClick(WeatherData weatherData, int position, View view);
    }
    
    /**
     * Interface for popup menu actions
     */
    public interface OnPopupMenuClickListener {
        void onRefresh(WeatherData weatherData, int position);
        void onDelete(WeatherData weatherData, int position);
        void onViewDetails(WeatherData weatherData, int position);
        void onViewMap(WeatherData weatherData, int position);
    }
    
    private OnPopupMenuClickListener popupMenuClickListener;
    
    /**
     * Constructor
     */
    public WeatherAdapter(Context context, List<WeatherData> weatherList) {
        this.context = context;
        this.weatherList = weatherList;
    }
    
    /**
     * Set item click listener
     */
    public void setOnItemClickListener(OnItemClickListener listener) {
        this.itemClickListener = listener;
    }
    
    /**
     * Set long click listener
     */
    public void setOnItemLongClickListener(OnItemLongClickListener listener) {
        this.itemLongClickListener = listener;
    }
    
    /**
     * Set popup menu click listener
     */
    public void setOnPopupMenuClickListener(OnPopupMenuClickListener listener) {
        this.popupMenuClickListener = listener;
    }
    
    /**
     * Section 5.2: Create ViewHolder
     */
    @NonNull
    @Override
    public WeatherViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_weather, parent, false);
        return new WeatherViewHolder(view);
    }
    
    /**
     * Section 5.3: Bind data to ViewHolder
     */
    @Override
    public void onBindViewHolder(@NonNull WeatherViewHolder holder, int position) {
        WeatherData weather = weatherList.get(position);
        
        // Bind data to views
        holder.cityNameText.setText(weather.getLocationString());
        holder.temperatureText.setText(weather.getTemperatureString());
        holder.descriptionText.setText(weather.getDescription());
        holder.humidityText.setText("Humidity: " + weather.getHumidityString());
        holder.windText.setText("Wind: " + weather.getWindSpeedString());
        
        // Format and display timestamp
        SimpleDateFormat sdf = new SimpleDateFormat("MMM dd, HH:mm", Locale.getDefault());
        String timeStr = sdf.format(new Date(weather.getTimestamp()));
        holder.timestampText.setText("Updated: " + timeStr);
        
        // Set weather icon based on description
        setWeatherIcon(holder.weatherIcon, weather.getDescription());
        
        // Show stale indicator if data is old
        if (weather.isStale()) {
            holder.staleIndicator.setVisibility(View.VISIBLE);
        } else {
            holder.staleIndicator.setVisibility(View.GONE);
        }
        
        // Section 5.4: Handle item click
        holder.cardView.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (itemClickListener != null) {
                    itemClickListener.onItemClick(weather, holder.getAdapterPosition());
                }
            }
        });
        
        // Handle long click for context menu
        holder.cardView.setOnLongClickListener(new View.OnLongClickListener() {
            @Override
            public boolean onLongClick(View v) {
                if (itemLongClickListener != null) {
                    itemLongClickListener.onItemLongClick(weather, holder.getAdapterPosition(), v);
                    return true;
                }
                return false;
            }
        });
        
        // Section 6.3: Popup menu button
        holder.menuButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                showPopupMenu(v, weather, holder.getAdapterPosition());
            }
        });
    }
    
    @Override
    public int getItemCount() {
        return weatherList != null ? weatherList.size() : 0;
    }
    
    /**
     * Section 6.3: Show popup menu for quick actions
     */
    private void showPopupMenu(View view, WeatherData weather, int position) {
        PopupMenu popupMenu = new PopupMenu(context, view);
        popupMenu.inflate(R.menu.popup_menu_weather);
        
        popupMenu.setOnMenuItemClickListener(new PopupMenu.OnMenuItemClickListener() {
            @Override
            public boolean onMenuItemClick(MenuItem item) {
                if (popupMenuClickListener == null) return false;
                
                int itemId = item.getItemId();
                if (itemId == R.id.popup_refresh) {
                    popupMenuClickListener.onRefresh(weather, position);
                    return true;
                } else if (itemId == R.id.popup_delete) {
                    popupMenuClickListener.onDelete(weather, position);
                    return true;
                } else if (itemId == R.id.popup_details) {
                    popupMenuClickListener.onViewDetails(weather, position);
                    return true;
                } else if (itemId == R.id.popup_map) {
                    popupMenuClickListener.onViewMap(weather, position);
                    return true;
                }
                return false;
            }
        });
        
        popupMenu.show();
    }
    
    /**
     * Set weather icon based on description
     */
    private void setWeatherIcon(ImageView imageView, String description) {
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
        imageView.setImageResource(iconRes);
    }
    
    /**
     * Update data list
     */
    public void updateData(List<WeatherData> newList) {
        this.weatherList = newList;
        notifyDataSetChanged();
    }
    
    /**
     * Add single item
     */
    public void addItem(WeatherData weather) {
        weatherList.add(0, weather);
        notifyItemInserted(0);
    }
    
    /**
     * Remove item at position
     */
    public void removeItem(int position) {
        if (position >= 0 && position < weatherList.size()) {
            weatherList.remove(position);
            notifyItemRemoved(position);
        }
    }
    
    /**
     * Update item at position
     */
    public void updateItem(int position, WeatherData weather) {
        if (position >= 0 && position < weatherList.size()) {
            weatherList.set(position, weather);
            notifyItemChanged(position);
        }
    }
    
    /**
     * Get item at position
     */
    public WeatherData getItem(int position) {
        if (position >= 0 && position < weatherList.size()) {
            return weatherList.get(position);
        }
        return null;
    }
    
    /**
     * Section 5.2: ViewHolder class
     */
    public static class WeatherViewHolder extends RecyclerView.ViewHolder {
        CardView cardView;
        TextView cityNameText;
        TextView temperatureText;
        TextView descriptionText;
        TextView humidityText;
        TextView windText;
        TextView timestampText;
        ImageView weatherIcon;
        ImageView menuButton;
        View staleIndicator;
        
        public WeatherViewHolder(@NonNull View itemView) {
            super(itemView);
            
            cardView = itemView.findViewById(R.id.cardView);
            cityNameText = itemView.findViewById(R.id.cityNameText);
            temperatureText = itemView.findViewById(R.id.temperatureText);
            descriptionText = itemView.findViewById(R.id.descriptionText);
            humidityText = itemView.findViewById(R.id.humidityText);
            windText = itemView.findViewById(R.id.windText);
            timestampText = itemView.findViewById(R.id.timestampText);
            weatherIcon = itemView.findViewById(R.id.weatherIcon);
            menuButton = itemView.findViewById(R.id.menuButton);
            staleIndicator = itemView.findViewById(R.id.staleIndicator);
        }
    }
}
