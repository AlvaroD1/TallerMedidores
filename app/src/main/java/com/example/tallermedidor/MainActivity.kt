package com.example.tallermedidor

import android.Manifest
import android.annotation.SuppressLint
import android.content.Intent
import android.content.pm.PackageManager
import android.location.Location
import android.location.LocationListener
import android.location.LocationManager
import android.graphics.Color
import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast
import androidx.activity.SystemBarStyle
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class MainActivity : AppCompatActivity() {

    private lateinit var etCodigo: EditText
    private lateinit var etNumero: EditText
    private lateinit var etBarrio: EditText
    private lateinit var etLatitud: EditText
    private lateinit var etLongitud: EditText
    private lateinit var tvEstadoGps: TextView

    private lateinit var db: MedidorDbHelper
    private lateinit var locationManager: LocationManager

    /** Última ubicación obtenida del GPS / red. */
    private var ubicacionActual: Location? = null

    /** Recibe las actualizaciones de ubicación y llena los campos automáticamente. */
    private val locationListener = LocationListener { location -> mostrarUbicacion(location) }

    /** Solicitud de permisos de ubicación en tiempo de ejecución. */
    private val permisosLauncher = registerForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { resultado ->
        if (resultado.values.any { it }) {
            iniciarUbicacion()
        } else {
            tvEstadoGps.text = getString(R.string.gps_sin_permiso)
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // Barra de estado transparente con íconos claros sobre el encabezado azul.
        enableEdgeToEdge(statusBarStyle = SystemBarStyle.dark(Color.TRANSPARENT))
        setContentView(R.layout.activity_main)
        val header = findViewById<View>(R.id.header)
        val headerPaddingTop = header.paddingTop
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val bars = insets.getInsets(WindowInsetsCompat.Type.systemBars() or WindowInsetsCompat.Type.ime())
            v.setPadding(bars.left, 0, bars.right, bars.bottom)
            header.setPadding(header.paddingLeft, headerPaddingTop + bars.top, header.paddingRight, header.paddingBottom)
            insets
        }

        db = MedidorDbHelper(this)
        locationManager = getSystemService(LOCATION_SERVICE) as LocationManager

        etCodigo = findViewById(R.id.etCodigo)
        etNumero = findViewById(R.id.etNumero)
        etBarrio = findViewById(R.id.etBarrio)
        etLatitud = findViewById(R.id.etLatitud)
        etLongitud = findViewById(R.id.etLongitud)
        tvEstadoGps = findViewById(R.id.tvEstadoGps)

        findViewById<Button>(R.id.btnGuardar).setOnClickListener { guardar() }
        findViewById<Button>(R.id.btnVerDetalle).setOnClickListener {
            startActivity(Intent(this, DetalleActivity::class.java))
        }
    }

    override fun onResume() {
        super.onResume()
        if (tienePermisoUbicacion()) {
            iniciarUbicacion()
        } else {
            permisosLauncher.launch(
                arrayOf(
                    Manifest.permission.ACCESS_FINE_LOCATION,
                    Manifest.permission.ACCESS_COARSE_LOCATION
                )
            )
        }
    }

    override fun onPause() {
        super.onPause()
        // Detenemos el GPS cuando la pantalla no está visible para ahorrar batería.
        locationManager.removeUpdates(locationListener)
    }

    override fun onDestroy() {
        db.close()
        super.onDestroy()
    }

    // ---------------------------------------------------------------- Ubicación

    private fun tienePermisoUbicacion(): Boolean =
        ContextCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION) ==
                PackageManager.PERMISSION_GRANTED ||
                ContextCompat.checkSelfPermission(this, Manifest.permission.ACCESS_COARSE_LOCATION) ==
                PackageManager.PERMISSION_GRANTED

    @SuppressLint("MissingPermission") // se verifica con tienePermisoUbicacion()
    private fun iniciarUbicacion() {
        if (!tienePermisoUbicacion()) return

        val proveedores = listOf(LocationManager.GPS_PROVIDER, LocationManager.NETWORK_PROVIDER)
            .filter { locationManager.isProviderEnabled(it) }

        if (proveedores.isEmpty()) {
            tvEstadoGps.text = getString(R.string.gps_desactivado)
            return
        }

        // 1) Mostrar de inmediato la última ubicación conocida (si existe).
        proveedores
            .mapNotNull { locationManager.getLastKnownLocation(it) }
            .maxByOrNull { it.time }
            ?.let { mostrarUbicacion(it) }

        // 2) Escuchar actualizaciones para mantener los valores al día.
        proveedores.forEach { proveedor ->
            locationManager.requestLocationUpdates(proveedor, 2000L, 1f, locationListener)
        }
        if (ubicacionActual == null) tvEstadoGps.text = getString(R.string.gps_buscando)
    }

    private fun mostrarUbicacion(location: Location) {
        ubicacionActual = location
        etLatitud.setText(String.format(Locale.US, "%.6f", location.latitude))
        etLongitud.setText(String.format(Locale.US, "%.6f", location.longitude))
        tvEstadoGps.text = getString(R.string.gps_ok)
    }

    // ---------------------------------------------------------------- Guardar

    private fun guardar() {
        val codigo = etCodigo.text.toString().trim()
        val numero = etNumero.text.toString().trim()
        val barrio = etBarrio.text.toString().trim()

        when {
            codigo.isEmpty() -> { etCodigo.error = getString(R.string.error_obligatorio); etCodigo.requestFocus(); return }
            numero.isEmpty() -> { etNumero.error = getString(R.string.error_obligatorio); etNumero.requestFocus(); return }
            barrio.isEmpty() -> { etBarrio.error = getString(R.string.error_obligatorio); etBarrio.requestFocus(); return }
        }

        val ubicacion = ubicacionActual
        if (ubicacion == null) {
            Toast.makeText(this, R.string.error_sin_ubicacion, Toast.LENGTH_LONG).show()
            return
        }

        val fecha = SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault()).format(Date())

        val id = db.insertar(
            Medidor(
                codigo = codigo,
                numero = numero,
                barrio = barrio,
                latitud = ubicacion.latitude,
                longitud = ubicacion.longitude,
                fecha = fecha
            )
        )

        if (id != -1L) {
            Toast.makeText(this, getString(R.string.guardado_ok, id), Toast.LENGTH_SHORT).show()
            limpiarFormulario()
        } else {
            Toast.makeText(this, R.string.error_guardar, Toast.LENGTH_LONG).show()
        }
    }

    private fun limpiarFormulario() {
        etCodigo.text.clear()
        etNumero.text.clear()
        etBarrio.text.clear()
        etCodigo.requestFocus()
        // Latitud y longitud se mantienen: siguen actualizándose solas.
    }
}
