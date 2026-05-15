package com.example.sahyadrialert

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.os.Bundle
import android.provider.MediaStore
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import androidx.core.app.ActivityCompat
import androidx.lifecycle.lifecycleScope
import com.google.android.gms.location.LocationServices
import com.google.android.gms.location.Priority
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await
import java.io.File

class ReportActivity : AppCompatActivity() {

    private lateinit var imagePreview: ImageView
    private lateinit var locationText: TextView
    private lateinit var spinnerAlert: Spinner

    private var latitude = 0.0
    private var longitude = 0.0
    private var imagePath = ""
    private var selectedType = ""
    private var capturedBitmap: Bitmap? = null

    private val CAMERA_REQUEST = 100

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_report)

        imagePreview = findViewById(R.id.imagePreview)
        locationText = findViewById(R.id.locationText)
        spinnerAlert = findViewById(R.id.spinnerAlert)

        val btnCamera: Button = findViewById(R.id.captureBtn)
        val btnLocation: Button = findViewById(R.id.locationBtn)
        val btnSubmit: Button = findViewById(R.id.btnSubmit)

        val db = AppDatabase.getDatabase(this)

        val types = arrayOf(
            "Forest Fire",
            "Landslide",
            "Illegal Tree Cutting",
            "Wildlife Sighting"
        )

        spinnerAlert.adapter =
            ArrayAdapter(this, android.R.layout.simple_spinner_dropdown_item, types)

        spinnerAlert.onItemSelectedListener =
            object : AdapterView.OnItemSelectedListener {
                override fun onItemSelected(
                    parent: AdapterView<*>,
                    view: android.view.View?,
                    position: Int,
                    id: Long
                ) {
                    selectedType = types[position]
                }

                override fun onNothingSelected(parent: AdapterView<*>) {
                    selectedType = ""
                }
            }

        btnCamera.setOnClickListener { openCamera() }
        btnLocation.setOnClickListener { getLocation() }
        btnSubmit.setOnClickListener { saveReport(db) }
    }

    // ---------------- CAMERA ----------------
    private fun openCamera() {
        if (ActivityCompat.checkSelfPermission(
                this,
                Manifest.permission.CAMERA
            ) != PackageManager.PERMISSION_GRANTED
        ) {
            ActivityCompat.requestPermissions(
                this,
                arrayOf(Manifest.permission.CAMERA),
                101
            )
            return
        }

        val intent = Intent(MediaStore.ACTION_IMAGE_CAPTURE)
        startActivityForResult(intent, CAMERA_REQUEST)
    }

    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)

        if (requestCode == CAMERA_REQUEST && resultCode == RESULT_OK) {

            val bitmap = data?.extras?.get("data") as? Bitmap ?: return

            capturedBitmap = bitmap
            imagePreview.setImageBitmap(bitmap)

            val file = File(cacheDir, "report_${System.currentTimeMillis()}.jpg")

            file.outputStream().use {
                bitmap.compress(Bitmap.CompressFormat.JPEG, 100, it)
            }

            imagePath = file.absolutePath
        }
    }

    // ---------------- LOCATION ----------------
    private fun getLocation() {

        val client = LocationServices.getFusedLocationProviderClient(this)

        if (ActivityCompat.checkSelfPermission(
                this,
                Manifest.permission.ACCESS_FINE_LOCATION
            ) != PackageManager.PERMISSION_GRANTED
        ) {
            ActivityCompat.requestPermissions(
                this,
                arrayOf(Manifest.permission.ACCESS_FINE_LOCATION),
                200
            )
            return
        }

        client.getCurrentLocation(Priority.PRIORITY_HIGH_ACCURACY, null)
            .addOnSuccessListener { location ->

                if (location != null) {
                    latitude = location.latitude
                    longitude = location.longitude

                    locationText.text = "Lat: $latitude\nLng: $longitude"
                } else {
                    Toast.makeText(this, "Enable GPS and try again", Toast.LENGTH_SHORT).show()
                }
            }
    }

    // ---------------- SAVE REPORT ----------------
    private fun saveReport(db: AppDatabase) {

        if (selectedType.isEmpty()) {
            Toast.makeText(this, "Select alert type", Toast.LENGTH_SHORT).show()
            return
        }

        if (capturedBitmap == null) {
            Toast.makeText(this, "Capture photo first", Toast.LENGTH_SHORT).show()
            return
        }

        if (imagePath.isEmpty()) {
            Toast.makeText(this, "Image not saved properly", Toast.LENGTH_SHORT).show()
            return
        }

        if (latitude == 0.0 && longitude == 0.0) {
            Toast.makeText(this, "Get location first", Toast.LENGTH_SHORT).show()
            return
        }

        val alert = Alert(
            type = selectedType,
            description = "User Report",
            imagePath = imagePath,
            latitude = latitude,
            longitude = longitude,
            status = "Reported",
            isSynced = false,
            timestamp = System.currentTimeMillis()
        )

        lifecycleScope.launch {

            // Save locally (Room)
            db.alertDao().insert(alert)

            // Save to Firebase
            try {
                val firestore = FirebaseFirestore.getInstance()

                val alertMap = hashMapOf(
                    "type" to selectedType,
                    "description" to "User Report",
                    "latitude" to latitude,
                    "longitude" to longitude,
                    "imageName" to File(imagePath).name,
                    "status" to "Reported",
                    "timestamp" to System.currentTimeMillis()
                )

                firestore.collection("alerts")
                    .add(alertMap)
                    .await()

            } catch (e: Exception) {
                e.printStackTrace()
            }

            Toast.makeText(
                this@ReportActivity,
                "Report submitted successfully 🌿",
                Toast.LENGTH_LONG
            ).show()

            finish()
        }
    }

    // ---------------- PERMISSIONS ----------------
    override fun onRequestPermissionsResult(
        requestCode: Int,
        permissions: Array<String>,
        grantResults: IntArray
    ) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)

        if (requestCode == 101 &&
            grantResults.isNotEmpty() &&
            grantResults[0] == PackageManager.PERMISSION_GRANTED
        ) {
            openCamera()
        }

        if (requestCode == 200 &&
            grantResults.isNotEmpty() &&
            grantResults[0] == PackageManager.PERMISSION_GRANTED
        ) {
            getLocation()
        }
    }
}