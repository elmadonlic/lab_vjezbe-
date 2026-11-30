package ba.untz.attendance1

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import ba.untz.attendance1.ui.theme.Attendance1Theme
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.ui.res.painterResource
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.ui.Alignment
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import android.content.res.Configuration
import androidx.compose.material3.Surface
import androidx.compose.ui.graphics.Color
import android.util.Log
import androidx.compose.material3.Button
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Checkbox
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Slider
import androidx.compose.material3.Switch
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import kotlin.math.roundToInt

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        Log.d("Lab6", "Activity onCreate")
        enableEdgeToEdge()
        setContent {
            Attendance1Theme {
                LaunchedEffect(Unit) {
                    val students = Network.api.getStudents()
                    Log.d("Lab7", "Test: ${students.size} students, first: ${students.first().name}")
                }
                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    AppNavigation(modifier = Modifier.padding(innerPadding))
                }
            }
        }
    }
    override fun onStart() {
        super.onStart()
        Log.d("Lab6", "Activity onStart")
    }

    override fun onResume() {
        super.onResume()
        Log.d("Lab6", "Activity onResume")
    }

    override fun onPause() {
        super.onPause()
        Log.d("Lab6", "Activity onPause")
    }

    override fun onStop() {
        super.onStop()
        Log.d("Lab6", "Activity onStop")
    }
    override fun onDestroy() {
        super.onDestroy()
        Log.d("Lab6", "Activity onDestroy")
    }
}
/*
Stanje                        | Gdje zivi                  | Home + povratak | Rotacija
------------------------------|----------------------------|-----------------|---------
otvoreni prozor, pretraga     | LectureViewModel           | ostaje          | ostaje
Tarikova rucna prijava        | LectureViewModel           | ostaje          | ostaje
nacrt forme (upisan index)    | rememberSaveable u formi   | ostaje          | ostaje
otvorena kartica              | remember u kartici         | ostaje          | gubi se (resetuje se)
*/

/*
prvi slucaj:
predvidjanje i stvarni Logcat:
Activity onPause -> Activity onStop -> (povratak) -> Activity onStart -> Activity onResume
(Nema onDestroy ni onCreate, niti ViewModel created/cleared, jer aktivnost ostaje u memoriji.)

drugi slucaj:
Predvidjanje i stvarni Logcat:
Activity onPause -> Activity onStop -> Activity onDestroy -> Activity onCreate -> Activity onStart -> Activity onResume
(Nema ViewModel cleared ni novog ViewModel created, jer ViewModel prezivljava rotaciju.)

treci slucaj:
Predvidjanje i stvarni Logcat:
- Prvi Back (povratak na listu): ViewModel cleared: RMAS-5 (Activity ostaje u onResume)
- Drugi Back (izlaz iz aplikacije): Activity onPause -> Activity onStop -> Activity onDestroy

 */
