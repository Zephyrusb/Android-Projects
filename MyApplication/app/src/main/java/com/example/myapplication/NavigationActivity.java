package com.example.myapplication;

import android.Manifest;
import android.content.pm.PackageManager;
import android.location.Address;
import android.location.Geocoder;
import android.location.Location;
import android.os.Bundle;
import android.widget.EditText;
import android.widget.Toast;
import android.content.Intent;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;

import com.google.android.gms.location.FusedLocationProviderClient;
import com.google.android.gms.location.LocationServices;
import com.google.android.gms.maps.CameraUpdateFactory;
import com.google.android.gms.maps.GoogleMap;
import com.google.android.gms.maps.SupportMapFragment;
import com.google.android.gms.maps.model.LatLng;
import com.google.android.gms.maps.model.MarkerOptions;
import com.google.android.libraries.places.api.Places;
import com.google.android.libraries.places.api.model.Place;
import com.google.android.libraries.places.widget.AutocompleteSupportFragment;
import com.google.android.libraries.places.widget.listener.PlaceSelectionListener;

import java.io.IOException;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;

public class NavigationActivity extends BaseActivity {

    private static final int LOCATION_PERMISSION_REQUEST_CODE = 1001;
    private GoogleMap mMap;
    private FusedLocationProviderClient fusedLocationClient;
    private LatLng currentLatLng;
    private LatLng destinationLatLng;
    private AutocompleteSupportFragment autocompleteFragmentStart;
    private AutocompleteSupportFragment autocompleteFragmentEnd;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_navigation);


        fusedLocationClient = LocationServices.getFusedLocationProviderClient(this);

        if (!Places.isInitialized()) {
            Places.initialize(getApplicationContext(), getString(R.string.google_maps_key));
        }

        setupMap();
        setupAutocomplete();

        findViewById(R.id.btn_navigate).setOnClickListener(view -> {
            if (currentLatLng != null && destinationLatLng != null) {
                String uri = "http://maps.google.com/maps?saddr=" +
                        currentLatLng.latitude + "," + currentLatLng.longitude +
                        "&daddr=" + destinationLatLng.latitude + "," + destinationLatLng.longitude;

                Intent intent = new Intent(Intent.ACTION_VIEW, android.net.Uri.parse(uri));
                intent.setPackage("com.google.android.apps.maps");

                if (intent.resolveActivity(getPackageManager()) != null) {
                    startActivity(intent);
                } else {
                    Toast.makeText(NavigationActivity.this, "Google Maps app not installed", Toast.LENGTH_SHORT).show();
                }
            } else {
                Toast.makeText(NavigationActivity.this, "Please select both locations", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void setupMap() {
        SupportMapFragment mapFragment = (SupportMapFragment) getSupportFragmentManager()
                .findFragmentById(R.id.map);
        if (mapFragment != null) {
            mapFragment.getMapAsync(googleMap -> {
                mMap = googleMap;
                requestLocationPermissionAndEnableLocation();
            });
        }
    }

    private void requestLocationPermissionAndEnableLocation() {
        if (ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION)
                != PackageManager.PERMISSION_GRANTED) {

            ActivityCompat.requestPermissions(
                    this,
                    new String[]{Manifest.permission.ACCESS_FINE_LOCATION},
                    LOCATION_PERMISSION_REQUEST_CODE
            );
            return;
        }

        enableUserLocation();
    }

    private void enableUserLocation() {
        if (mMap != null) {
            if (ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED &&
                    ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_COARSE_LOCATION) != PackageManager.PERMISSION_GRANTED) {
                return;
            }

            mMap.setMyLocationEnabled(true);

            fusedLocationClient.getLastLocation().addOnSuccessListener(location -> {
                if (location != null) {
                    currentLatLng = new LatLng(location.getLatitude(), location.getLongitude());

                    // Autofill address into autocomplete fragment
                    Geocoder geocoder = new Geocoder(this, Locale.getDefault());
                    try {
                        List<Address> addresses = geocoder.getFromLocation(currentLatLng.latitude, currentLatLng.longitude, 1);
                        if (addresses != null && !addresses.isEmpty()) {
                            String address = addresses.get(0).getAddressLine(0);
                            AutocompleteSupportFragment autocompleteFragmentStart = (AutocompleteSupportFragment)
                                    getSupportFragmentManager().findFragmentById(R.id.autocomplete_fragment_start);
                            if (autocompleteFragmentStart != null && autocompleteFragmentStart.getView() != null) {
                                EditText editText = autocompleteFragmentStart.getView().findViewById(com.google.android.libraries.places.R.id.places_autocomplete_search_input);
                                editText.setText(address);
                            }
                        }
                    } catch (IOException e) {
                        e.printStackTrace();
                    }

                    updateMapWithMarkers();
                    mMap.moveCamera(CameraUpdateFactory.newLatLngZoom(currentLatLng, 15));
                } else {
                    Toast.makeText(this, "Unable to get current location", Toast.LENGTH_SHORT).show();
                }
            });
        }
    }

    private void setupAutocomplete() {


        AutocompleteSupportFragment autocompleteFragmentStart = (AutocompleteSupportFragment)
                getSupportFragmentManager().findFragmentById(R.id.autocomplete_fragment_start);

        AutocompleteSupportFragment autocompleteFragmentEnd = (AutocompleteSupportFragment)
                getSupportFragmentManager().findFragmentById(R.id.autocomplete_fragment_end);

        if (autocompleteFragmentStart != null && autocompleteFragmentEnd != null) {
            autocompleteFragmentStart.setPlaceFields(Arrays.asList(Place.Field.ID, Place.Field.NAME, Place.Field.LAT_LNG));
            autocompleteFragmentEnd.setPlaceFields(Arrays.asList(Place.Field.ID, Place.Field.NAME, Place.Field.LAT_LNG));

            autocompleteFragmentStart.setHint("Using Current Location");
            autocompleteFragmentEnd.setHint("Enter Destination");
            autocompleteFragmentStart.getView().setBackgroundResource(R.drawable.rounded_input);
            autocompleteFragmentEnd.getView().setBackgroundResource(R.drawable.rounded_input);

            autocompleteFragmentStart.setOnPlaceSelectedListener(new PlaceSelectionListener() {

                @Override
                public void onPlaceSelected(@NonNull Place place) {
                    currentLatLng = place.getLatLng();
                    updateMapWithMarkers();
                }

                @Override
                public void onError(@NonNull com.google.android.gms.common.api.Status status) {
                    Toast.makeText(NavigationActivity.this, "Error: " + status.getStatusMessage(), Toast.LENGTH_SHORT).show();
                }
            });

            autocompleteFragmentEnd.setOnPlaceSelectedListener(new PlaceSelectionListener() {
                @Override
                public void onPlaceSelected(@NonNull Place place) {
                    destinationLatLng = place.getLatLng();
                    updateMapWithMarkers();
                }

                @Override
                public void onError(@NonNull com.google.android.gms.common.api.Status status) {
                    Toast.makeText(NavigationActivity.this, "Error: " + status.getStatusMessage(), Toast.LENGTH_SHORT).show();
                }
            });
        }
    }

    private void updateMapWithMarkers() {
        if (mMap != null) {
            mMap.clear();
            if (currentLatLng != null) {
                mMap.addMarker(new MarkerOptions().position(currentLatLng).title("Start Location"));
                mMap.moveCamera(CameraUpdateFactory.newLatLngZoom(currentLatLng, 12));
            }
            if (destinationLatLng != null) {
                mMap.addMarker(new MarkerOptions().position(destinationLatLng).title("Destination"));
            }
        }
    }

    @Override
    public void onRequestPermissionsResult(int requestCode,
                                           @NonNull String[] permissions,
                                           @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);

        if (requestCode == LOCATION_PERMISSION_REQUEST_CODE) {
            if (grantResults.length > 0 &&
                    grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                enableUserLocation();
            } else {
                Toast.makeText(this, "Location permission denied", Toast.LENGTH_SHORT).show();
            }
        }
    }
}
