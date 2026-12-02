package com.rootchecklab.emudetectors

import android.app.Activity
import android.os.Bundle
import android.graphics.Typeface
import android.widget.Button
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import java.util.concurrent.Executors

class MainActivity : Activity() {
    private val executor = Executors.newSingleThreadExecutor()
    private lateinit var runButton: Button
    private lateinit var status: TextView
    private lateinit var results: LinearLayout

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(18), dp(20), dp(18), dp(16))
        }

        root.addView(TextView(this).apply {
            text = "Emu Detectors Lab"
            textSize = 25f
            typeface = Typeface.DEFAULT_BOLD
            setTextColor(0xFF172033.toInt())
        })

        root.addView(TextView(this).apply {
            text = "Execução dos dois detectores fornecidos"
            textSize = 14f
            setTextColor(0xFF667085.toInt())
            setPadding(0, dp(5), 0, dp(14))
        })

        runButton = Button(this).apply {
            text = "Executar os dois detectores"
            setOnClickListener { runDetectors() }
        }
        root.addView(runButton)

        status = TextView(this).apply {
            text = "Pronto"
            textSize = 14f
            setTextColor(0xFF344054.toInt())
            setPadding(0, dp(12), 0, dp(10))
        }
        root.addView(status)

        results = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }
        root.addView(ScrollView(this).apply { addView(results) },
            LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, 0, 1f
            ))

        setContentView(root)
        runDetectors()
    }

    private fun runDetectors() {
        runButton.isEnabled = false
        status.text = "Executando…"
        results.removeAllViews()

        executor.execute {
            val outcome = mutableListOf<Pair<String, Result<Boolean>>>()

            outcome += "EmuDetector.detect()" to runCatching {
                EmuDetector.with(applicationContext).detect()
            }
            outcome += "EmuInputDevicesDetector.detect()" to runCatching {
                EmuInputDevicesDetector.detect()
            }

            runOnUiThread {
                results.removeAllViews()
                outcome.forEach { (name, result) ->
                    val value = result.getOrNull()
                    val error = result.exceptionOrNull()
                    val line = when {
                        error != null -> "ERRO — ${error.javaClass.simpleName}: ${error.message ?: "sem detalhes"}"
                        value == true -> "TRUE — emulador detectado"
                        else -> "FALSE — não detectado"
                    }
                    val card = LinearLayout(this).apply {
                        orientation = LinearLayout.VERTICAL
                        setPadding(dp(13), dp(11), dp(13), dp(11))
                        setBackgroundColor(0xFFF2F4F7.toInt())
                    }
                    card.addView(TextView(this).apply {
                        text = name
                        textSize = 15f
                        typeface = Typeface.DEFAULT_BOLD
                        setTextColor(0xFF101828.toInt())
                    })
                    card.addView(TextView(this).apply {
                        text = line
                        textSize = 13f
                        setTextColor(when {
                            error != null -> 0xFFB42318.toInt()
                            value == true -> 0xFFB54708.toInt()
                            else -> 0xFF475467.toInt()
                        })
                        setPadding(0, dp(5), 0, 0)
                    })
                    results.addView(card, LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.MATCH_PARENT,
                        LinearLayout.LayoutParams.WRAP_CONTENT
                    ).apply { bottomMargin = dp(8) })
                }
                status.text = "Concluído: ${outcome.size} execuções"
                runButton.isEnabled = true
            }
        }
    }

    private fun dp(value: Int): Int =
        (value * resources.displayMetrics.density).toInt()

    override fun onDestroy() {
        executor.shutdownNow()
        super.onDestroy()
    }
}
