
package model

import com.google.gson.annotations.SerializedName
//classe per il weather,permette di mappare i nomi dei campi JSON ai nomi delle proprietà Kotlin
data class WeatherResponse(
    @SerializedName("weather") val weather: List<WeatherDescription>
)
//lista di oggetti WeatherDescription mappati dalla proprietà JSON "weather".

data class WeatherDescription(
    @SerializedName("main") val main: String,
//rappresenta il tipo principale del meteo (es. "Clear", "Clouds").
    @SerializedName("description") val description: String
    //rappresenta una descrizione più dettagliata del meteo (es. "clear sky", "few clouds").
)



