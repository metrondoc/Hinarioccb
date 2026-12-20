package br.com.hinario5

import android.content.Intent
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import org.json.JSONArray
import java.text.Normalizer

data class Hino(val numero: Int, val titulo: String, val letra: String, val revisar: Boolean = false) {
    override fun toString() = (if (numero >= 1000) "Coro ${numero - 1000}" else "$numero") + " - " + titulo.removePrefix("Coro ${numero - 1000} - ") + (if (revisar) "  ⚠" else "")
}

fun norm(s: String) = Normalizer.normalize(s.lowercase(), Normalizer.Form.NFD).replace(Regex("\\p{M}+"), "")

class MainActivity : AppCompatActivity() {
    companion object { var lista: List<Hino> = emptyList() }
    private lateinit var todos: List<Hino>
    private lateinit var adapter: ArrayAdapter<Hino>

    override fun onCreate(b: Bundle?) {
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
