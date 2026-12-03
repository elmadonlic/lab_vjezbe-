package ba.untz.attendance1

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.serialization.SerializationException
import retrofit2.HttpException
import java.io.IOException
sealed interface StudentsUiState {
    data object Loading : StudentsUiState
    data class Success(val students: List<StudentDto>) : StudentsUiState
    data class Error(val message: String) : StudentsUiState
}

class StudentsViewModel(
    private val api: StudentsApi = Network.api
) : ViewModel() {

    private val _uiState = MutableStateFlow<StudentsUiState>(StudentsUiState.Loading)
    val uiState: StateFlow<StudentsUiState> = _uiState.asStateFlow()

    init {
        Log.d("Lab7", "StudentsViewModel created")
        load()
    }

    fun load() {
        _uiState.value = StudentsUiState.Loading
        viewModelScope.launch {
            try {
                val students = api.getStudents()
                Log.d("Lab7", "Loaded ${students.size} students")
                _uiState.value = StudentsUiState.Success(students)
            } catch (e: IOException) {
                Log.e("Lab7", "Network error", e)
                _uiState.value = StudentsUiState.Error("No internet or the server is not responding.")
            } catch (e: HttpException) {
                Log.e("Lab7", "HTTP error: ${e.code()}", e)
                _uiState.value = StudentsUiState.Error("Server returned an error (${e.code()}).")
            } catch (e: SerializationException) {
                Log.e("Lab7", "JSON parsing error", e)
                _uiState.value = StudentsUiState.Error("Invalid data format received from server.")
            }
        }
    }

    override fun onCleared() {
        super.onCleared()
        Log.d("Lab7", "StudentsViewModel cleared")
    }
}