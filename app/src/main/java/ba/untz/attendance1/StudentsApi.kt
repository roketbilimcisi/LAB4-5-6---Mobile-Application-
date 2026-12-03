package ba.untz.attendance1

import kotlinx.serialization.json.Json
import okhttp3.MediaType.Companion.toMediaType
import retrofit2.Retrofit
import retrofit2.converter.kotlinx.serialization.asConverterFactory
import retrofit2.http.GET

const val STUDENTS_PATH = "api/students.json"

interface StudentsApi {
    @GET(STUDENTS_PATH)
    suspend fun getStudents(): List<StudentDto>
}

object Network {
    const val BASE_URL = "https://raw.githubusercontent.com/roketbilimcisi/rmas-api/main/"

    val json = Json { ignoreUnknownKeys = true }

    val api: StudentsApi = Retrofit.Builder()
        .baseUrl(BASE_URL)
        .addConverterFactory(json.asConverterFactory("application/json".toMediaType()))
        .build()
        .create(StudentsApi::class.java)
}

/*
 * Task 12 sabotage results:
 * File             | Prediction                                      | Actual result
 * extra_field.json | Unknown field is ignored                         | Success; student is displayed
 * no_photo.json    | Missing photoUrl uses its null default            | Success; no photo URL is available
 * null_name.json   | Null cannot fill required non-null name           | SerializationException; Error state
 * wrong_type.json  | String cannot fill required Int year             | SerializationException; Error state
 * broken.json      | Malformed JSON cannot be decoded                 | SerializationException; Error state
 * bad_image.json   | Valid student JSON with a missing image           | Success; Coil displays the image error placeholder
 * missing.json     | Missing endpoint returns HTTP 404                 | HttpException; Error state
 *
 * Task 13: null_name.json, wrong_type.json, and broken.json should show Error because their response bodies cannot be deserialized into StudentDto. missing.json should show Error because the requested endpoint does not exist and Retrofit raises an HTTP error.
 */
