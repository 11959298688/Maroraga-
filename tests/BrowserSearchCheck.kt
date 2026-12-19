import com.mahoraga.ai.ui.BrowserSearch as B
fun main(){
 check(B.prepare("curso de TI",true)=="https://www.google.com/search?q=curso+de+TI")
 check(B.prepare("a&b=#c",true)=="https://www.google.com/search?q=a%26b%3D%23c")
 check(B.prepare("ação",true)=="https://www.google.com/search?q=a%C3%A7%C3%A3o")
 check(B.prepare("teste",false)==null)
 check(B.prepare("  ",true)==null)
 check(B.prepare("Meu RH",true)==null)
 check(B.prepare("TOTVS",true)==null)
 check(B.prepare("a".repeat(501),true)==null)
 check(B.prepare("a\nb",true)==null)
 check(B.prepare("https://example.org",true)=="https://www.google.com/search?q=https%3A%2F%2Fexample.org")
 println("10 verificações JVM aprovadas; nenhuma abertura de navegador ou chamada de rede")
}