@Composable
fun CheckInRow(
    checkIn: CheckIn,
    modifier: Modifier = Modifier
) {

    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(all = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {

        Box {
            Avatar(initials = checkIn.student.initials())
            if (checkIn.status is CheckInStatus.Late) {
                Box(
                    modifier = Modifier
                        .size(10.dp)
                        .background(
                            color = MaterialTheme.colorScheme.error,
                            shape = CircleShape
                        )
                        .align(Alignment.BottomEnd)
                )
            }
        }

        Spacer(modifier = Modifier.width(12.dp))

        Column(
            modifier = Modifier.weight(1f)
        ) {
            Text(
                text = checkIn.student.name,
                style = MaterialTheme.typography.titleMedium
            )
            Spacer(modifier = Modifier.height(4.dp))
            StatusBadge(status = checkIn.status)
        }


        Text(
            text = checkIn.timeText(),
            style = MaterialTheme.typography.bodyMedium
        )
    }
}




@Preview(name = "On time", showBackground = true)
@Composable
fun CheckInCardOnTimePreview() {
    Attendance1Theme {
        CheckInRow(checkIn = sampleCheckIns[0])
    }
}

@Preview(name = "Late", showBackground = true)
@Composable
fun CheckInCardLatePreview() {
    Attendance1Theme {
        CheckInRow(checkIn = sampleCheckIns[1])
    }
}


@Preview(name = "Absent", showBackground = true)
@Composable
fun CheckInCardAbsentPreview() {
    Attendance1Theme {
        CheckInRow(checkIn = sampleCheckIns[4])
    }
}

@Composable
fun AttendanceSummary(
    checkIns: List<CheckIn>,
    modifier: Modifier = Modifier
) {
    val onTimeCount = checkIns.count { it.status is CheckInStatus.OnTime }
    val lateCount = checkIns.count { it.status is CheckInStatus.Late }
    val absentCount = checkIns.count { it.status is CheckInStatus.Absent }

    Text(
        text = "On time: $onTimeCount · Late: $lateCount · Absent: $absentCount",
        modifier = modifier
    )
}

@Preview(showBackground = true)
@Composable
fun AttendanceSummaryPreview() {
    AttendanceSummary(checkIns = sampleCheckIns)
}

@Preview(showBackground = true)
@Composable
fun AttendanceSummaryMiddlePreview() {
    AttendanceSummary(
        checkIns = sampleCheckIns.filter { it.window == Window.MIDDLE }
    )
}

@Composable
fun Avatar(
    initials: String,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .size(40.dp)
            .background(
                color = MaterialTheme.colorScheme.primary,
                shape = CircleShape
            ),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = initials,
            color = MaterialTheme.colorScheme.onPrimary,
            style = MaterialTheme.typography.titleMedium
        )
    }
}

@Composable
fun StatusBadge(
    status: CheckInStatus,
    modifier: Modifier = Modifier
) {
    Text(
        text = status.label(),
        modifier = modifier
            .clip(MaterialTheme.shapes.small)
            .background(MaterialTheme.colorScheme.errorContainer)
            .padding(horizontal = 8.dp, vertical = 2.dp),
        color = status.color(),
        style = MaterialTheme.typography.labelMedium
    )
}

@Composable
fun CheckInStatus.color(): Color {
    return when (this) {
        is CheckInStatus.OnTime -> MaterialTheme.colorScheme.primary
        is CheckInStatus.Late -> MaterialTheme.colorScheme.error
        is CheckInStatus.Absent -> MaterialTheme.colorScheme.outline
    }
}
@Preview(name = "Light", showBackground = true)
@Preview(
    name = "Dark",
    showBackground = true,
    uiMode = Configuration.UI_MODE_NIGHT_YES
)
@Composable
fun CheckInRowPreview() {
    Attendance1Theme {
        Surface {
            CheckInRow(checkIn = sampleCheckIns[1])
        }
    }
}
@Composable
fun WindowControls(
    modifier: Modifier = Modifier
) {
    var openWindow by remember { mutableStateOf<Window?>(null) }

    Column(modifier = modifier.padding(16.dp)) {
        Text(
            text = "Open: ${openWindow?.name?.lowercase() ?: "none"}",
            style = MaterialTheme.typography.titleMedium
        )

        Spacer(modifier = Modifier.height(8.dp))

        Row {
            Window.entries.forEach { w ->
                Button(
                    onClick = {
                        openWindow = if (openWindow == w) null else w
                        Log.d("RMAS", "now: ${openWindow?.name?.lowercase() ?: "none"}")
                    },
                    enabled = openWindow != w,
                    modifier = Modifier.padding(end = 8.dp)
                ) {
                    Text(text = w.name.lowercase())
                }
            }
        }
    }
}
@Composable
fun CheckInCard(
    checkIn: CheckIn,
    allCheckIns: List<CheckIn>,
    modifier: Modifier = Modifier
) {
    var expanded by rememberSaveable { mutableStateOf(false) }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .clickable { expanded = !expanded }
    ) {
        CheckInRow(checkIn = checkIn)

        if (expanded) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 64.dp, top = 4.dp, bottom = 8.dp)
            ) {
                val studentCheckIns = sampleCheckIns.filter { it.student == checkIn.student }

                studentCheckIns.forEach { item ->

                    Text(
                        text = "${item.window.name.lowercase()}: ${item.status.label()}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(vertical = 2.dp)
                    )
                }
            }
        }
    }
}

