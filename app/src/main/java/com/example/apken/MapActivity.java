package com.example.apken;

import androidx.fragment.app.FragmentActivity;
import android.app.Activity;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.Toast;

import com.google.android.gms.maps.CameraUpdate;
import com.google.android.gms.maps.CameraUpdateFactory;
import com.google.android.gms.maps.GoogleMap;
import com.google.android.gms.maps.OnMapReadyCallback;
import com.google.android.gms.maps.SupportMapFragment;
import com.google.android.gms.maps.model.LatLng;
import com.google.android.gms.maps.model.LatLngBounds;
import com.google.android.gms.maps.model.Marker;
import com.google.android.gms.maps.model.MarkerOptions;
import com.loopj.android.http.AsyncHttpClient;
import com.loopj.android.http.AsyncHttpResponseHandler;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import cz.msebera.android.httpclient.Header;

public class MapActivity extends FragmentActivity implements OnMapReadyCallback {

    private GoogleMap mMap;
    private boolean isPicker = false;
    private LatLng selectedLocation;
    private Marker selectedLocationMarker;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_map);

        isPicker = getIntent().getBooleanExtra("isPicker", false);

        SupportMapFragment mapFragment = (SupportMapFragment) getSupportFragmentManager()
                .findFragmentById(R.id.map);
        mapFragment.getMapAsync(this);
    }

    @Override
    public void onMapReady(GoogleMap googleMap) {
        mMap = googleMap;

        Button btn_ConfirmLocation = findViewById(R.id.btn_ConfirmLocation);

        if (isPicker) {
            btn_ConfirmLocation.setVisibility(View.VISIBLE);
            mMap.setOnMapClickListener(latLng -> {
                if (selectedLocationMarker != null) {
                    selectedLocationMarker.remove();
                }
                selectedLocation = latLng;
                selectedLocationMarker = mMap.addMarker(new MarkerOptions().position(latLng).title("Selected Location"));
            });

            btn_ConfirmLocation.setOnClickListener(v -> {
                if (selectedLocation != null) {
                    Intent resultIntent = new Intent();
                    resultIntent.putExtra("latitude", String.valueOf(selectedLocation.latitude));
                    resultIntent.putExtra("longitude", String.valueOf(selectedLocation.longitude));
                    setResult(Activity.RESULT_OK, resultIntent);
                    finish();
                }
            });

        } else {
            SharedPreferences preferences = getSharedPreferences("userPreferences", Activity.MODE_PRIVATE);
            String userId = preferences.getString("userId", "0");

            AsyncHttpClient client = new AsyncHttpClient();
            String url = "https://dev.imagit.pl/mobilne/api/restaurants/" + userId;

            client.get(url, new AsyncHttpResponseHandler() {
                @Override
                public void onSuccess(int statusCode, Header[] headers, byte[] responseBody) {
                    String JSON = new String(responseBody);
                    try {
                        JSONArray jArray = new JSONArray(JSON);
                        if (jArray.length() == 0) {
                            Toast.makeText(MapActivity.this, "No restaurants to show on map.", Toast.LENGTH_SHORT).show();
                            return;
                        }

                        LatLngBounds.Builder builder = new LatLngBounds.Builder();
                        boolean hasValidLocation = false;

                        for (int i = 0; i < jArray.length(); i++) {
                            JSONObject jObject = jArray.getJSONObject(i);
                            try {
                                String restaurantName = jObject.getString("RESTAURANT_NAME");
                                double lat = jObject.getDouble("RESTAURANT_LAT");
                                double lng = jObject.getDouble("RESTAURANT_LONG");

                                if (lat != 0 && lng != 0) {
                                    LatLng restaurantLocation = new LatLng(lat, lng);
                                    mMap.addMarker(new MarkerOptions().position(restaurantLocation).title(restaurantName));
                                    builder.include(restaurantLocation);
                                    hasValidLocation = true;
                                }
                            } catch (JSONException e) {
                            }
                        }

                        if (hasValidLocation) {
                            LatLngBounds bounds = builder.build();
                            int padding = 100;
                            CameraUpdate cu = CameraUpdateFactory.newLatLngBounds(bounds, padding);
                            mMap.moveCamera(cu);
                        }

                    } catch (JSONException e) {
                    }
                }

                @Override
                public void onFailure(int statusCode, Header[] headers, byte[] responseBody, Throwable error) {
                     Toast.makeText(MapActivity.this, R.string.errorAPI, Toast.LENGTH_SHORT).show();
                }
            });
        }
    }
}
