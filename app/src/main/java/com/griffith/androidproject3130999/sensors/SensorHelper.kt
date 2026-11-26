//Radu Lupu 3130999

package com.griffith.androidproject3130999.sensors

import android.content.Context
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import com.griffith.androidproject3130999.data.AppRepository
import kotlin.math.sqrt


//helper class for Light sensor, shake/acceleration detector and temperature
class SensorHelper(context:Context) : SensorEventListener{

    private val sensorManager =context.getSystemService(Context.SENSOR_SERVICE) as? SensorManager

    //Light sensor
    private val lightSensor = sensorManager?.getDefaultSensor(Sensor.TYPE_LIGHT)

    // Accelerometer sensor
    private val accelerometer = sensorManager?.getDefaultSensor(Sensor.TYPE_ACCELEROMETER)

    // Temperature sensor
    private val tempSensor = sensorManager?.getDefaultSensor(Sensor.TYPE_AMBIENT_TEMPERATURE)

    // Shake detection
    private var lastShakeTime: Long = 0
    private val shakeThreshold = 12.5f

    // Register listeners for hardware sensors
    fun startListening(){
        lightSensor?.let { sensor -> sensorManager?.registerListener(this, sensor, SensorManager.SENSOR_DELAY_NORMAL) }
        accelerometer?.let { sensor -> sensorManager?.registerListener(this, sensor, SensorManager.SENSOR_DELAY_NORMAL) }
        tempSensor?.let { sensor -> sensorManager?.registerListener(this, sensor, SensorManager.SENSOR_DELAY_NORMAL) }
    }

    // not listening to sensors to save battery when off (not in use)
    fun stopListening(){ sensorManager?.unregisterListener(this)  }

    override fun onSensorChanged(event:SensorEvent?){

        if (event == null) return

        when (event.sensor.type) {
            Sensor.TYPE_LIGHT ->{

                //Readin ambient light level
                val lux= event.values[0]
                AppRepository.updateLightSensor(lux)

            }

            Sensor.TYPE_AMBIENT_TEMPERATURE -> {
                // Reading temperature
                val temp = event.values[0]
                AppRepository.updateTemperatureSensor(temp)
            }

            Sensor.TYPE_ACCELEROMETER -> {
                // Reading acceleration in all directions
                val x = event.values[0]
                val y = event.values[1]
                val z = event.values[2]

                // Calculating acceleration
                val acceleration= sqrt((x*x + y*y + z*z ).toDouble()).toFloat() - SensorManager.GRAVITY_EARTH

                val currentTime = System.currentTimeMillis()

                if(acceleration >shakeThreshold && (currentTime - lastShakeTime >1000)){

                    lastShakeTime = currentTime
                    AppRepository.onPhoneShakeDetected()


                }
            }

        }

    }

    override fun onAccuracyChanged(sensor:Sensor?, accuracy:Int) {
        // to make sure the sensor is working correclty

    }
}
