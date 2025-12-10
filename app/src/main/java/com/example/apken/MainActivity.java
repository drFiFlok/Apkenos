package com.example.apken;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import android.app.Activity;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.ListView;
import android.widget.Toast;

import com.loopj.android.http.AsyncHttpClient;
import com.loopj.android.http.AsyncHttpResponseHandler;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.ArrayList;

import cz.msebera.android.httpclient.Header;

public class MainActivity extends AppCompatActivity {

    private ArrayList<JSONObject> restaurantJsonObjects = new ArrayList<>();
    private ArrayList<String> restaurantDisplayStrings = new ArrayList<>();
    private ArrayAdapter<String> restaurantsAdapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        Button btn_AddRestaurant = findViewById(R.id.btn_AddRestaurant);
        Button btn_ShowMap = findViewById(R.id.btn_ShowMap);

        final ListView lv_Restaurants = findViewById(R.id.lv_Restaurants);
        SharedPreferences preferences = getSharedPreferences("userPreferences", Activity.MODE_PRIVATE);
        String userId = preferences.getString("userId", "0");

        restaurantsAdapter = new ArrayAdapter<>(MainActivity.this, android.R.layout.simple_list_item_1, restaurantDisplayStrings);
        lv_Restaurants.setAdapter(restaurantsAdapter);

        loadRestaurants(userId);

        lv_Restaurants.setOnItemClickListener(new AdapterView.OnItemClickListener() {
            @Override
            public void onItemClick(AdapterView<?> parent, View view, int position, long id) {
                try {
                    JSONObject selectedRestaurant = restaurantJsonObjects.get(position);
                    String restaurantId = selectedRestaurant.getString("RESTAURANT_ID");
                    String restaurantName = selectedRestaurant.getString("RESTAURANT_NAME");

                    new AlertDialog.Builder(MainActivity.this)
                            .setTitle("Delete Restaurant")
                            .setMessage("Are you sure you want to delete " + restaurantName + "?")
                            .setPositiveButton("Yes", new DialogInterface.OnClickListener() {
                                public void onClick(DialogInterface dialog, int which) {
                                    deleteRestaurant(userId, restaurantId, position);
                                }
                            })
                            .setNegativeButton("No", null)
                            .setIcon(android.R.drawable.ic_dialog_alert)
                            .show();
                } catch (JSONException e) {
                    e.printStackTrace();
                    Toast.makeText(MainActivity.this, "Error processing restaurant data.", Toast.LENGTH_SHORT).show();
                }
            }
        });

        btn_AddRestaurant.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(MainActivity.this, AddRestaurantActivity.class);
                startActivity(intent);
            }
        });

        btn_ShowMap.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(MainActivity.this, MapActivity.class);
                startActivity(intent);
            }
        });
    }

    private void loadRestaurants(String userId) {
        AsyncHttpClient client = new AsyncHttpClient();
        String url = "https://dev.imagit.pl/mobilne/api/restaurants/" + userId;

        client.get(url, new AsyncHttpResponseHandler() {
            @Override
            public void onSuccess(int statusCode, Header[] headers, byte[] responseBody) {
                String JSON = new String(responseBody);
                try {
                    restaurantJsonObjects.clear();
                    restaurantDisplayStrings.clear();
                    JSONArray jArray = new JSONArray(JSON);
                    for (int i = 0; i < jArray.length(); i++) {
                        JSONObject jObject = jArray.getJSONObject(i);
                        restaurantJsonObjects.add(jObject);

                        String restaurantName = jObject.getString("RESTAURANT_NAME");
                        String restaurantPhone = jObject.getString("RESTAURANT_PHONE");
                        restaurantDisplayStrings.add(restaurantName + ", " + restaurantPhone);
                    }
                    restaurantsAdapter.notifyDataSetChanged();

                } catch (JSONException e) {
                    e.printStackTrace();
                }
            }

            @Override
            public void onFailure(int statusCode, Header[] headers, byte[] responseBody, Throwable error) {
                Toast.makeText(MainActivity.this, "Failed to load restaurants.", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void deleteRestaurant(String userId, String restaurantId, final int position) {
        String url = "https://dev.imagit.pl/mobilne/api/restaurant/delete/" + userId + "/" + restaurantId;
        AsyncHttpClient client = new AsyncHttpClient();

        client.get(url, new AsyncHttpResponseHandler() {
            @Override
            public void onSuccess(int statusCode, Header[] headers, byte[] responseBody) {
                String response = new String(responseBody);
                if (response.equals("OK")) {
                    Toast.makeText(MainActivity.this, "Restaurant deleted successfully", Toast.LENGTH_SHORT).show();
                    restaurantJsonObjects.remove(position);
                    restaurantDisplayStrings.remove(position);
                    restaurantsAdapter.notifyDataSetChanged();
                } else {
                    Toast.makeText(MainActivity.this, "Error: " + response, Toast.LENGTH_LONG).show();
                }
            }

            @Override
            public void onFailure(int statusCode, Header[] headers, byte[] responseBody, Throwable error) {
                Toast.makeText(MainActivity.this, R.string.errorAPI, Toast.LENGTH_LONG).show();
            }
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        SharedPreferences preferences = getSharedPreferences("userPreferences", Activity.MODE_PRIVATE);
        String userId = preferences.getString("userId", "0");
        loadRestaurants(userId);
    }
}
