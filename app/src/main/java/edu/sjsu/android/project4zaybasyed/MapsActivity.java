package edu.sjsu.android.project4zaybasyed;

import androidx.annotation.NonNull;
import androidx.fragment.app.FragmentActivity;
import androidx.loader.app.LoaderManager;
import androidx.loader.content.CursorLoader;
import androidx.loader.content.Loader;

import android.content.ContentValues;
import android.content.Intent;
import android.database.Cursor;
import android.net.Uri;
import android.os.Bundle;
import android.provider.Settings;
import android.view.View;

import com.google.android.gms.maps.CameraUpdate;
import com.google.android.gms.maps.CameraUpdateFactory;
import com.google.android.gms.maps.GoogleMap;
import com.google.android.gms.maps.OnMapReadyCallback;
import com.google.android.gms.maps.SupportMapFragment;
import com.google.android.gms.maps.model.LatLng;
import com.google.android.gms.maps.model.MarkerOptions;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

import edu.sjsu.android.project4zaybasyed.databinding.ActivityMapsBinding;

public class MapsActivity extends FragmentActivity implements OnMapReadyCallback, LoaderManager.LoaderCallbacks<Cursor> {

    private GoogleMap mMap;
    private ActivityMapsBinding binding;
    private final LatLng LOCATION_UNIV = new LatLng(37.335371, -121.881050);
    private final LatLng LOCATION_CS = new LatLng(37.333714, -121.881860);
    private ExecutorService executor;

    private int savedMapType = GoogleMap.MAP_TYPE_NORMAL;
    private LatLng savedCameraPosition = new LatLng(37.335371, -121.881050); // default
    private float savedZoom = 14f;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        executor = Executors.newSingleThreadExecutor();

        binding = ActivityMapsBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        SupportMapFragment mapFragment = (SupportMapFragment) getSupportFragmentManager()
                .findFragmentById(R.id.map);
        mapFragment.getMapAsync(this);

        binding.city.setOnClickListener(this::switchView);
        binding.univ.setOnClickListener(this::switchView);
        binding.cs.setOnClickListener(this::switchView);
        binding.location.setOnClickListener(this::getLocation);

        binding.uninstall.setOnClickListener(v -> {
        Intent intent = new Intent(Intent.ACTION_DELETE);
        intent.setData(Uri.parse("package:" + getPackageName()));
        startActivity(intent);
        });

        LoaderManager.getInstance(this).initLoader(1, null, this);

        savedMapType = getPreferences(MODE_PRIVATE).getInt("MAP_TYPE", GoogleMap.MAP_TYPE_NORMAL);
        float lat = getPreferences(MODE_PRIVATE).getFloat("LAT", 37.335371f);
        float lng = getPreferences(MODE_PRIVATE).getFloat("LNG", -121.881050f);
        savedZoom = getPreferences(MODE_PRIVATE).getFloat("ZOOM", 14f);
        savedCameraPosition = new LatLng(lat, lng);

    }

    @Override
    public void onMapReady(GoogleMap googleMap) {
        mMap = googleMap;
        mMap.setOnMapClickListener(this::addMarker);
        mMap.setOnMapLongClickListener(latLng -> clearAll());

        LoaderManager.getInstance(this).restartLoader(1, null, this);

        mMap.setMapType(savedMapType);
        mMap.moveCamera(CameraUpdateFactory.newLatLngZoom(savedCameraPosition, savedZoom));

    }
    public void switchView(View view) {
        CameraUpdate update;
        if (view.getId() == R.id.city) {
            mMap.setMapType(GoogleMap.MAP_TYPE_SATELLITE);
            update = CameraUpdateFactory.newLatLngZoom(LOCATION_UNIV, 10f);
        } else if (view.getId() == R.id.univ) {
            mMap.setMapType(GoogleMap.MAP_TYPE_NORMAL);
            update = CameraUpdateFactory.newLatLngZoom(LOCATION_UNIV, 14f);
        } else {
            mMap.setMapType(GoogleMap.MAP_TYPE_TERRAIN);
            update = CameraUpdateFactory.newLatLngZoom(LOCATION_CS, 18f);
        }
        mMap.animateCamera(update);
    }

    public void getLocation(View view) {
        GPSTracker tracker = new GPSTracker(this);
        tracker.getLocation();
    }

    private void addMarker(LatLng latLng) {
        mMap.addMarker(new MarkerOptions().position(latLng).title("Saved Location"));

        float zoom = mMap.getCameraPosition().zoom;

        executor.execute(() -> {
            ContentValues values = new ContentValues();
            values.put(LocationsDB.LAT, latLng.latitude);
            values.put(LocationsDB.LONG, latLng.longitude);
            values.put(LocationsDB.ZOOM, zoom);
            getContentResolver().insert(LocationsProvider.CONTENT_URI, values);
        });
    }

    private void clearAll() {
        mMap.clear();
        executor.execute(() -> getContentResolver().delete(LocationsProvider.CONTENT_URI, null, null));
    }

    @NonNull
    @Override
    public Loader<Cursor> onCreateLoader(int id, Bundle args) {
        return new CursorLoader(this, LocationsProvider.CONTENT_URI, null, null, null, null);
    }

    @Override
    public void onLoadFinished(@NonNull Loader<Cursor> loader, Cursor cursor) {
        if (mMap == null || cursor == null) return;

        while (cursor.moveToNext()) {
            double lat = cursor.getDouble(cursor.getColumnIndexOrThrow(LocationsDB.LAT));
            double lon = cursor.getDouble(cursor.getColumnIndexOrThrow(LocationsDB.LONG));
            mMap.addMarker(new MarkerOptions().position(new LatLng(lat, lon)).title("Saved Marker"));
        }
    }

    @Override
    public void onLoaderReset(@NonNull Loader<Cursor> loader) {}

    @Override
    protected void onPause() {
        super.onPause();
        if (mMap != null) {
            savedMapType = mMap.getMapType();
            savedCameraPosition = mMap.getCameraPosition().target;
            savedZoom = mMap.getCameraPosition().zoom;

            getPreferences(MODE_PRIVATE).edit()
                    .putInt("MAP_TYPE", savedMapType)
                    .putFloat("LAT", (float) savedCameraPosition.latitude)
                    .putFloat("LNG", (float) savedCameraPosition.longitude)
                    .putFloat("ZOOM", savedZoom)
                    .apply();
        }
    }

}
