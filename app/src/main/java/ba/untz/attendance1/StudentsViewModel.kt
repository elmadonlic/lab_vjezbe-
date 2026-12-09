package ba.untz.attendance1


import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.serialization.SerializationException
import retrofit2.HttpException
import java.io.IOException

enum class SortOrder {
    NAME,
    YEAR
}

data class StudentsUiState(
    val students: List<StudentDto> = emptyList(),
    val sort: SortOrder = SortOrder.NAME, // Part 5
    val lastSync: Long? = null,           // Part 5
    val refreshing: Boolean = false,
    val error: String? = null
)

private data class RefreshStatus(
    val refreshing: Boolean = false,
    val error: String? = null
)

class StudentsViewModel(private val repository: StudentsRepository) : ViewModel() {

    private val status = MutableStateFlow(RefreshStatus())

    val uiState: StateFlow<StudentsUiState> =
        combine(repository.students, status) { students, st ->
            StudentsUiState(
                students = students,
                refreshing = st.refreshing,
                error = st.error
            )
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), StudentsUiState())

    init {
        Log.d("Lab8", "StudentsViewModel created")
        refresh()
    }

    fun refresh() {
        viewModelScope.launch {
            status.value = RefreshStatus(refreshing = true, error = null)
            try {
                repository.refresh()
                status.value = RefreshStatus(refreshing = false, error = null)
            } catch (e: IOException) {
                Log.e("Lab8", "Network error", e)
                status.value = RefreshStatus(
                    refreshing = false,
                    error = "Offline. Showing saved students."
                )
            } catch (e: HttpException) {
                Log.e("Lab8", "HTTP error ${e.code()}", e)
                status.value = RefreshStatus(
                    refreshing = false,
                    error = "Server error (${e.code()}). Showing saved students."
                )
            } catch (e: SerializationException) {
                Log.e("Lab8", "Parsing error", e)
                status.value = RefreshStatus(
                    refreshing = false,
                    error = "Invalid data from server. Showing saved students."
                )
            }
        }
    }
}

