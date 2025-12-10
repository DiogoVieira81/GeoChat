package pt.ipp.estg.chatgrupo5.ui.components.maps

import android.annotation.SuppressLint
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import com.google.android.gms.location.LocationCallback
import com.google.android.gms.location.LocationRequest
import com.google.android.gms.location.LocationResult
import com.google.android.gms.location.LocationServices
import com.google.android.gms.location.Priority
import com.mapbox.geojson.Point
import com.mapbox.maps.MapboxExperimental
import com.mapbox.maps.extension.compose.MapboxMap
import com.mapbox.maps.extension.compose.animation.viewport.rememberMapViewportState
import com.mapbox.maps.extension.compose.annotation.Marker
import com.mapbox.maps.extension.compose.annotation.generated.PointAnnotation
import com.mapbox.maps.extension.compose.annotation.rememberIconImage
import com.mapbox.maps.extension.compose.rememberMapState
import com.mapbox.maps.plugin.gestures.generated.GesturesSettings
import pt.ipp.estg.chatgrupo5.R
import pt.ipp.estg.chatgrupo5.database.Place
import androidx.compose.ui.graphics.Color



@Composable
@SuppressLint("MissingPermission")
@OptIn(MapboxExperimental::class)
fun MapBoxComponent(
    modifier: Modifier = Modifier,
    places: List<Place>,
    onLocationChanged: (lat: Double, lng: Double) -> Unit,
    onPlaceClick: (place: Place) -> Unit
) {
    val ctx = LocalContext.current
    val locationLat = remember { mutableStateOf(0.0) }
    val locationLng = remember { mutableStateOf(0.0) }

    val mapState = rememberMapState {
        gesturesSettings = GesturesSettings {
            doubleTapToZoomInEnabled = false
            quickZoomEnabled = false
            doubleTouchToZoomOutEnabled = false
            pinchToZoomEnabled = true
        }
    }

    val image = rememberIconImage(resourceId = R.drawable.red_marker)
    val myLocationImage = rememberIconImage(
        resourceId = com.mapbox.maps.plugin.locationcomponent.R.drawable.mapbox_user_icon
    )

    DisposableEffect(Unit) {
        val fusedLocationClient = LocationServices.getFusedLocationProviderClient(ctx)

        fusedLocationClient.lastLocation.addOnSuccessListener { location ->
            location?.let { validLocation ->
                locationLat.value = validLocation.latitude
                locationLng.value = validLocation.longitude

                // avisa o componente pai que a localização mudou
                onLocationChanged(validLocation.latitude, validLocation.longitude)
            }
        }.addOnFailureListener {
            locationLat.value = 0.0
            locationLng.value = 0.0
        }

        val locationRequest = LocationRequest.Builder(
            Priority.PRIORITY_HIGH_ACCURACY,
            10000,
        ).setMinUpdateIntervalMillis(30000).build();

        val locationCallback = object : LocationCallback() {
            override fun onLocationResult(locations: LocationResult) {
                for (location in locations.locations) {
                    locationLat.value = location.latitude
                    locationLng.value = location.longitude

                    // avisa o componente pai que a localização mudou
                    onLocationChanged(location.latitude, location.longitude)
                }
            }
        }
        fusedLocationClient.requestLocationUpdates(locationRequest, locationCallback, null)
        onDispose { fusedLocationClient.removeLocationUpdates(locationCallback) }
    }

    if (locationLng.value == 0.0) {
        CircularProgressIndicator()
    } else {
        MapboxMap(
            mapViewportState = rememberMapViewportState {
                setCameraOptions {
                    zoom(16.0)
                    pitch(0.0)
                    center(Point.fromLngLat(locationLng.value, locationLat.value))
                    bearing(0.0)
                    build()
                }
            },
            mapState = mapState
        ) {
            // localização atual
            PointAnnotation(point = Point.fromLngLat(locationLng.value, locationLat.value)) {
                iconImage = myLocationImage
            }

            // places - marcador vermelho
            places.forEach { place ->
                // TODO: adicionar o place.name ao PointAnnotation
                PointAnnotation(point = Point.fromLngLat(place.longitude, place.latitude)) {
                    iconImage = image

                    textField = place.name
                    textColor = Color.Black
                    textHaloColor = Color.White
                    textHaloWidth = 1.0
                    textOffset = listOf(0.0, -2.0)

                    interactionsState.onClicked {
                        onPlaceClick(place)
                        true
                    }
                }
            }
        }
    }
}
