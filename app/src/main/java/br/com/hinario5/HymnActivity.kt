package br.com.hinario5

import android.os.Bundle
import android.view.Menu
import android.view.MenuItem
import android.widget.ScrollView
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity

class HymnActivity : AppCompatActivity() {
    private lateinit var tv: TextView
    private var size = 20f

    override fun onCreate(b: Bundle?) {
        super.onCreate(b)
        title = intent.getStringExtra("t")
        tv = TextView(this).apply { text = intent.getStringExtra("l"); textSize = size; setPadding(40, 30, 40, 30) }
        setContentView(ScrollView(this).apply { addView(tv) })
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
