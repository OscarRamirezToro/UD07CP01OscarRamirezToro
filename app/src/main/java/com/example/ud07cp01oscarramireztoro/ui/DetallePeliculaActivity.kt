package com.example.ud07cp01oscarramireztoro.ui

import android.os.Build
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import com.example.ud07cp01oscarramireztoro.databinding.ActivityDetallePeliculaBinding
import com.example.ud07cp01oscarramireztoro.model.Pelicula

class DetallePeliculaActivity : AppCompatActivity() {

    private lateinit var binding: ActivityDetallePeliculaBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityDetallePeliculaBinding.inflate(layoutInflater)
        setContentView(binding.getRoot())

        val pelicula = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            intent.getSerializableExtra(MainActivity.EXTRA_PELICULA, Pelicula::class.java)
        } else {
            @Suppress("DEPRECATION")
            intent.getSerializableExtra(MainActivity.EXTRA_PELICULA) as? Pelicula
        }

        pelicula?.let {
            binding.tvDetalleTitulo.text = it.titulo
            binding.ivDetallePoster.setImageResource(it.imagen)
            binding.tvDetalleDescripcion.text = "Descripción: ${it.descripcion}"
            binding.tvDetalleAnho.text = "Año: ${it.anho}"
            binding.tvDetalleDuracion.text = "Duración: ${it.duracion} minutos"
            binding.tvDetalleNacionalidad.text = "Nacionalidad: ${it.nacionalidad}"
        }
    }
}
