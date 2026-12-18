package com.example.tallermedidor

import android.graphics.Color
import android.os.Bundle
import android.view.View
import android.widget.ImageButton
import android.widget.TextView
import androidx.activity.SystemBarStyle
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView

/**
 * Segunda pantalla: muestra el detalle de todos los medidores guardados en SQLite.
 */
class DetalleActivity : AppCompatActivity() {

    private lateinit var db: MedidorDbHelper
    private lateinit var rvMedidores: RecyclerView
    private lateinit var tvVacio: TextView
    private lateinit var tvTotal: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // Barra de estado transparente con íconos claros sobre el encabezado azul.
        enableEdgeToEdge(statusBarStyle = SystemBarStyle.dark(Color.TRANSPARENT))
        setContentView(R.layout.activity_detalle)
        val header = findViewById<View>(R.id.header)
        val headerPaddingTop = header.paddingTop
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.detalle)) { v, insets ->
            val bars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(bars.left, 0, bars.right, bars.bottom)
            header.setPadding(header.paddingLeft, headerPaddingTop + bars.top, header.paddingRight, header.paddingBottom)
            insets
        }

        db = MedidorDbHelper(this)

        rvMedidores = findViewById(R.id.rvMedidores)
        tvVacio = findViewById(R.id.tvVacio)
        tvTotal = findViewById(R.id.tvTotal)

        rvMedidores.layoutManager = LinearLayoutManager(this)
        findViewById<ImageButton>(R.id.btnVolver).setOnClickListener { finish() }
    }

    override fun onResume() {
        super.onResume()
        cargarMedidores()
    }

    override fun onDestroy() {
        db.close()
        super.onDestroy()
    }

    /** Lee los registros desde SQLite y los muestra en la lista. */
    private fun cargarMedidores() {
        val lista = db.obtenerTodos()
        rvMedidores.adapter = MedidorAdapter(lista)

        tvTotal.text = resources.getQuantityString(R.plurals.total_registros, lista.size, lista.size)
        tvVacio.visibility = if (lista.isEmpty()) View.VISIBLE else View.GONE
        rvMedidores.visibility = if (lista.isEmpty()) View.GONE else View.VISIBLE
    }
}
