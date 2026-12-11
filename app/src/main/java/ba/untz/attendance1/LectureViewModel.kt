package ba.untz.attendance1

import android.util.Log
import androidx.lifecycle.ViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

data class LectureUiState(
    val lecture: Lecture,
    val openWindow: Window? = null,
    val checkIns: List<CheckIn> = emptyList(),
    val query: String = "",
    val onlyLate: Boolean = false
) {
    val inWindow: List<CheckIn>
        get() = if (openWindow == null) checkIns else checkIns.filter { it.window == openWindow }

    val shown: List<CheckIn>
        get() = inWindow.filter {
            it.student.name.contains(query.trim(), ignoreCase = true) &&
                (!onlyLate || it.status is CheckInStatus.Late)
        }
}

class LectureViewModel(private val lectureId: String) : ViewModel() {
    private val initialLecture = sampleLectures.find { it.id == lectureId } ?: sampleLectures.first()

    private val _uiState = MutableStateFlow(
        LectureUiState(lecture = initialLecture, checkIns = sampleCheckIns)
    )

    val uiState: StateFlow<LectureUiState> = _uiState.asStateFlow()

    fun openWindow(window: Window?) {
        _uiState.update { it.copy(openWindow = window) }
    }

    fun setQuery(query: String) {
        _uiState.update { it.copy(query = query) }
    }

    fun setOnlyLate(onlyLate: Boolean) {
        _uiState.update { it.copy(onlyLate = onlyLate) }
    }

    fun addCheckIn(checkIn: CheckIn) {
        _uiState.update { it.copy(checkIns = it.checkIns + checkIn) }
    }

    init {
        Log.d("Lab8", "ViewModel created: $lectureId")
    }

    override fun onCleared() {
        super.onCleared()
        Log.d("Lab8", "ViewModel cleared: $lectureId")
    }

    // Predict: If _uiState were a public MutableStateFlow, any UI composable could mutate state directly outside the ViewModel, bypassing event logic/validation and making state bugs impossible to trace.
}

