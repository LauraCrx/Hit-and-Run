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
            text = "Emu Detectors Lab"; textSize = 25f
            typeface = Typeface.DEFAULT_BOLD; setTextColor(0xFF172033.toInt())
        })
        root.addView(TextView(this).apply {
            text = "Resultado individual de cada check e de cada propriedade"
            textSize = 14f; setTextColor(0xFF667085.toInt())
            setPadding(0, dp(5), 0, dp(14))
        })
        runButton = Button(this).apply {
            text = "Executar todos os checks"; setOnClickListener { runChecks() }
        }
        root.addView(runButton)
        status = TextView(this).apply {
            text = "Pronto"; textSize = 14f; setTextColor(0xFF344054.toInt())
            setPadding(0, dp(12), 0, dp(10))
        }
        root.addView(status)
        results = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }
        root.addView(ScrollView(this).apply { addView(results) },
            LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT,0,1f))
        setContentView(root)
        runChecks()
    }

    private fun runChecks() {
        runButton.isEnabled=false; status.text="Executando checks individuais…"; results.removeAllViews()
        executor.execute {
            val outcome=runCatching { EmuDetectorDiagnostics.collect(applicationContext) }
            runOnUiThread {
                results.removeAllViews()
                val items=outcome.getOrNull()
                if(items==null) {
                    addCard("Falha ao executar diagnósticos","ERRO",
                        outcome.exceptionOrNull()?.let{"${it.javaClass.simpleName}: ${it.message ?: "sem detalhes"}"} ?: "Erro desconhecido")
                    status.text="Execução finalizada com erro"
                } else {
                    items.forEach { addCard(it.name,it.status,it.detail) }
                    val positive=items.count { it.status=="SUSPEITA" || it.status=="DETECTADO" }
                    val errors=items.count { it.status=="ERRO" || it.status=="INDISPONÍVEL" }
                    status.text="Concluído: ${items.size} resultados | $positive positivos | $errors erros/indisponíveis"
                }
                runButton.isEnabled=true
            }
        }
    }

    private fun addCard(name:String,result:String,detail:String) {
        val color=when(result) {
            "DETECTADO","SUSPEITA" -> 0xFFB42318.toInt()
            "ERRO","INDISPONÍVEL" -> 0xFFB54708.toInt()
            else -> 0xFF475467.toInt()
        }
        val card=LinearLayout(this).apply {
            orientation=LinearLayout.VERTICAL; setPadding(dp(13),dp(11),dp(13),dp(11))
            setBackgroundColor(0xFFF2F4F7.toInt())
        }
        card.addView(TextView(this).apply {
            text=name; textSize=14f; typeface=Typeface.DEFAULT_BOLD; setTextColor(0xFF101828.toInt())
        })
        card.addView(TextView(this).apply {
            text=result; textSize=13f; typeface=Typeface.DEFAULT_BOLD
            setTextColor(color); setPadding(0,dp(5),0,0)
        })
        card.addView(TextView(this).apply {
            text=detail; textSize=12f; setTextColor(0xFF667085.toInt()); setPadding(0,dp(4),0,0)
        })
        results.addView(card,LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT,LinearLayout.LayoutParams.WRAP_CONTENT
        ).apply{bottomMargin=dp(8)})
    }
    private fun dp(v:Int)=(v*resources.displayMetrics.density).toInt()
    override fun onDestroy(){executor.shutdownNow();super.onDestroy()}
}
