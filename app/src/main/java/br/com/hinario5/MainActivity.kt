package br.com.hinario5

import android.content.Intent
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.Menu
import android.view.MenuItem
import android.widget.*
import androidx.appcompat.app.AppCompatDelegate
import androidx.appcompat.app.AppCompatActivity
import org.json.JSONArray
import java.text.Normalizer

data class Hino(val numero: Int, val titulo: String, val letra: String, val revisar: Boolean = false) {
    override fun toString() = (if (numero >= 1000) "Coro ${numero - 1000}" else "$numero") + " - " + titulo.removePrefix("Coro ${numero - 1000} - ") + (if (revisar) "  ⚠" else "")
}

fun norm(s: String) = Normalizer.normalize(s.lowercase(), Normalizer.Form.NFD).replace(Regex("\\p{M}+"), "")

class MainActivity : AppCompatActivity() {
    companion object {
        var lista: List<Hino> = emptyList()
        // 0 = seguir o sistema, 1 = claro, 2 = escuro
        fun aplicarTema(modo: Int) = AppCompatDelegate.setDefaultNightMode(when (modo) {
            1 -> AppCompatDelegate.MODE_NIGHT_NO
            2 -> AppCompatDelegate.MODE_NIGHT_YES
            else -> AppCompatDelegate.MODE_NIGHT_FOLLOW_SYSTEM
        })
    }

    private val prefs by lazy { getSharedPreferences("cfg", MODE_PRIVATE) }

    override fun onCreateOptionsMenu(m: Menu): Boolean {
        m.add(0, 10, 0, "Tema").setShowAsAction(MenuItem.SHOW_AS_ACTION_ALWAYS)
        return true
    }

    override fun onOptionsItemSelected(i: MenuItem): Boolean {
        if (i.itemId != 10) return super.onOptionsItemSelected(i)
        val nomes = arrayOf("Seguir o sistema", "Claro", "Escuro")
        androidx.appcompat.app.AlertDialog.Builder(this).setTitle("Tema")
            .setSingleChoiceItems(nomes, prefs.getInt("tema", 0)) { d, w ->
                prefs.edit().putInt("tema", w).apply()
                d.dismiss()
                aplicarTema(w)
            }.show()
        return true
    }
    private lateinit var todos: List<Hino>
    private lateinit var adapter: ArrayAdapter<Hino>

    override fun onCreate(b: Bundle?) {
        aplicarTema(getSharedPreferences("cfg", MODE_PRIVATE).getInt("tema", 0))
        super.onCreate(b)
        title = "Hinário 5"
        val arr = JSONArray(assets.open("hinos.json").bufferedReader().readText())
        todos = (0 until arr.length()).map {
            val o = arr.getJSONObject(it)
            Hino(o.getInt("numero"), o.getString("titulo"), o.getString("letra"), o.optBoolean("revisar", false))
        }.sortedBy { it.numero }

        val busca = EditText(this).apply { hint = "Buscar por número, título ou letra" }
        val lista = ListView(this)
        adapter = ArrayAdapter(this, android.R.layout.simple_list_item_1, todos.toMutableList())
        lista.adapter = adapter
        setContentView(LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            addView(busca)
            addView(lista, LinearLayout.LayoutParams(-1, -1))
        })

        busca.addTextChangedListener(object : TextWatcher {
            override fun afterTextChanged(s: Editable?) {
                val q = norm(s.toString().trim())
                val r = if (q.isEmpty()) todos else todos.filter {
                    it.numero.toString() == q || norm(it.titulo).contains(q) || norm(it.letra).contains(q)
                }
                adapter.clear(); adapter.addAll(r)
            }
            override fun beforeTextChanged(s: CharSequence?, a: Int, b: Int, c: Int) {}
            override fun onTextChanged(s: CharSequence?, a: Int, b: Int, c: Int) {}
        })
        lista.setOnItemClickListener { _, _, i, _ ->
            MainActivity.lista = (0 until adapter.count).map { adapter.getItem(it)!! }
            startActivity(Intent(this, HymnActivity::class.java).putExtra("i", i))
        }
    }
}