@Composable
fun WindowControls(
    openWindow: Window?,
    onOpen: (Window?) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier.padding(16.dp)) {
        Text(
            text = "Open: ${openWindow?.name?.lowercase() ?: "none"}",
            style = MaterialTheme.typography.titleMedium
        )

        Spacer(modifier = Modifier.height(8.dp))

        Row {
            Window.entries.forEach { w ->
                Button(
                    onClick = {
                        val nextWindow = if (openWindow == w) null else w
                        onOpen(nextWindow)
                    },
                    enabled = openWindow != w,
                    modifier = Modifier.padding(end = 8.dp)
                ) {
                    Text(text = w.name.lowercase())
                }
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun WindowControlsMiddlePreview() {
    Attendance1Theme {
        WindowControls(
            openWindow = Window.MIDDLE,
            onOpen = {}
        )
    }
}

@Composable
fun SearchField(
    query: String,
    onQueryChange: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    OutlinedTextField(
        value = query,
        onValueChange = onQueryChange,
        label = { Text("Search student") },
        placeholder = { Text("e.g. Amir") },
        singleLine = true,
        modifier = modifier.fillMaxWidth()
    )
}

@Preview(showBackground = true)
@Composable
fun SearchFieldPreview() {
    Attendance1Theme {
        SearchField(
            query = "ami",
            onQueryChange = {}
        )
    }
}
@Composable
fun LateOnlySwitch(
    onlyLate: Boolean,
    onOnlyLateChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .toggleable(
                value = onlyLate,
                role = Role.Switch,
                onValueChange = onOnlyLateChange
            ),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = "Only late",
            modifier = Modifier.weight(1f)
        )
        Switch(
            checked = onlyLate,
            onCheckedChange = null
        )
    }
}
@Preview(showBackground = true)
@Composable
fun LateOnlySwitchOnPreview() {
    Attendance1Theme {
        LateOnlySwitch(
            onlyLate = true,
            onOnlyLateChange = {}
        )
    }
}

@Preview(showBackground = true)
@Composable
fun LateOnlySwitchOffPreview() {
    Attendance1Theme {
        LateOnlySwitch(
            onlyLate = false,
            onOnlyLateChange = {}
        )
    }
}

// Kad bi svako radio dugme u forEach imalo svoj lokalni var selected by remember {mutableStateOf(false)},
// svako dugme bi pamtilo svoje stanje neovisno od ostalih,
// pa to vise ne bi bila radio grupa vec bi se ponasalo kao vise checkboxova.
@Composable
fun StatusPicker(
    selected: StatusKind,
    onSelect: (StatusKind) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier.selectableGroup()) {
        StatusKind.entries.forEach { kind ->
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .selectable(
                        selected = (kind == selected),
                        onClick = { onSelect(kind) },
                        role = Role.RadioButton
                    ),
                verticalAlignment = Alignment.CenterVertically
            ) {
                RadioButton(
                    selected = (kind == selected),
                    onClick = null
                )
                Text(text = kind.label)
            }
        }
    }
}
@Preview(showBackground = true)
@Composable
fun StatusPickerPreview() {
    Attendance1Theme {
        StatusPicker(
            selected = StatusKind.LATE,
            onSelect = {}
        )
    }
}


