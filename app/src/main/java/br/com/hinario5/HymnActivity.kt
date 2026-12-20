package br.com.hinario5

import android.os.Bundle
import android.view.Menu
import android.view.MenuItem
import android.widget.Button
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity

class HymnActivity : AppCompatActivity() {
    private lateinit var tv: TextView
    private lateinit var scroll: ScrollView
    private lateinit var ant: Button
    private lateinit var prox: Button
    private var size = 20f
    private var pos = 0

    override fun onCreate(b: Bundle?) {
        super.onCreate(b)
        pos = intent.getIntExtra("i", 0)
        tv = TextView(this).apply { textSize = size; setPadding(40, 30, 40, 30) }
        scroll = ScrollView(this).apply { addView(tv) }
        ant = Button(this).apply { text = "◀ Anterior"; setOnClickListener { ir(pos - 1) } }
        val voltar = Button(this).apply { text = "Voltar"; setOnClickListener { finish() } }
        prox = Button(this).apply { text = "Próximo ▶"; setOnClickListener { ir(pos + 1) } }
        val barra = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            listOf(ant, voltar, prox).forEach { addView(it, LinearLayout.LayoutParams(0, -2, 1f)) }
        }
        setContentView(LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            addView(scroll, LinearLayout.LayoutParams(-1, 0, 1f))
            addView(barra, LinearLayout.LayoutParams(-1, -2))
        })
        ir(pos)
    }

    private fun ir(n: Int) {
        val l = MainActivity.lista
        if (n < 0 || n >= l.size) return
        pos = n
        val h = l[n]
        title = h.toString().removeSuffix("  ⚠")
        tv.text = h.letra
        scroll.scrollTo(0, 0)
        ant.isEnabled = n > 0
        prox.isEnabled = n < l.size - 1
    }

    override fun onCreateOptionsMenu(m: Menu): Boolean {
        m.add(0, 1, 0, "A+").setShowAsAction(MenuItem.SHOW_AS_ACTION_ALWAYS)
        m.add(0, 2, 1, "A-").setShowAsAction(MenuItem.SHOW_AS_ACTION_ALWAYS)
        return true
    }

    override fun onOptionsItemSelected(i: MenuItem): Boolean {
        size = (size + if (i.itemId == 1) 2f else -2f).coerceIn(12f, 48f)
        tv.textSize = size
        return true
    }
}
