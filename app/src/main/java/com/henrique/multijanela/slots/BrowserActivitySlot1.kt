package com.henrique.multijanela.slots

import com.henrique.multijanela.BrowserActivity

/** Janela 1 — roda no processo ":slot1" (ver AndroidManifest.xml). */
class BrowserActivitySlot1 : BrowserActivity() {
    override val slotNumber = 1
}
