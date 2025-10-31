package com.example.homework_25

import android.annotation.SuppressLint
import android.location.Location
import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.google.android.gms.location.*
import com.google.android.gms.maps.CameraUpdateFactory
import com.google.android.gms.maps.GoogleMap
import com.google.android.gms.maps.OnMapReadyCallback
import com.google.android.gms.maps.SupportMapFragment
import com.google.android.gms.maps.model.LatLng
import com.google.android.gms.maps.model.MarkerOptions
import com.karumi.dexter.Dexter
import com.karumi.dexter.PermissionToken
import com.karumi.dexter.listener.PermissionDeniedResponse
import com.karumi.dexter.listener.PermissionGrantedResponse
import com.karumi.dexter.listener.PermissionRequest
import com.karumi.dexter.listener.single.PermissionListener

class MapsActivity : AppCompatActivity(), OnMapReadyCallback {

    private lateinit var mMap: GoogleMap
    private lateinit var fusedLocationClient: FusedLocationProviderClient
    private lateinit var locationRequest: LocationRequest
    private lateinit var locationCallback: LocationCallback

    private var currentLocation: Location? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_maps)

        // Инициализация карты
        val mapFragment = supportFragmentManager
            .findFragmentById(R.id.map) as SupportMapFragment
        mapFragment.getMapAsync(this)

        // Инициализация location services
        fusedLocationClient = LocationServices.getFusedLocationProviderClient(this)

        setupLocationUpdates()
        requestLocationPermission()
    }

    override fun onMapReady(googleMap: GoogleMap) {
        mMap = googleMap
        mMap.uiSettings.isZoomControlsEnabled = true
        mMap.uiSettings.isMyLocationButtonEnabled = true
        mMap.uiSettings.isCompassEnabled = true

        // Если уже есть местоположение, показываем его
        currentLocation?.let {
            showCurrentLocation(it)
        }
    }

    private fun setupLocationUpdates() {
        locationRequest = LocationRequest.create().apply {
            interval = 10000  // 10 seconds
            fastestInterval = 5000  // 5 seconds
            priority = LocationRequest.PRIORITY_HIGH_ACCURACY
        }

        locationCallback = object : LocationCallback() {
            override fun onLocationResult(locationResult: LocationResult) {
                locationResult.lastLocation?.let { location ->
                    currentLocation = location
                    showCurrentLocation(location)
                }
            }
        }
    }

    @SuppressLint("MissingPermission")
    private fun startLocationUpdates() {
        fusedLocationClient.requestLocationUpdates(
            locationRequest,
            locationCallback,
            null
        )
    }

    private fun stopLocationUpdates() {
        fusedLocationClient.removeLocationUpdates(locationCallback)
    }

    private fun requestLocationPermission() {
        Dexter.withContext(this)
            .withPermission(android.Manifest.permission.ACCESS_FINE_LOCATION)
            .withListener(object : PermissionListener {
                @SuppressLint("MissingPermission")
                override fun onPermissionGranted(response: PermissionGrantedResponse) {
                    Toast.makeText(this@MapsActivity, "Location permission granted!", Toast.LENGTH_SHORT).show()

                    // Получаем текущее местоположение
                    fusedLocationClient.lastLocation
                        .addOnSuccessListener { location ->
                            location?.let {
                                currentLocation = it
                                showCurrentLocation(it)
                                startLocationUpdates()
                            } ?: run {
                                Toast.makeText(this@MapsActivity, "Unable to get location", Toast.LENGTH_SHORT).show()
                            }
                        }
                }

                override fun onPermissionDenied(response: PermissionDeniedResponse) {
                    Toast.makeText(this@MapsActivity, "Location permission denied! App needs location to show your position on map.", Toast.LENGTH_LONG).show()
                    // Показываем карту без местоположения
                    showDefaultMap()
                }

                override fun onPermissionRationaleShouldBeShown(
                    permission: PermissionRequest,
                    token: PermissionToken
                ) {
                    token.continuePermissionRequest()
                }
            }).check()
    }

    @SuppressLint("MissingPermission")
    private fun showCurrentLocation(location: Location) {
        val currentLatLng = LatLng(location.latitude, location.longitude)

        // Очищаем предыдущие маркеры
        mMap.clear()

        // Добавляем маркер текущего местоположения
        mMap.addMarker(
            MarkerOptions()
                .position(currentLatLng)
                .title("You are here!")
                .snippet("Lat: ${"%.6f".format(location.latitude)}, Lng: ${"%.6f".format(location.longitude)}")
        )

        // Перемещаем камеру к текущему местоположению
        mMap.animateCamera(CameraUpdateFactory.newLatLngZoom(currentLatLng, 15f))

        // Включаем кнопку "Мое местоположение"
        mMap.isMyLocationEnabled = true

        Toast.makeText(this, "Location updated!", Toast.LENGTH_SHORT).show()
    }

    private fun showDefaultMap() {
        // Показываем карту по умолчанию (например, Нью-Йорк)
        val defaultLocation = LatLng(40.7128, -74.0060)
        mMap.addMarker(
            MarkerOptions()
                .position(defaultLocation)
                .title("New York")
                .snippet("Default location - enable permissions to see your location")
        )
        mMap.moveCamera(CameraUpdateFactory.newLatLngZoom(defaultLocation, 10f))
    }

    override fun onResume() {
        super.onResume()
        if (::mMap.isInitialized) {
            startLocationUpdates()
        }
    }

    override fun onPause() {
        super.onPause()
        stopLocationUpdates()
    }
}