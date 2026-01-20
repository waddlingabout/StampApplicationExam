package se.waddlingabout.stamps.ui.util

import android.Manifest
import android.annotation.SuppressLint
import android.content.Context
import android.content.pm.PackageManager
import androidx.core.app.ActivityCompat
import com.google.android.gms.location.LocationServices
import com.google.android.gms.location.Priority
import com.google.android.gms.tasks.CancellationTokenSource

/**
 * A class that retrieves location from the user. Assuming we have permissions
 */
class LocationGetter(private val context: Context) {

    @SuppressLint("MissingPermission")
    fun getCurrentLocation(
        onSuccess: (Pair<Double, Double>) -> Unit
    ) {

        // Accuracy, we only need high for this application
        val accuracy = Priority.PRIORITY_HIGH_ACCURACY

        val fusedLocationClient = LocationServices.getFusedLocationProviderClient(context)

        // If we have permission we do this
        if (areLocationPermissionsGranted()) {
            // Try to get the current location with the specified accuracy
            fusedLocationClient.getCurrentLocation(
                accuracy,
                CancellationTokenSource().token
            ).addOnSuccessListener { location ->
                // If we got the location we can use it in the lambda
                location?.let {
                    onSuccess(Pair(it.latitude, it.longitude))
                }
                    // Otherwise we crash
                    ?: throw Exception("Location is null.")
            }.addOnFailureListener { exception ->
                throw exception
            }
        } else {
            // If we don't have permission something is wrong
            // When something wrong we crash
            throw Exception(Exception("Location permission not granted."))
        }
    }

    // Hellish formatting but its just returning (x == a && y == b)
    private fun areLocationPermissionsGranted(): Boolean {
        return (ActivityCompat.checkSelfPermission(context, Manifest.permission.ACCESS_FINE_LOCATION)
                ==
                PackageManager.PERMISSION_GRANTED
                &&
                ActivityCompat.checkSelfPermission(context, Manifest.permission.ACCESS_COARSE_LOCATION)
                ==
                PackageManager.PERMISSION_GRANTED)
    }
}