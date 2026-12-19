import com.mahoraga.ai.field.FieldResourcePolicy as P
fun main(){check(!P.restricted(null,null));check(P.restricted(3,null));check(P.restricted(0,45f));check(!P.restricted(2,44f));check(P.gpsAllowed(0,null));check(!P.gpsAllowed(29999,0));check(P.gpsAllowed(30000,0));check(!P.gpsAllowed(0,1));println("8/8 resource policy checks passed")}
