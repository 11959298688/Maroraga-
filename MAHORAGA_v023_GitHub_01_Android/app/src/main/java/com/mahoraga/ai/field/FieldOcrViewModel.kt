package com.mahoraga.ai.field
import android.graphics.Bitmap
import androidx.lifecycle.ViewModel
import androidx.compose.runtime.*
import com.google.mlkit.vision.common.InputImage
import com.google.mlkit.vision.text.TextRecognition
import com.google.mlkit.vision.text.latin.TextRecognizerOptions
class FieldOcrViewModel:ViewModel(){
 var text by mutableStateOf(""); private set
 var status by mutableStateOf(""); private set
 var busy by mutableStateOf(false); private set
 private var generation=0L
 fun clear(){generation++;text="";status="";busy=false}
 fun notice(message:String){status=message}
 fun read(bitmap:Bitmap){
  clear(); val token=generation; busy=true;status="Reconhecendo texto localmente…"
  val client=TextRecognition.getClient(TextRecognizerOptions.DEFAULT_OPTIONS)
  try {
   client.process(InputImage.fromBitmap(bitmap,0)).addOnCompleteListener{ task ->
    client.close()
    if(token==generation){busy=false; text=if(task.isSuccessful) FieldOcrPolicy.normalize(task.result.text) else "";status=if(!task.isSuccessful) "Falha no OCR. Tente novamente." else if(text.isBlank()) "Nenhum texto encontrado." else "Texto reconhecido."}
   }
  }catch(e:Exception){client.close();if(token==generation){busy=false;status="Não foi possível iniciar OCR."}}
 }
 override fun onCleared(){clear();super.onCleared()}
}
