package com.henrique.multijanela

import android.app.Application
import android.os.Build
import android.webkit.WebView

/**
 * Isso é o coração do isolamento entre janelas.
 *
 * Cada janela (Slot 1, 2, 3, 4) roda em um processo Android diferente
 * (configurado no AndroidManifest via android:process=":slot1" etc).
 *
 * Quando o WebView é criado pela primeira vez em cada processo, chamamos
 * setDataDirectorySuffix() ANTES de qualquer WebView existir. Isso faz o
 * Android criar um diretório de dados completamente separado para aquele
 * processo — cookies, localStorage, IndexedDB, cache: tudo isolado.
 *
 * Resultado: Slot 1 pode estar logado numa conta do jogo e Slot 2 em outra,
 * sem nenhuma informação vazar entre eles, exatamente como "janelas
 * independentes".
 */
class MultiApp : Application() {

    override fun onCreate() {
        super.onCreate()

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
            val processName = Application.getProcessName()
            // processName vem como "com.henrique.multijanela:slot1" -> pegamos só "slot1"
            val suffix = processName.substringAfter(':', missingDelimiterValue = "")
            if (suffix.isNotEmpty()) {
                try {
                    WebView.setDataDirectorySuffix(suffix)
                } catch (e: IllegalStateException) {
                    // Algum WebView já foi criado antes disso (não deveria acontecer
                    // no fluxo normal do app) — ignoramos para não derrubar o app.
                }
            }
        }
    }
}
