package com.example.localisationsmartphone;

import android.Manifest;
import android.annotation.SuppressLint;
import android.content.Context;
import android.content.pm.PackageManager;
import android.location.Location;
import android.location.LocationListener;
import android.location.LocationManager;
import android.os.Bundle;
import android.provider.Settings;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;

import com.example.localisationsmartphone.databinding.ActivityMainBinding;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;

import okhttp3.OkHttpClient;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;
import retrofit2.Retrofit;
import retrofit2.converter.scalars.ScalarsConverterFactory;

public class MainActivity extends AppCompatActivity {

    // ── Configuration ────────────────────────────────────────────────────────
    private static final String BASE_URL      = "http://192.168.1.107/localisation/";
    private static final int    REQ_PERMS     = 42;
    private static final long   GPS_INTERVAL  = 60_000L;   // ms
    private static final float  GPS_MIN_DIST  = 150f;      // metres

    private static final String[] REQUIRED_PERMISSIONS = {
            Manifest.permission.ACCESS_FINE_LOCATION,
            Manifest.permission.ACCESS_COARSE_LOCATION,
            Manifest.permission.READ_PHONE_STATE
    };

    // ── State ─────────────────────────────────────────────────────────────────
    private ActivityMainBinding binding;
    private LocationManager     locationManager;
    private GpsRepository       gpsRepository;
    private boolean             isActive = false;

    // ── Location callback ─────────────────────────────────────────────────────
    private final LocationListener onLocationUpdate = new LocationListener() {
        @Override
        public void onLocationChanged(@NonNull Location loc) {
            refreshCoordinatesUI(loc);
            uploadCoordinates(loc);
        }

        @Override
        public void onProviderEnabled(@NonNull String provider) {
            setStatusText("GPS activé", R.color.accent_green);
        }

        @Override
        public void onProviderDisabled(@NonNull String provider) {
            setStatusText("GPS désactivé", R.color.text_secondary);
        }
    };

    // ── Lifecycle ─────────────────────────────────────────────────────────────
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityMainBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        locationManager = (LocationManager) getSystemService(Context.LOCATION_SERVICE);
        gpsRepository   = buildRepository();

        binding.btnToggle.setOnClickListener(v -> onToggleClicked());
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (isActive) locationManager.removeUpdates(onLocationUpdate);
    }

    // ── Button handler ────────────────────────────────────────────────────────
    private void onToggleClicked() {
        if (isActive) {
            stopSession();
        } else {
            checkAndRequestPermissions();
        }
    }

    // ── Permissions ───────────────────────────────────────────────────────────
    private void checkAndRequestPermissions() {
        boolean allGranted = true;
        for (String p : REQUIRED_PERMISSIONS) {
            if (ActivityCompat.checkSelfPermission(this, p) != PackageManager.PERMISSION_GRANTED) {
                allGranted = false;
                break;
            }
        }
        if (allGranted) {
            beginSession();
        } else {
            ActivityCompat.requestPermissions(this, REQUIRED_PERMISSIONS, REQ_PERMS);
        }
    }

    @Override
    public void onRequestPermissionsResult(int code,
                                           @NonNull String[] perms,
                                           @NonNull int[] results) {
        super.onRequestPermissionsResult(code, perms, results);
        if (code != REQ_PERMS) return;

        for (int r : results) {
            if (r != PackageManager.PERMISSION_GRANTED) {
                showServerMessage(getString(R.string.permission_denied), R.color.accent_red);
                return;
            }
        }
        beginSession();
    }

    // ── Session control ───────────────────────────────────────────────────────
    @SuppressLint("MissingPermission")
    private void beginSession() {
        locationManager.requestLocationUpdates(
                LocationManager.GPS_PROVIDER,
                GPS_INTERVAL,
                GPS_MIN_DIST,
                onLocationUpdate);

        isActive = true;
        setStatusText("En cours — écoute GPS", R.color.accent_green);
        binding.btnToggle.setText(getString(R.string.btn_stop));
        binding.btnToggle.setBackgroundTintList(getColorStateList(R.color.accent_red));
        binding.btnToggle.setTextColor(getColor(R.color.text_primary));
    }

    private void stopSession() {
        locationManager.removeUpdates(onLocationUpdate);
        isActive = false;
        setStatusText("Inactif", R.color.text_secondary);
        binding.btnToggle.setText(getString(R.string.btn_start));
        binding.btnToggle.setBackgroundTintList(getColorStateList(R.color.accent_green));
        binding.btnToggle.setTextColor(getColor(R.color.black));
    }

    // ── UI helpers ────────────────────────────────────────────────────────────
    private void refreshCoordinatesUI(Location loc) {
        binding.tvLatitude .setText(String.format(Locale.US, "%.5f°", loc.getLatitude()));
        binding.tvLongitude.setText(String.format(Locale.US, "%.5f°", loc.getLongitude()));
        binding.tvAltitude .setText(String.format(Locale.US, "%.1f m", loc.getAltitude()));
        binding.tvAccuracy .setText(String.format(Locale.US, "%.0f m",  loc.getAccuracy()));
    }

    private void setStatusText(String msg, int colorRes) {
        binding.tvStatus.setText(msg);
        binding.tvStatus.setTextColor(getColor(colorRes));
    }

    private void showServerMessage(String msg, int colorRes) {
        binding.tvServerResponse.setText(msg);
        binding.tvServerResponse.setTextColor(getColor(colorRes));
    }

    // ── Network ───────────────────────────────────────────────────────────────
    private void uploadCoordinates(Location loc) {
        String ts = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault())
                .format(new Date());

        Map<String, String> payload = new HashMap<>();
        payload.put("latitude",      String.valueOf(loc.getLatitude()));
        payload.put("longitude",     String.valueOf(loc.getLongitude()));
        payload.put("date_position", ts);
        payload.put("imei",          readDeviceId());

        showServerMessage("Envoi…", R.color.text_secondary);

        gpsRepository.postPosition(payload).enqueue(new Callback<String>() {
            @Override
            public void onResponse(@NonNull Call<String> call,
                                   @NonNull Response<String> resp) {
                if (resp.isSuccessful() && resp.body() != null) {
                    showServerMessage(ts + " — " + resp.body().trim(), R.color.accent_green);
                } else {
                    showServerMessage("Erreur HTTP " + resp.code(), R.color.accent_red);
                }
            }

            @Override
            public void onFailure(@NonNull Call<String> call, @NonNull Throwable t) {
                showServerMessage("Réseau indisponible", R.color.accent_red);
            }
        });
    }

    @SuppressLint({"MissingPermission", "HardwareIds"})
    private String readDeviceId() {
        return Settings.Secure.getString(getContentResolver(), Settings.Secure.ANDROID_ID);
    }

    private GpsRepository buildRepository() {
        return new Retrofit.Builder()
                .baseUrl(BASE_URL)
                .client(new OkHttpClient())
                .addConverterFactory(ScalarsConverterFactory.create())
                .build()
                .create(GpsRepository.class);
    }
}