//Za korak od 5 min treba steps = 10 jer imamo 12 brojeva (5, 10, 15... 60), a steps broji samo izmedju pocetka i kraja.
// AKo steps = 12 bilo bi 14 tackica pa korak ne bi bio po 5 minuta nego decimalan broj.
@Composable
fun LateMinutesSlider(
    minutes: Int,
    onMinutesChange: (Int) -> Unit,
    enabled: Boolean,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier) {
        Text(
            text = if (enabled) "Late: $minutes min" else "Late: -"
        )
        Slider(
            value = minutes.toFloat(),
            onValueChange = { onMinutesChange(it.roundToInt()) },
            valueRange = 5f..60f,
            steps = 10,
            enabled = enabled
        )
    }
}
@Preview(showBackground = true)
@Composable
fun LateMinutesSliderEnabledPreview() {
    Attendance1Theme {
        LateMinutesSlider(
            minutes = 15,
            onMinutesChange = {},
            enabled = true
        )
    }
}

@Preview(showBackground = true)
@Composable
fun LateMinutesSliderDisabledPreview() {
    Attendance1Theme {
        LateMinutesSlider(
            minutes = 15,
            onMinutesChange = {},
            enabled = false
        )
    }
}
@Composable
fun ManualCheckInForm(
    window: Window,
    existing: List<CheckIn>,
    onSave: (CheckIn) -> Unit,
    modifier: Modifier = Modifier
) {
    var index by rememberSaveable { mutableStateOf("") }
    var name by rememberSaveable { mutableStateOf("") }
    var statusKind by rememberSaveable { mutableStateOf(StatusKind.ON_TIME) }
    var lateMinutes by rememberSaveable { mutableStateOf(5) }
    var confirmed by rememberSaveable { mutableStateOf(false) }

    val indexValid = Regex("IB\\d{3}").matches(index)
    val nameValid = name.trim().contains(" ")
    val formValid = indexValid && nameValid && confirmed

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Text(
            text = "Manual check-in · ${window.name.lowercase()}",
            style = MaterialTheme.typography.titleMedium
        )

        OutlinedTextField(
            value = index,
            onValueChange = { index = it.uppercase() },
            label = { Text("Index") },
            isError = index.isNotEmpty() && !indexValid,
            supportingText = { Text("Format: IB + 3 digits") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )

        OutlinedTextField(
            value = name,
            onValueChange = { name = it },
            label = { Text("First and last name") },
            isError = name.isNotEmpty() && !nameValid,
            supportingText = { Text("e.g. Tarik Hodžić") },
            keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Words),
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )

        StatusPicker(
            selected = statusKind,
            onSelect = { statusKind = it }
        )

        LateMinutesSlider(
            minutes = lateMinutes,
            onMinutesChange = { lateMinutes = it },
            enabled = (statusKind == StatusKind.LATE)
        )

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .toggleable(
                    value = confirmed,
                    onValueChange = { confirmed = it },
                    role = Role.Checkbox
                ),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Checkbox(
                checked = confirmed,
                onCheckedChange = null
            )
            Text(text = "Confirmed in person")
        }

        Button(
            onClick = {
                val mins = when (statusKind) {
                    StatusKind.ON_TIME -> window.startMinutes()
                    StatusKind.LATE -> window.startMinutes() + lateMinutes
                    StatusKind.ABSENT -> 0
                }
                val newCheckIn = CheckIn(
                    student = Student(id = index.trim(), name = name.trim()),
                    window = window,
                    minutes = mins,
                    status = statusKind.toStatus(lateMinutes)
                )
                onSave(newCheckIn)

                index = ""
                name = ""
                statusKind = StatusKind.ON_TIME
                lateMinutes = 5
                confirmed = false
            },
            enabled = formValid
        ) {
            Text("Add check-in")
        }
    }
}

