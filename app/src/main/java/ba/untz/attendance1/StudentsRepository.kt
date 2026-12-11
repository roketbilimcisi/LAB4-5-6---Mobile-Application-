package ba.untz.attendance1

import android.util.Log
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class StudentsRepository(private val api: StudentsApi, private val dao: StudentDao) {
    val students: Flow<List<StudentDto>> = dao.observeAll().map { entities -> entities.map { it.toDto() } }

    suspend fun refresh() {
        val students = api.getStudents()
        dao.upsertAll(students.map { it.toEntity() })
        dao.deleteAllExcept(students.map { it.id })
        Log.d("Lab8", "Saved ${students.size} students, in database: ${dao.count()}")
    }
}

// PREDICT: If api.getStudents() throws IOException, database writes are never reached and the last valid student list remains intact.
// PREDICT: With extra_field.json (3 students), omitting deleteAllExcept would leave all 8 rows; including it reduces the list to 3. With broken.json, Lab 7 shows a full error screen, while Lab 8 keeps the last valid list visible with a red error message.


