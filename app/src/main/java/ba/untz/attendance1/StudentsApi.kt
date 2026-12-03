

package ba.untz.attendance1

import kotlinx.serialization.json.Json
import okhttp3.MediaType.Companion.toMediaType
import retrofit2.Retrofit
import retrofit2.converter.kotlinx.serialization.asConverterFactory
import retrofit2.http.GET

// Putanja do fajla, relativno na BASE_URL. U Dijelu 5 mijenjate samo ovo.
const val STUDENTS_PATH = "api/students.json"
/*
 * Zadatak 12:
 * 1. extra_field.json :Predviđam: Greška na ekranu
 * 2. no_photo.json :Predviđam: Greška na ekranu
 * 3. null_name.json : Predviđam: Greška na ekranu
 * 4. wrong_type.json : Predviđam: Greška na ekranu
 * 5. broken.json  : Predviđam: Greška na ekranu
 * 6. bad_image.json : Predviđam: Lista se učitava, prva slika je crveni kvadrat
 * 7. missing.json  : Predviđam: Greška na ekranu (HttpException 404)
 */

// Šta tražimo od servera. Kod koji šalje zahtjev piše Retrofit sam.
interface StudentsApi {
    @GET(STUDENTS_PATH)
    suspend fun getStudents(): List<StudentDto>
}

// Jedan Retrofit za cijelu aplikaciju
object Network {
    // Adresa MORA završavati kosom crtom /
    private const val BASE_URL = "https://raw.githubusercontent.com/elmadonlic/rmas-api/main/"

    val json = Json {
        ignoreUnknownKeys = true
    }  // za sada bez opcija (Dio 5)

    val api: StudentsApi = Retrofit.Builder()
        .baseUrl(BASE_URL)
        .addConverterFactory(json.asConverterFactory("application/json".toMediaType()))
        .build()
        .create(StudentsApi::class.java)
}