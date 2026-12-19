package com.mahoraga.ai.nexus
import android.content.Context
class CoreSettings(context:Context){
 private val prefs=context.applicationContext.getSharedPreferences("core_settings",Context.MODE_PRIVATE)
 val provider get()=prefs.getString("provider","Gemini") ?: "Gemini"
 val model get()=prefs.getString("model","") ?: ""
 fun save(provider:String,model:String){require(provider in listOf("Gemini","ChatGPT","Claude","DeepSeek","Grok"));prefs.edit().putString("provider",provider).putString("model",model).apply()}
 fun adapter(vault:KeyVault,provider:String=this.provider,model:String=this.model):IAProvider=when(provider){"Gemini"->GeminiProvider(model,vault);"Claude"->ClaudeProvider(model,vault);"DeepSeek"->DeepSeekProvider(model,vault);"Grok"->GrokProvider(model,vault);else->ChatGPTProvider(model,vault)}
}
