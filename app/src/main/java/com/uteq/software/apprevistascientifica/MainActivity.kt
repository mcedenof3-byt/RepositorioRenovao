package com.uteq.software.apprevistascientifica

import android.os.Bundle
import android.view.View
import android.widget.ImageButton
import android.widget.LinearLayout
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.app.AppCompatDelegate
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.uteq.software.apprevistascientifica.adapters.RevistaAdapter
import com.uteq.software.apprevistascientifica.api.Api
import com.uteq.software.apprevistascientifica.models.Revista

class MainActivity : AppCompatActivity() {
    private val datos = mutableListOf<Revista>()
    private val adaptador = RevistaAdapter(datos)

    override fun onCreate(b: Bundle?) {
        val prefs = getSharedPreferences("ajustes_tema", MODE_PRIVATE)
        val esModoOscuro = prefs.getBoolean("modo_oscuro", false)
        val modoDeseado = if (esModoOscuro) {
            AppCompatDelegate.MODE_NIGHT_YES
        } else {
            AppCompatDelegate.MODE_NIGHT_NO
        }

        if (AppCompatDelegate.getDefaultNightMode() != modoDeseado) {
            AppCompatDelegate.setDefaultNightMode(modoDeseado)
        }

        super.onCreate(b)
        setContentView(R.layout.activity_main)

        WindowInsetsControllerCompat(window, window.decorView).isAppearanceLightStatusBars = !esModoOscuro

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.raiz)) { v, w ->
            val i = w.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(i.left, i.top, i.right, i.bottom)
            w
        }

        val btnTema = findViewById<ImageButton>(R.id.btnTema)
        btnTema.setImageResource(if (esModoOscuro) R.drawable.sol else R.drawable.luna)

        btnTema.setOnClickListener {
            val activarOscuro = !esModoOscuro
            prefs.edit().putBoolean("modo_oscuro", activarOscuro).apply()
            AppCompatDelegate.setDefaultNightMode(
                if (activarOscuro) AppCompatDelegate.MODE_NIGHT_YES
                else AppCompatDelegate.MODE_NIGHT_NO
            )
        }

        val recyclerView = findViewById<RecyclerView>(R.id.lista)
        recyclerView.layoutManager = LinearLayoutManager(this)
        recyclerView.adapter = adaptador

        findViewById<TextView>(R.id.estado).setOnClickListener { cargar() }
        cargar()
    }

    private fun cargar() {
        val estado = findViewById<TextView>(R.id.estado)
        val bannerBienvenida = findViewById<LinearLayout>(R.id.bannerBienvenida)

        estado.text = "Cargando revistas…"
        bannerBienvenida.visibility = View.GONE

        Api.cancelar(this, this)

        Api.get(this, this, "journals.php",
            { arr ->
                datos.clear()
                for (i in 0 until arr.length())
                    arr.optJSONObject(i)?.let { datos.add(Revista.desde(it)) }
                adaptador.notifyDataSetChanged()

                estado.text = if (datos.isEmpty()) "Sin revistas · Tocar para actualizar"
                else "${datos.size} revistas disponibles · Tocar para actualizar"

                bannerBienvenida.alpha = 0f
                bannerBienvenida.visibility = View.VISIBLE
                bannerBienvenida.animate()
                    .alpha(1f)
                    .setDuration(450)
                    .start()
            },
            {
                bannerBienvenida.visibility = View.GONE
                estado.text = "$it · Tocar para reintentar"
            })
    }

    override fun onDestroy() {
        Api.cancelar(this, this)
        super.onDestroy()
    }
}
