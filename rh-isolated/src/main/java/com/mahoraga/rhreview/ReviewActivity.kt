package com.mahoraga.rhreview
import android.app.Activity
import android.app.AlertDialog
import android.os.Bundle
import android.view.WindowManager
import android.widget.*
class ReviewActivity:Activity(){
 override fun onCreate(savedInstanceState:Bundle?){super.onCreate(savedInstanceState);window.addFlags(WindowManager.LayoutParams.FLAG_SECURE)
 val layout=LinearLayout(this).apply{orientation=LinearLayout.VERTICAL;setPadding(24,24,24,24)}
 fun label(t:String)=TextView(this).apply{text=t;layout.addView(this)}
 fun field(t:String)=EditText(this).apply{hint=t;isSaveEnabled=false;layout.addView(this)}
 label("RH LOCK • REVISÃO OFFLINE • SEM ENVIO\nInforme somente dados verdadeiros. Formato AAAA-MM-DDTHH:mm. Janela de 24h provisória.")
 val start=field("Início da jornada");val end=field("Fim da jornada");val actual=field("Data e hora real");val existing=field("Horários existentes, um por linha");val mirror=field("Horários do espelho, um por linha")
 val output=label("");output.isSaveEnabled=false
 layout.addView(Button(this).apply{text="Revisar localmente";setOnClickListener{
 val values=listOf(start,end,actual,existing,mirror).map{it.text.toString()}
 AlertDialog.Builder(this@ReviewActivity).setTitle("Confirmar revisão individual").setMessage("Somente comparar os dados informados, sem criar ou enviar registros.").setNegativeButton("Cancelar",null).setPositiveButton("Confirmo"){_,_->val r=ReviewPolicy.review(values[0],values[1],values[2],values[3],values[4],true);output.text="${r.status}\nData real: ${r.actual}\nJornada candidata: ${r.shift}"}.show()
 }})
 setContentView(ScrollView(this).apply{addView(layout)})
 }
}
