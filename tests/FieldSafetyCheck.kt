package com.mahoraga.ai.field
fun main(){
 val p=FieldSafetyPolicy
 check(p.phone("+55 (11) 99999-0000")=="+5511999990000")
 check(p.phone("123;456789")==null)
 check(p.message("11999990000",0.0,0.0,100,true,false)==null)
 check(p.message("11999990000",0.0,0.0,100,false,true)==null)
 check(p.message("11999990000",0.0,0.0,120001,true,true)==null)
 check(p.message("11999990000",Double.NaN,0.0,100,true,true)==null)
 check(p.message("11999990000",0.0,0.0,100,true,true)?.contains("0.00000, 0.00000")==true)
 check(p.events(List(50){"old"},"new").let{it.size==50&&it.last()=="new"})
 println("8 verificacoes aprovadas; dados sinteticos; nenhum SMS ou GPS real")
}
