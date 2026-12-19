package com.mahoraga.ai.nexus

import java.net.UnknownHostException
import java.net.SocketTimeoutException
import java.net.ConnectException
import javax.net.ssl.SSLException

/** Never expose response bodies, URLs, exception messages or credentials to UI. */
class ProviderHttpFailure(val status:Int):Exception("HTTP $status")
object ConnectionStatus {
 fun describe(error:Throwable):String = when(error){
  is ProviderHttpFailure -> when(error.status){
   401 -> "Chave rejeitada pelo provedor (401). Revise a configuração."
   402 -> "Pagamento exigido (402). Nenhuma nova tentativa automática."
   403 -> "Acesso negado (403). Verifique permissões, elegibilidade e cobrança."
   404 -> "Modelo ou endpoint indisponível (404). Revise o modelo."
   429 -> "Limite de uso ou cota (429). Consulte o painel do provedor."
   in 500..599 -> "Provedor temporariamente indisponível."
   else -> "Solicitação rejeitada (HTTP ${error.status})."
  }
  is UnknownHostException, is ConnectException -> "Não foi possível alcançar o provedor. Verifique a rede."
  is SocketTimeoutException -> "Tempo de resposta excedido. A consulta pode ter gerado custo."
  is SSLException -> "Conexão segura não estabelecida."
  else -> "Falha de configuração ou resposta inválida."
 }
}
