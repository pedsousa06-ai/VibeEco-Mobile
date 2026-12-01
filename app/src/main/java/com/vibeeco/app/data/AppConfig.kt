package com.vibeeco.app.data

import android.os.Build

object AppConfig {
    /**
     * true  = login SIMULADO: os campos já vêm preenchidos e qualquer dado entra no app.
     *         (se digitar a matrícula/e-mail de outra conta de demonstração, entra nela)
     * false = login de verdade, validando e-mail/matrícula e senha.
     */
    const val SIMULATED_LOGIN = false

    const val DEMO_EMAIL = "ana.beatriz@ufmg.br"
    const val DEMO_PASSWORD = "Vibe@1234"

    private const val CAMINHO_API = ":8080/v1/senai/vibeEco/"

    /** true quando o app está rodando no Android Emulator (e não num celular de verdade). */
    private val rodandoNoEmulador: Boolean = Build.FINGERPRINT.startsWith("generic") ||
        Build.FINGERPRINT.contains("emulator") ||
        Build.MODEL.contains("Emulator") ||
        Build.MODEL.contains("Android SDK built for") ||
        Build.HARDWARE.contains("goldfish") ||
        Build.HARDWARE.contains("ranchu") ||
        Build.PRODUCT.contains("sdk")

    /**
     * Endereço da API VibeEco (Node.js), escolhido automaticamente:
     *  - Emulador: 10.0.2.2 é o alias do emulador para o localhost do computador.
     *  - Celular de verdade no cabo USB: localhost, usando o túnel do adb. Antes de abrir o app rode no computador:
     *        adb reverse tcp:8080 tcp:8080
     *    (precisa refazer se desconectar o cabo ou reiniciar o adb/celular).
     */
    val API_BASE_URL: String = (if (rodandoNoEmulador) "http://10.0.2.2" else "http://localhost") + CAMINHO_API

    /** ID de usuário de desenvolvimento/demonstração (igual ao front web). */
    const val DEV_USER_ID = 1

    const val NETWORK_TIMEOUT_SECONDS = 15L
}
