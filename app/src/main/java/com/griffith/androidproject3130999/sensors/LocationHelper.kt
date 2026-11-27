//Radu Lupu 3130999

package com.griffith.androidproject3130999.sensors

import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.sin
import kotlin.math.sqrt

//calculating distance in meters
object LocationHelper{

    //location in Dublin city center
    const val DUBLIN_CENTER_LAT = 53.3478
    const val DUBLIN_CENTER_LNG = -6.2597

    //calculates distance between two coordinates in meters (gps)
    fun calculateDistanceMeters(
        startLat: Double,
        startLng: Double,
        endLat: Double,
        endLng: Double
    ): Int{
        val earthRadiusMeters = 6371000.0

        val dLat = Math.toRadians(endLat - startLat)
        val dLng = Math.toRadians(endLng - startLng)

        val a = sin(dLat /2) * sin(dLat /2) + cos(Math.toRadians(startLat)) * cos(Math.toRadians(endLat)) * sin(dLng / 2) * sin(dLng /2)

        val c = 2 * atan2(sqrt(a), sqrt(1-a))

        return (earthRadiusMeters * c ).toInt()

    }

    // Formats distance in meters or kilometers
    fun formatDistance(meters: Int): String{
        return if (meters<1000){
            "${meters}m away"

        } else {
            val km = meters /1000.0
            String.format("%.1f km away", km)

        }
    }

}
