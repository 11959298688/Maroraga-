package com.mahoraga.ai.nexus
import android.content.Context
import android.security.keystore.KeyGenParameterSpec
import android.security.keystore.KeyProperties
import android.util.Base64
import java.security.KeyStore
import javax.crypto.Cipher
import javax.crypto.KeyGenerator
import javax.crypto.SecretKey
import javax.crypto.spec.GCMParameterSpec

class KeyVault(context:Context) {
 private val prefs=context.applicationContext.getSharedPreferences("nexus_encrypted",Context.MODE_PRIVATE)
 private val alias="mahoraga_nexus_aes_v1"
 private val names=setOf("ChatGPT","Claude","Gemini","DeepSeek","Grok","MotorLocal")
 @Synchronized private fun key():SecretKey {
  val ks=KeyStore.getInstance("AndroidKeyStore").apply{load(null)}
  (ks.getKey(alias,null) as? SecretKey)?.let{return it}
  return KeyGenerator.getInstance(KeyProperties.KEY_ALGORITHM_AES,"AndroidKeyStore").apply{
   init(KeyGenParameterSpec.Builder(alias,KeyProperties.PURPOSE_ENCRYPT or KeyProperties.PURPOSE_DECRYPT).setBlockModes(KeyProperties.BLOCK_MODE_GCM).setEncryptionPaddings(KeyProperties.ENCRYPTION_PADDING_NONE).build())
  }.generateKey()
 }
 fun save(name:String,value:String){require(name in names && value.isNotBlank() && value.length<=4096); val c=Cipher.getInstance("AES/GCM/NoPadding");c.init(Cipher.ENCRYPT_MODE,key());c.updateAAD(name.toByteArray());val bytes=c.doFinal(value.toByteArray());check(prefs.edit().putString(name,Base64.encodeToString(c.iv+bytes,Base64.NO_WRAP)).commit())}
 fun read(name:String):String? {require(name in names);val raw=prefs.getString(name,null)?:return null;val b=Base64.decode(raw,Base64.NO_WRAP);require(b.size>28);val c=Cipher.getInstance("AES/GCM/NoPadding");c.init(Cipher.DECRYPT_MODE,key(),GCMParameterSpec(128,b.copyOfRange(0,12)));c.updateAAD(name.toByteArray());return c.doFinal(b.copyOfRange(12,b.size)).toString(Charsets.UTF_8)}
 fun remove(name:String){require(name in names);check(prefs.edit().remove(name).commit())}
}
