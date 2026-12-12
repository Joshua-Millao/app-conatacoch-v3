package cl.example.conatacoch.data

/** Formatea montos en pesos chilenos: 4000 -> "$4.000" */
fun formatearPesos(monto: Int): String {
    val conPuntos = monto.toString().reversed().chunked(3).joinToString(".").reversed()
    return "\$$conPuntos"
}
