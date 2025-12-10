package com.example.apken;

import android.Manifest;
import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.location.Location;
import android.location.LocationListener;
import android.location.LocationManager;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;

import com.loopj.android.http.AsyncHttpClient;
import com.loopj.android.http.AsyncHttpResponseHandler;
import com.loopj.android.http.RequestParams;

import cz.msebera.android.httpclient.Header;

public class AddRestaurantActivity extends AppCompatActivity {
    String gps_lat = "";
    String gps_long = "";
    TextView tv_Position;

    private final ActivityResultLauncher<Intent> mapResultLauncher = registerForActivityResult(
            new ActivityResultContracts.StartActivityForResult(),
            result -> {
                if (result.getResultCode() == Activity.RESULT_OK) {
                    Intent data = result.getData();
                    if (data != null) {
                        gps_lat = data.getStringExtra("latitude");
                        gps_long = data.getStringExtra("longitude");
                        tv_Position.setText("Latitude: " + gps_lat + " Longitude: " + gps_long);
                    }
                }
            });

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_restaurant);
        Button btn_AddRestaurantSubmit = findViewById(R.id.btn_AddRestaurantSubmit);
        Button btn_GetGPS = findViewById(R.id.btn_GetGPS);
        Button btn_SelectFromMap = findViewById(R.id.btn_SelectFromMap);
        tv_Position = findViewById(R.id.tv_Position);
        EditText et_RestaurantName = findViewById(R.id.et_RestaurantName);
        EditText et_RestaurantPhone = findViewById(R.id.et_RestaurantPhone);

        SharedPreferences preferences = getSharedPreferences("userPreferences", Activity.MODE_PRIVATE);
        String userId = preferences.getString("userId", "0");

        final String locationProvider = LocationManager.GPS_PROVIDER;
        final LocationManager locationManager = (LocationManager) this.getSystemService(Context.LOCATION_SERVICE);

        btn_AddRestaurantSubmit.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                String name = et_RestaurantName.getText().toString();
                String phone = et_RestaurantPhone.getText().toString();

                String url = "https://dev.imagit.pl/mobilne/api/restaurant/add";

                RequestParams params = new RequestParams();
                params.put("user", userId);
                params.put("name", name);
                params.put("phone", phone);
                params.put("lat", gps_lat);
                params.put("long", gps_long);

                AsyncHttpClient client = new AsyncHttpClient();
                client.post(url, params, new AsyncHttpResponseHandler() {
                    @Override
                    public void onSuccess(int statusCode, Header[] headers, byte[] responseBody) {
                        String response = new String(responseBody);
                        if(response.trim().equals("OK")){
                            Toast.makeText(AddRestaurantActivity.this, R.string.restaurantAdded, Toast.LENGTH_LONG).show();
                            Intent intent = new Intent(AddRestaurantActivity.this, MainActivity.class);
                            startActivity(intent);
                        }
                        else{
                            Toast.makeText(AddRestaurantActivity.this, R.string.errorAPI, Toast.LENGTH_LONG).show();
                        }
                    }

                    @Override
                    public void onFailure(int statusCode, Header[] headers, byte[] responseBody, Throwable error) {
                        Toast.makeText(AddRestaurantActivity.this, R.string.errorAPI, Toast.LENGTH_LONG).show();
                    }
                });
            }
        });

        btn_GetGPS.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                if (ActivityCompat.checkSelfPermission(AddRestaurantActivity.this, Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED && ActivityCompat.checkSelfPermission(AddRestaurantActivity.this, Manifest.permission.ACCESS_COARSE_LOCATION) != PackageManager.PERMISSION_GRANTED) {
                    return;
                }
                locationManager.requestLocationUpdates(locationProvider, 5000, 50, new LocationListener() {
                    @Override
                    public void onLocationChanged(@NonNull Location location) {
                        gps_lat = "" + location.getLatitude();
                        gps_long = "" + location.getLongitude();

                        tv_Position.setText("Latitude: " + gps_lat + " " + gps_long);
                    }
                });
            }
        });
        
        btn_SelectFromMap.setOnClickListener(v -> {
            Intent intent = new Intent(AddRestaurantActivity.this, MapActivity.class);
            intent.putExtra("isPicker", true);
            mapResultLauncher.launch(intent);
        });
    }
}
