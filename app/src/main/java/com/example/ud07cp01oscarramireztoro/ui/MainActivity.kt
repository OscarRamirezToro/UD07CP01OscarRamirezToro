package com.example.ud07cp01oscarramireztoro.ui

import android.app.Activity
import android.content.Intent
import android.os.Build
import android.os.Bundle
import android.view.Menu
import android.view.MenuItem
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import com.google.android.material.snackbar.Snackbar
import com.example.ud07cp01oscarramireztoro.R
import com.example.ud07cp01oscarramireztoro.adapter.PeliculaAdapter
import com.example.ud07cp01oscarramireztoro.databinding.ActivityMainBinding
import com.example.ud07cp01oscarramireztoro.model.Pelicula
import com.example.ud07cp01oscarramireztoro.provider.PeliculaProvider

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private lateinit var adapter: PeliculaAdapter
    private val listaPeliculas = mutableListOf<Pelicula>()

    private val editarLauncher = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == Activity.RESULT_OK) {
            val data = result.data
            val posicion = data?.getIntExtra(EXTRA_POSICION, -1) ?: -1
            val nuevoTitulo = data?.getStringExtra(EXTRA_NUEVO_TITULO)

            if (posicion != -1 && !nuevoTitulo.isNullOrBlank()) {
                listaPeliculas[posicion].titulo = nuevoTitulo
                adapter.notifyItemChanged(posicion)
            }
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)
        setSupportActionBar(binding.toolbar)
        cargarPeliculasIniciales()
        configurarRecyclerView()
        configurarSwipeRefresh()
    }

    private fun cargarPeliculasIniciales() {
        listaPeliculas.clear()
        listaPeliculas.addAll(PeliculaProvider.listaCarga.map { it.copy() })
    }

    private fun configurarRecyclerView() {
        adapter = PeliculaAdapter(listaPeliculas) { pelicula ->
            val intent = Intent(this, DetallePeliculaActivity::class.java)
            intent.putExtra(EXTRA_PELICULA, pelicula)
            startActivity(intent)
        }
        binding.rvPeliculas.layoutManager = LinearLayoutManager(this)
        binding.rvPeliculas.adapter = adapter
        registerForContextMenu(binding.rvPeliculas)
    }

    private fun configurarSwipeRefresh() {
        binding.swipeRefresh.setOnRefreshListener {
            recargarLista()
            binding.swipeRefresh.isRefreshing = false
        }
    }

    private fun recargarLista() {
        cargarPeliculasIniciales()
        adapter.notifyDataSetChanged()
    }

    // --- MENÚ SUPERIOR ---
    override fun onCreateOptionsMenu(menu: Menu?): Boolean {
        menuInflater.inflate(R.menu.menu_principal, menu)
        return true
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        return when (item.itemId) {
            R.id.action_limpiar -> {
                confirmarLimpiarLista()
                true
            }
            R.id.action_recargar -> {
                recargarLista()
                true
            }
            else -> super.onOptionsItemSelected(item)
        }
    }

    private fun confirmarLimpiarLista() {
        AlertDialog.Builder(this)
            .setTitle("Eliminar todas las películas")
            .setMessage("¿Estas seguro de que quieres eliminar la lista completa?")
            .setNegativeButton("CERRAR", null)
            .setPositiveButton("ACEPTAR") { _, _ ->
                listaPeliculas.clear()
                adapter.notifyDataSetChanged()
                Snackbar.make(
                    binding.root,
                    "Se ha eliminado la lista completa",
                    Snackbar.LENGTH_SHORT
                ).show()
            }
            .show()
    }

    // --- MENÚ CONTEXTUAL (PULSACIÓN LARGA) ---
    override fun onContextItemSelected(item: MenuItem): Boolean {
        val pos = adapter.posicionSeleccionada
        if (pos < 0 || pos >= listaPeliculas.size) return super.onContextItemSelected(item)

        val pelicula = listaPeliculas[pos]

        return when (item.itemId) {
            PeliculaAdapter.ID_ELIMINAR -> {
                confirmarEliminarPelicula(pos, pelicula)
                true
            }
            PeliculaAdapter.ID_EDITAR -> {
                val intent = Intent(this, EditarPeliculaActivity::class.java).apply {
                    putExtra(EXTRA_PELICULA, pelicula)
                    putExtra(EXTRA_POSICION, pos)
                }
                editarLauncher.launch(intent)
                true
            }
            else -> super.onContextItemSelected(item)
        }
    }

    private fun confirmarEliminarPelicula(posicion: Int, pelicula: Pelicula) {
        AlertDialog.Builder(this)
            .setTitle("Eliminar ${pelicula.titulo}")
            .setMessage("¿Estas seguro de que quieres eliminar ${pelicula.titulo}?")
            .setNegativeButton("CERRAR", null)
            .setPositiveButton("ACEPTAR") { _, _ ->
                listaPeliculas.removeAt(posicion)
                adapter.notifyItemRemoved(posicion)
            }
            .show()
    }

    companion object {
        const val EXTRA_PELICULA = "extra_pelicula"
        const val EXTRA_POSICION = "extra_posicion"
        const val EXTRA_NUEVO_TITULO = "extra_nuevo_titulo"
    }
}