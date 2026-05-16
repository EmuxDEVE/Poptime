package model
//attributi del promemoria
data class Promemoria(
    val filmId: String = "",
    val quandoProm: String = "",//formato: "yyyy-MM-dd"
    val messaggio: String = "",
    val doveProm: String = "", //"streaming" o "cinema"
    val oraProm: String = "", //formato: "HH:mm"
    val conChiProm: String = "",
)