package com.mahoraga.ai.domain
import android.graphics.Bitmap
import com.google.mlkit.vision.common.InputImage
import com.google.mlkit.vision.text.TextRecognition
import com.google.mlkit.vision.text.latin.TextRecognizerOptions
import com.google.mlkit.nl.translate.*
class Vision {
 fun read(bitmap:Bitmap,done:(Result<String>)->Unit){
  val client=TextRecognition.getClient(TextRecognizerOptions.DEFAULT_OPTIONS)
  client.process(InputImage.fromBitmap(bitmap,0)).addOnSuccessListener{done(Result.success(it.text))}.addOnFailureListener{done(Result.failure(it))}.addOnCompleteListener{client.close()}
 }
 fun translate(text:String,source:String,allowDownload:Boolean,done:(Result<String>)->Unit){
  if(!allowDownload){done(Result.failure(IllegalStateException("Download não autorizado")));return}
  val client=Translation.getClient(TranslatorOptions.Builder().setSourceLanguage(source).setTargetLanguage(TranslateLanguage.PORTUGUESE).build())
  client.downloadModelIfNeeded().continueWithTask{if(!it.isSuccessful)throw (it.exception?:IllegalStateException("Download falhou"));client.translate(text)}.addOnSuccessListener{done(Result.success(it))}.addOnFailureListener{done(Result.failure(it))}.addOnCompleteListener{client.close()}
 }
}
