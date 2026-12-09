# Ultimate Sensor 1.0

An Android app that reads the sensors physically available on the device and displays live measurements.

## Build an APK
The GitHub Actions workflow in `.github/workflows/android.yml` builds a debug APK. Open the **Actions** tab, select **Build Android APK**, run the workflow, then download the `app-debug` artifact when the run finishes.

## Important limitations
The app can only report measurements from sensors actually present in the phone. A phone does not become a universal detector: its built-in magnetic sensor cannot reliably detect gold, buried metals, or gases. Those require dedicated external hardware. Accuracy depends on the phone, calibration, and surroundings.

## Included sensors
Accelerometer, gyroscope, magnetic field, light, proximity, pressure, relative humidity, ambient temperature, gravity, rotation vector, and step counter/detector when available.
