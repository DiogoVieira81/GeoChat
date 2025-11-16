package pt.ipp.estg.chatgrupo5.ui.components.maps

import android.annotation.SuppressLint
import android.graphics.drawable.Drawable
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import androidx.core.graphics.drawable.toBitmap
import com.google.android.gms.location.*
import com.mapbox.geojson.Point
import com.mapbox.maps.MapView
import com.mapbox.maps.MapboxExperimental
import com.mapbox.maps.Style
import com.mapbox.maps.extension.compose.MapboxMap
import com.mapbox.maps.extension.compose.animation.viewport.rememberMapViewportState
import com.mapbox.maps.extension.compose.annotation.Marker
import com.mapbox.maps.extension.compose.rememberMapState
import com.mapbox.maps.plugin.LocationPuck
import com.mapbox.maps.plugin.annotation.annotations
import com.mapbox.maps.plugin.annotation.generated.createPointAnnotationManager
import com.mapbox.maps.plugin.gestures.generated.GesturesSettings
import com.mapbox.maps.plugin.locationcomponent.location
import pt.ipp.estg.chatgrupo5.R
import pt.ipp.estg.chatgrupo5.database.Place

@Composable
@SuppressLint("MissingPermission")
@OptIn(MapboxExperimental::class)
fun MapBoxComponent(modifier: Modifier = Modifier) {
    val ctx = LocalContext.current
    val locationLat = remember { mutableStateOf(0.0) }
    val locationLng = remember { mutableStateOf(0.0) }

    val mapState = rememberMapState {
        gesturesSettings = GesturesSettings {
            doubleTapToZoomInEnabled = false
            quickZoomEnabled = false
            doubleTouchToZoomOutEnabled = false
            pinchToZoomEnabled = false
        }
    }

    DisposableEffect(Unit){
        val fusedLocationClient = LocationServices.getFusedLocationProviderClient(ctx)

        fusedLocationClient.lastLocation.addOnSuccessListener { location ->
            location?.let { validLocation ->
                locationLat.value = validLocation.latitude
                locationLng.value = validLocation.longitude
            }
        }.addOnFailureListener{
            locationLat.value = 0.0
            locationLng.value = 0.0
        }

        val locationRequest = LocationRequest.Builder(
            Priority.PRIORITY_HIGH_ACCURACY,
            10000,
        ).setMinUpdateIntervalMillis(30000).build();

        val locationCallback = object  : LocationCallback() {
            override fun onLocationResult(locations: LocationResult) {
                for(location in locations.locations){
                    locationLat.value = location.latitude
                    locationLng.value = location.longitude
                }
            }
        }
        fusedLocationClient.requestLocationUpdates(locationRequest, locationCallback,null)
        onDispose {  fusedLocationClient.removeLocationUpdates(locationCallback)  }
    }

////    1. ligar ao PlaceRepository
////    2. chamar o metodo que devolve os places na latitude e longitude atual (locationLng, locationLat)
////    3. adicionar os marcadores ao mapa

    if (locationLng.value == 0.0) {
        CircularProgressIndicator()
    } else
    {
        MapboxMap(
            mapViewportState = rememberMapViewportState {
                setCameraOptions{
                    zoom(16.0)
                    pitch(0.0)
                    center(Point.fromLngLat(locationLng.value,locationLat.value))
                    bearing(0.0)
                    build()
                }
            },
            mapState = mapState
        ) {
//            precisa de repetir a criacao do marker para cada Place
            Marker(
                text = "Nome do place",
                point = Point.fromLngLat(locationLng.value,locationLat.value)
            )
        }
    }
}

//package pt.ipp.estg.chatgrupo5.ui.components.maps
//
//import android.annotation.SuppressLint
//import androidx.compose.material3.CircularProgressIndicator
//import androidx.compose.runtime.Composable
//import androidx.compose.runtime.DisposableEffect
//import androidx.compose.runtime.mutableStateOf
//import androidx.compose.runtime.remember
//import androidx.compose.ui.Modifier
//import androidx.compose.ui.platform.LocalContext
//import com.google.android.gms.location.*
//import com.mapbox.geojson.Point
//import com.mapbox.maps.MapboxExperimental
//import com.mapbox.maps.extension.compose.MapboxMap
//import com.mapbox.maps.extension.compose.animation.viewport.rememberMapViewportState
//import com.mapbox.maps.extension.compose.annotation.Marker
//import com.mapbox.maps.extension.compose.rememberMapState
//import com.mapbox.maps.plugin.gestures.generated.GesturesSettings
//import pt.ipp.estg.chatgrupo5.database.Place
//
//@Composable
//@SuppressLint("MissingPermission")
//@OptIn(MapboxExperimental::class)
//// 1. MODIFICAÇÃO: Adicionar a lista de locais como parâmetro
//fun MapBoxComponent(
//    modifier: Modifier = Modifier,
//    places: List<Place>
//) {
//    val ctx = LocalContext.current
//    val locationLat = remember { mutableStateOf(0.0) }
//    val locationLng = remember { mutableStateOf(0.0) }
//
//    val mapState = rememberMapState {
//        gesturesSettings = GesturesSettings {
//            doubleTapToZoomInEnabled = false
//            quickZoomEnabled = false
//            doubleTouchToZoomOutEnabled = false
//            pinchToZoomEnabled = false
//        }
//    }
//
//    DisposableEffect(Unit){
//        val fusedLocationClient = LocationServices.getFusedLocationProviderClient(ctx)
//        fusedLocationClient.lastLocation.addOnSuccessListener {
//            locationLat.value = it.latitude
//            locationLng.value = it.longitude
//        }.addOnFailureListener{
//            locationLat.value = 0.0
//            locationLng.value = 0.0
//        }
//
//        val locationRequest = LocationRequest.Builder(
//            Priority.PRIORITY_HIGH_ACCURACY,
//            10000,
//        ).setMinUpdateIntervalMillis(30000).build();
//
//        val locationCallback = object  : LocationCallback() {
//            override fun onLocationResult(locations: LocationResult) {
//                for(location in locations.locations){
//                    locationLat.value = location.latitude
//                    locationLng.value = location.longitude
//                }
//            }
//        }
//        fusedLocationClient.requestLocationUpdates(locationRequest, locationCallback,null)
//        onDispose {  fusedLocationClient.removeLocationUpdates(locationCallback)  }
//    }
//
//    if (locationLng.value == 0.0) {
//        CircularProgressIndicator()
//    } else
//    {
//        MapboxMap(
//            mapViewportState = rememberMapViewportState {
//                setCameraOptions{
//                    zoom(16.0)
//                    pitch(0.0)
//                    center(Point.fromLngLat(locationLng.value,locationLat.value))
//                    bearing(0.0)
//                    build()
//                }
//            },
//            mapState = mapState
//        ) {
//            // 2. MODIFICAÇÃO: Iterar sobre a lista de locais e criar um Marker para cada um
//            places.forEach { place ->
//                Marker(
//                    text = place.name,
//                    point = Point.fromLngLat(place.longitude, place.latitude) // Cuidado: Longitude primeiro!
//                )
//            }
//        }
//    }
//}
