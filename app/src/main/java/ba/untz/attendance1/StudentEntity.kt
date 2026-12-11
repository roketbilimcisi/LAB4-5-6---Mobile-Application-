package ba.untz.attendance1

import androidx.room3.ColumnInfo
import androidx.room3.Entity
import androidx.room3.PrimaryKey

@Entity(tableName = "students")
data class StudentEntity(
    @PrimaryKey val id: Int,
    val name: String,
    @ColumnInfo(name = "student_index") val index: String,
    val year: Int,
    val photoUrl: String?
)

fun StudentDto.toEntity() = StudentEntity(id, name, index, year, photoUrl)
fun StudentEntity.toDto() = StudentDto(id, name, index, year, photoUrl)
