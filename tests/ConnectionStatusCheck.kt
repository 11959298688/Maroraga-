import com.mahoraga.ai.nexus.*
import java.net.*
import javax.net.ssl.SSLException
fun main(){
 val cases=listOf(401 to "Chave",402 to "Pagamento",403 to "Acesso",404 to "Modelo",429 to "cota",503 to "indisponível",400 to "400")
 cases.forEach{(code,expected)->check(ConnectionStatus.describe(ProviderHttpFailure(code)).contains(expected))}
 check(ConnectionStatus.describe(UnknownHostException("SECRET")).contains("rede"))
 check(ConnectionStatus.describe(ConnectException()).contains("rede"))
 check(ConnectionStatus.describe(SocketTimeoutException()).contains("custo"))
 check(ConnectionStatus.describe(SSLException("SECRET")).contains("segura"))
 check(!ConnectionStatus.describe(Exception("SECRET")).contains("SECRET"))
 println("12 checks passed")
}
