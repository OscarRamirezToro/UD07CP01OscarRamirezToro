package com.example.ud07cp01oscarramireztoro.ui

import android.app.Activity
import android.content.Intent
import android.os.Build
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import com.example.ud07cp01oscarramireztoro.databinding.ActivityEditarPeliculaBinding
import com.example.ud07cp01oscarramireztoro.model.Pelicula

class EditarPeliculaActivity : AppCompatActivity() {

    private lateinit var binding: ActivityEditarPeliculaBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityEditarPeliculaBinding.inflate(layoutInflater)
        setContentView(binding.getRoot())

        val posicion = intent.getIntExtra(MainActivity.EXTRA_POSICION, -1)
        val pelicula = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            intent.getSerializableExtra(MainActivity.EXTRA_PELICULA, Pelicula::class.java)
        } else {
            @Suppress("DEPRECATION")
            intent.getSerializableExtra(MainActivity.EXTRA_PELICULA) as? Pelicula
        }

        pelicula?.let {
            binding.ivEditarPoster.setImageResource(it.imagen)
            binding.etNuevoTitulo.setText(it.titulo)
        }

        binding.btnCambiar.setOnClickListener {
            val nuevoTitulo = binding.etNuevoTitulo.text.toString().trim()
            if (nuevoTitulo.isNotEmpty()) {
                val resultIntent = Intent().apply {
                    putExtra(MainActivity.EXTRA_POSICION, posicion)
                    putExtra(MainActivity.EXTRA_NUEVO_TITULO, nuevoTitulo)
                }
                setResult(RESULT_OK, resultIntent)
                finish()
            } else {
                binding.etNuevoTitulo.error = "El título no puede estar vacío"
            }
        }

        binding.btnCancelar.setOnClickListener {
            setResult(RESULT_CANCELED)
            finish()
        }
    }
}
