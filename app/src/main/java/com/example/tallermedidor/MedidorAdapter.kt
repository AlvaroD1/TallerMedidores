package com.example.tallermedidor

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import java.util.Locale

/**
 * Adaptador que muestra cada medidor guardado en SQLite como una tarjeta.
 */
class MedidorAdapter(private val medidores: List<Medidor>) :
    RecyclerView.Adapter<MedidorAdapter.MedidorViewHolder>() {

    class MedidorViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val tvPosicion: TextView = view.findViewById(R.id.tvPosicion)
        val tvCodigo: TextView = view.findViewById(R.id.tvCodigo)
        val tvFecha: TextView = view.findViewById(R.id.tvFecha)
        val tvNumero: TextView = view.findViewById(R.id.tvNumero)
        val tvBarrio: TextView = view.findViewById(R.id.tvBarrio)
        val tvCoordenadas: TextView = view.findViewById(R.id.tvCoordenadas)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): MedidorViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_medidor, parent, false)
        return MedidorViewHolder(view)
    }

    override fun onBindViewHolder(holder: MedidorViewHolder, position: Int) {
        val m = medidores[position]
        val ctx = holder.itemView.context

        holder.tvPosicion.text = String.format(Locale.getDefault(), "%d", m.id)
        holder.tvCodigo.text = m.codigo
        holder.tvFecha.text = m.fecha
        holder.tvNumero.text = ctx.getString(R.string.item_numero, m.numero)
        holder.tvBarrio.text = ctx.getString(R.string.item_barrio, m.barrio)
        holder.tvCoordenadas.text = ctx.getString(
            R.string.item_coordenadas,
            String.format(Locale.US, "%.6f", m.latitud),
            String.format(Locale.US, "%.6f", m.longitud)
        )
    }

    override fun getItemCount(): Int = medidores.size
}
