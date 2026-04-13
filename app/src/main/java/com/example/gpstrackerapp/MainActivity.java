package com.example.gpstrackerapp;

import android.Manifest;
import android.content.Context;
import android.content.pm.PackageManager;
import android.location.Location;
import android.location.LocationListener;
import android.location.LocationManager;
import android.os.Bundle;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;

import com.android.volley.Request;
import com.android.volley.RequestQueue;
import com.android.volley.toolbox.StringRequest;
import com.android.volley.toolbox.Volley;

import org.json.JSONException;
import org.json.JSONObject;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;

public class MainActivity extends AppCompatActivity {

    private static final int PERMISSION_REQUEST_CODE = 42;
    private static final String SERVER_URL =
            "http://VOTRE_IP/gps_tracker/savePosition.php";

    private TextView tvLatitude, tvLongitude, tvAccuracy, tvStatus, tvLastSent;
    private RequestQueue requestQueue;
    private LocationManager locationManager;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        bindViews();
        requestQueue = Volley.newRequestQueue(getApplicationContext());
        requestPermissionsIfNeeded();
    }

    private void bindViews() {
        tvLatitude  = findViewById(R.id.tvLatitude);
        tvLongitude = findViewById(R.id.tvLongitude);
        tvAccuracy  = findViewById(R.id.tvAccuracy);
        tvStatus    = findViewById(R.id.tvStatus);
        tvLastSent  = findViewById(R.id.tvLastSent);
    }

    private void requestPermissionsIfNeeded() {
        String[] perms = {
                Manifest.permission.ACCESS_FINE_LOCATION,
                Manifest.permission.ACCESS_COARSE_LOCATION,
                Manifest.permission.READ_PHONE_STATE
        };
        ActivityCompat.requestPermissions(this, perms, PERMISSION_REQUEST_CODE);
    }

    @Override
    public void onRequestPermissionsResult(int requestCode,
            @NonNull String[] permissions, @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == PERMISSION_REQUEST_CODE) {
            startLocationTracking();
        }
    }

    private void startLocationTracking() {
        if (ActivityCompat.checkSelfPermission(this,
                Manifest.permission.ACCESS_FINE_LOCATION)
                != PackageManager.PERMISSION_GRANTED) {
            tvStatus.setText("Permissions GPS refusées.");
            return;
        }

        locationManager = (LocationManager) getSystemService(Context.LOCATION_SERVICE);

        locationManager.requestLocationUpdates(
                LocationManager.GPS_PROVIDER,
                30000,   // 30 secondes
                50,      // 50 mètres
                locationListener
        );

        tvStatus.setText("GPS actif — en écoute...");
    }

    private final LocationListener locationListener = new LocationListener() {
        @Override
        public void onLocationChanged(@NonNull Location location) {
            double lat = location.getLatitude();
            double lon = location.getLongitude();
            float  acc = location.getAccuracy();

            tvLatitude.setText(String.format(Locale.FRANCE,
                    "Latitude : %.6f°", lat));
            tvLongitude.setText(String.format(Locale.FRANCE,
                    "Longitude : %.6f°", lon));
            tvAccuracy.setText(String.format(Locale.FRANCE,
                    "Précision : ±%.0f m", acc));
            tvStatus.setText("Nouvelle position détectée ✓");

            sendLocationToServer(lat, lon);
        }

        @Override
        public void onProviderEnabled(@NonNull String provider) {
            tvStatus.setText("GPS activé");
        }

        @Override
        public void onProviderDisabled(@NonNull String provider) {
            tvStatus.setText("GPS désactivé — vérifie les paramètres");
        }
    };

    private void sendLocationToServer(final double lat, final double lon) {
        StringRequest req = new StringRequest(
                Request.Method.POST,
                SERVER_URL,
                response -> handleServerResponse(response),
                error -> {
                    tvStatus.setText("Erreur réseau : " + error.getMessage());
                    Toast.makeText(this, "Envoi échoué", Toast.LENGTH_SHORT).show();
                }
        ) {
            @Override
            protected Map<String, String> getParams() {
                String deviceId = getDeviceIdentifier();
                String timestamp = new SimpleDateFormat(
                        "yyyy-MM-dd HH:mm:ss", Locale.FRANCE).format(new Date());

                Map<String, String> params = new HashMap<>();
                params.put("latitude",    String.valueOf(lat));
                params.put("longitude",   String.valueOf(lon));
                params.put("recorded_at", timestamp);
                params.put("device_id",   deviceId);
                return params;
            }
        };

        requestQueue.add(req);
    }

    private void handleServerResponse(String response) {
        try {
            JSONObject json = new JSONObject(response);
            String status = json.getString("status");
            String msg    = json.getString("message");

            if ("success".equals(status)) {
                String now = new SimpleDateFormat("HH:mm:ss",
                        Locale.FRANCE).format(new Date());
                tvLastSent.setText("Dernier envoi : " + now + " ✓");
            } else {
                tvStatus.setText("Serveur : " + msg);
            }
        } catch (JSONException e) {
            tvStatus.setText("Réponse inattendue du serveur");
        }
    }

    private String getDeviceIdentifier() {
        String androidId = android.provider.Settings.Secure.getString(
                getContentResolver(),
                android.provider.Settings.Secure.ANDROID_ID
        );
        if (androidId != null && !androidId.isEmpty()) {
            return androidId;
        }
        return android.os.Build.MODEL + "_" + android.os.Build.MANUFACTURER;
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (locationManager != null) {
            locationManager.removeUpdates(locationListener);
        }
    }
}