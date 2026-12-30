package com.pescabot.cpx

import android.app.Activity
import android.os.Bundle
import android.content.Intent
import android.provider.Settings
import android.text.InputType
import android.view.ViewGroup
import android.widget.*

class MainActivity : Activity() {

    private lateinit var campoX: EditText
    private lateinit var campoY: EditText
    private lateinit var campoIntervalo: EditText

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val layout = LinearLayout(this)
        layout.orientation = LinearLayout.VERTICAL
        layout.setPadding(32, 32, 32, 32)

        val titulo = TextView(this)
        titulo.text = "🎣 PESCA BOT CPX"
        titulo.textSize = 28f
        layout.addView(titulo)

        val descricao = TextView(this)
        descricao.text = "Configure os toques da pesca automática."
        descricao.textSize = 16f
        layout.addView(descricao)

        campoX = criarCampo("Posição X do botão")
        layout.addView(campoX)

        campoY = criarCampo("Posição Y do botão")
        layout.addView(campoY)

        campoIntervalo = criarCampo("Intervalo em milissegundos")
        campoIntervalo.setText("1000")
        layout.addView(campoIntervalo)

        val acessibilidade = Button(this)
        acessibilidade.text = "ATIVAR ACESSIBILIDADE"
        acessibilidade.setOnClickListener {
            startActivity(Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS))
        }
        layout.addView(acessibilidade)

        val iniciar = Button(this)
        iniciar.text = "INICIAR PESCA"
        iniciar.setOnClickListener {
            salvarConfiguracao(true)
        }
        layout.addView(iniciar)

        val parar = Button(this)
        parar.text = "PARAR PESCA"
        parar.setOnClickListener {
            getSharedPreferences("pesca_config", MODE_PRIVATE)
                .edit()
                .putBoolean("ativo", false)
                .apply()

            Toast.makeText(this, "Pesca parada!", Toast.LENGTH_SHORT).show()
        }
        layout.addView(parar)

        val scroll = ScrollView(this)
        scroll.addView(layout)
        setContentView(scroll)
    }

    private fun criarCampo(nome: String): EditText {
        val campo = EditText(this)
        campo.hint = nome
        campo.inputType = InputType.TYPE_CLASS_NUMBER
        campo.layoutParams = LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT,
            ViewGroup.LayoutParams.WRAP_CONTENT
        )
        return campo
    }

    private fun salvarConfiguracao(iniciar: Boolean) {
        val x = campoX.text.toString().toIntOrNull()
        val y = campoY.text.toString().toIntOrNull()
        val intervalo = campoIntervalo.text.toString().toLongOrNull()

        if (x == null || y == null || intervalo == null || intervalo < 500) {
            Toast.makeText(
                this,
                "Confira as posições e use intervalo mínimo de 500 ms.",
                Toast.LENGTH_LONG
            ).show()
            return
        }

        getSharedPreferences("pesca_config", MODE_PRIVATE)
            .edit()
            .putInt("x", x)
            .putInt("y", y)
            .putLong("intervalo", intervalo)
            .putBoolean("ativo", iniciar)
            .apply()

        Toast.makeText(
            this,
            "Configuração salva!",
            Toast.LENGTH_SHORT
        ).show()
    }
}
