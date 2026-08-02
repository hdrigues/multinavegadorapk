package com.henrique.multijanela

import android.content.Intent
import android.content.SharedPreferences
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import com.henrique.multijanela.slots.BrowserActivitySlot1
import com.henrique.multijanela.slots.BrowserActivitySlot2
import com.henrique.multijanela.slots.BrowserActivitySlot3
import com.henrique.multijanela.slots.BrowserActivitySlot4

class MainActivity : AppCompatActivity() {

    private lateinit var prefs: SharedPreferences

    private data class SlotViews(val label: TextView, val activityClass: Class<*>)

    private lateinit var slots: Map<Int, SlotViews>

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)
        prefs = getSharedPreferences("multijanela_prefs", MODE_PRIVATE)

        slots = mapOf(
            1 to SlotViews(findViewById(R.id.tvSlot1), BrowserActivitySlot1::class.java),
            2 to SlotViews(findViewById(R.id.tvSlot2), BrowserActivitySlot2::class.java),
            3 to SlotViews(findViewById(R.id.tvSlot3), BrowserActivitySlot3::class.java),
            4 to SlotViews(findViewById(R.id.tvSlot4), BrowserActivitySlot4::class.java)
        )

        setupSlotButtons(1, R.id.btnOpen1, R.id.btnEdit1)
        setupSlotButtons(2, R.id.btnOpen2, R.id.btnEdit2)
        setupSlotButtons(3, R.id.btnOpen3, R.id.btnEdit3)
        setupSlotButtons(4, R.id.btnOpen4, R.id.btnEdit4)

        refreshAllLabels()
    }

    override fun onResume() {
        super.onResume()
        refreshAllLabels()
    }

    private fun urlKey(slot: Int) = "slot_${slot}_url"

    private fun getUrl(slot: Int): String = prefs.getString(urlKey(slot), "") ?: ""

    private fun refreshAllLabels() {
        slots.forEach { (slot, views) ->
            val url = getUrl(slot)
            views.label.text = if (url.isBlank()) {
                "Janela $slot — nenhuma URL configurada"
            } else {
                "Janela $slot — $url"
            }
        }
    }

    private fun setupSlotButtons(slot: Int, openBtnId: Int, editBtnId: Int) {
        findViewById<Button>(openBtnId).setOnClickListener {
            val info = slots.getValue(slot)
            val url = getUrl(slot).ifBlank { "https://www.google.com" }
            val intent = Intent(this, info.activityClass)
            intent.putExtra("start_url", url)
            startActivity(intent)
        }

        findViewById<Button>(editBtnId).setOnClickListener {
            showEditDialog(slot)
        }
    }

    private fun showEditDialog(slot: Int) {
        val input = EditText(this)
        input.hint = "https://exemplo.com/jogo"
        input.setText(getUrl(slot))

        AlertDialog.Builder(this)
            .setTitle("URL inicial da Janela $slot")
            .setView(input)
            .setPositiveButton("Salvar") { _, _ ->
                var url = input.text.toString().trim()
                if (url.isNotBlank() && !url.startsWith("http://") && !url.startsWith("https://")) {
                    url = "https://$url"
                }
                prefs.edit().putString(urlKey(slot), url).apply()
                refreshAllLabels()
            }
            .setNegativeButton("Cancelar", null)
            .show()
    }
}
