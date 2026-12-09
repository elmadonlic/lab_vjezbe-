package ba.untz.attendance1


import android.util.Log
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class StudentsRepository(
    private val api: StudentsApi,
    private val dao: StudentDao
) {

    val students: Flow<List<StudentDto>> = dao.observeAll().map { entities ->
        entities.map { it.toDto() }
    }

    suspend fun refresh() {
        val remoteStudents = api.getStudents()
        dao.upsertAll(remoteStudents.map { it.toEntity() })
        Log.d("Lab8", "Saved ${remoteStudents.size} students, in database: ${dao.count()}")
    }
}

// PREDICT odgovor:
// Ako api.getStudents()  baci Exception, izvršavanje funkcije se prekida
// (ili baza ostaje prazna ako se aplikacija tek prvi put pokrenula bez interneta).