// Poslije rotacije ne ostaje nista (ni otvoreni prozor ni Tarikova prijava).
// Ne mozemo jednostavno sve staviti u rememberSaveable jer on sluzi samo za male, jednostavne podatke  dok slozene klase  ne mogu se tako cuvati.
//Sa rememberSaveable nakon rotacije ostaje dodana prijava dok pri koristenju
//remember prijava koju unesem je tu do okretanja ekrana nakon toga nestaje
@Composable
fun ProfessorScreen(
    state: LectureUiState,
    onOpen: (Window?) -> Unit,
    onQueryChange: (String) -> Unit,
    onOnlyLateChange: (Boolean) -> Unit,
    onSave: (CheckIn) -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier.fillMaxSize(),
        color = MaterialTheme.colorScheme.background
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(16.dp)
        ) {
            Text(
                text = "Lecture ${state.lecture.number} · ${state.lecture.title}",
                style = MaterialTheme.typography.titleLarge
            )

            Spacer(modifier = Modifier.height(12.dp))

            WindowControls(
                openWindow = state.openWindow,
                onOpen = onOpen
            )

            Spacer(modifier = Modifier.height(16.dp))

            //pisemo checkIns = checkIns + it jer Compose pravi ekran ponovo samo kad dobije novu listu,
            //dok sa checkIns.add(it) ostaje ista lista pa Compose ne bi primijetio promjenu

            if (state.openWindow == null) {

            } else {
                AttendanceSummary(
                    checkIns = state.inWindow
                )

                // kada pokusavam pisati unutar search-a na emulatoru nije moguce unijeti teskt dok je OnQueryChange prazan
                SearchField(
                    query = state.query,
                    onQueryChange = onQueryChange
                )

                LateOnlySwitch(
                    onlyLate = state.onlyLate,
                    onOnlyLateChange = onOnlyLateChange
                )

                Spacer(modifier = Modifier.height(16.dp))

                // pretpostavka: ako u pretrazivac ukucam s pretpostavljam da ce mi ispisati samo dvije kartice Faris i Selma
                // dok Hedija u svom prezimenu ne sadrzi s vec š s toga ne bi trebalo da se pojavi ta kartica
                if (state.shown.isEmpty()) {
                    Text(
                        text = "No check-ins match the filter",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                } else {
                    Column(
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        state.shown.forEach { checkIn ->
                            CheckInCard(
                                checkIn = checkIn,
                                allCheckIns = state.checkIns
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                ManualCheckInForm(
                    window = state.openWindow,
                    existing = state.checkIns,
                    onSave = onSave
                )
            }
        }
    }
}


//pretpostavka: nakon rotacije ostaje sve na ekranu  jer sve te podatke sada cuva LectureViewModel koji prezivljava rotaciju.
// U Logcatu ce biti samo jedan red ne kreira se novi model vec se samo vraca isti ViewModel.


@Composable
fun ProfessorRoute(
    lectureId: String,
    modifier: Modifier = Modifier
)
{
    val vm: LectureViewModel = viewModel { LectureViewModel(lectureId) }
    val state by vm.uiState.collectAsStateWithLifecycle()

    ProfessorScreen(
        state = state,
        onOpen = { vm.openWindow(it) },
        onQueryChange = { vm.setQuery(it) },
        onOnlyLateChange = { vm.setOnlyLate(it) },
        onSave = { vm.addCheckIn(it) },
        modifier = modifier
    )
}
@Preview(showBackground = true)
@Composable
fun ProfessorScreenClosedPreview() {
    ProfessorScreen(
        state = LectureUiState(
            lecture = sampleLectures.last(),
            checkIns = sampleCheckIns
        ),
        onOpen = {},
        onQueryChange = {},
        onOnlyLateChange = {},
        onSave = {}
    )
}

@Preview(showBackground = true)
@Composable
fun ProfessorScreenMiddleOnlyLatePreview() {
    ProfessorScreen(
        state = LectureUiState(
            lecture = sampleLectures.last(),
            openWindow = Window.MIDDLE,
            checkIns = sampleCheckIns,
            onlyLate = true
        ),
        onOpen = {},
        onQueryChange = {},
        onOnlyLateChange = {},
        onSave = {}
    )
}