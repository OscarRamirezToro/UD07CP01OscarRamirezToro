package com.example.ud07cp01oscarramireztoro.adapter

import android.view.ContextMenu
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.example.ud07cp01oscarramireztoro.databinding.ItemPeliculaBinding
import com.example.ud07cp01oscarramireztoro.model.Pelicula

class PeliculaAdapter(
    private var listaPeliculas: MutableList<Pelicula>,
    private val onClickListener: (Pelicula) -> Unit
) : RecyclerView.Adapter<PeliculaAdapter.PeliculaViewHolder>() {

    var posicionSeleccionada: Int = -1
        private set

    inner class PeliculaViewHolder(val binding: ItemPeliculaBinding) :
        RecyclerView.ViewHolder(binding.getRoot()), View.OnCreateContextMenuListener {

        init {
            binding.getRoot().setOnCreateContextMenuListener(this)
        }

        fun bind(pelicula: Pelicula) {
            binding.tvTitulo.text = pelicula.titulo
            binding.ivPoster.setImageResource(pelicula.imagen)

            binding.getRoot().setOnClickListener {
                onClickListener(pelicula)
            }

            binding.getRoot().setOnLongClickListener {
                posicionSeleccionada = bindingAdapterPosition
                false // Devuelve false para que se abra el ContextMenu
            }
        }

        override fun onCreateContextMenu(
            menu: ContextMenu?,
            v: View?,
            menuInfo: ContextMenu.ContextMenuInfo?
        ) {
            val pos = bindingAdapterPosition
            if (pos != RecyclerView.NO_POSITION) {
                posicionSeleccionada = pos
                menu?.setHeaderTitle(listaPeliculas[pos].titulo)
                menu?.add(0, ID_ELIMINAR, 0, "Eliminar")
                menu?.add(0, ID_EDITAR, 1, "Editar")
            }
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): PeliculaViewHolder {
        val binding = ItemPeliculaBinding.inflate(
            LayoutInflater.from(parent.context), parent, false
        )
        return PeliculaViewHolder(binding)
    }

    override fun onBindViewHolder(holder: PeliculaViewHolder, position: Int) {
        holder.bind(listaPeliculas[position])
    }

    override fun getItemCount(): Int = listaPeliculas.size

    companion object {
        const val ID_ELIMINAR = 101
        const val ID_EDITAR = 102
    }
}
