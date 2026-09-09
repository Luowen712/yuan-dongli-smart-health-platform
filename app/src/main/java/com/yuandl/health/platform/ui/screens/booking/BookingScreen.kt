package com.yuandl.health.platform.ui.screens.booking
import com.yuandl.health.platform.ui.theme.AppPalette

import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccessTime
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Directions
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Route
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Storefront
import androidx.compose.material.icons.filled.Train
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.RadioButtonDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import coil.compose.AsyncImage
import com.yuandl.health.platform.data.model.AuthSession
import com.yuandl.health.platform.data.model.Booking
import com.yuandl.health.platform.data.model.BookingStatus
import com.yuandl.health.platform.data.model.StoreInfo
import com.yuandl.health.platform.data.model.StoreSnapshot
import com.yuandl.health.platform.data.model.TherapistAccountType
import com.yuandl.health.platform.data.repository.TherapistBusinessRepository
import com.yuandl.health.platform.navigation.Screen
import com.yuandl.health.platform.ui.components.SectionHeader
import com.yuandl.health.platform.ui.components.Stepper
import com.yuandl.health.platform.ui.components.SurfaceCard
import com.yuandl.health.platform.ui.components.Tag
import com.yuandl.health.platform.ui.components.UiTokens
import java.time.DayOfWeek
import java.time.LocalDate

private enum class BookingJourneyStep {
    HOME,
    STORE_SELECTION,
    CONFIRMATION,
    SUCCESS
}

private val BOOKING_STEPS = listOf("选服务", "选门店/康复师", "选时段", "确认")

private fun bookingStepIndex(step: BookingJourneyStep): Int = when (step) {
    BookingJourneyStep.HOME -> 0
    BookingJourneyStep.STORE_SELECTION -> 1
    BookingJourneyStep.CONFIRMATION -> 3
    BookingJourneyStep.SUCCESS -> BOOKING_STEPS.size
}

@Composable
private fun BookingStepper(currentIndex: Int) {
    SurfaceCard(containerColor = MaterialTheme.colorScheme.surface) {
        Stepper(steps = BOOKING_STEPS, currentIndex = currentIndex)
    }
}

data class DateInfo(
    val date: String,
    val dayOfWeek: String,
    val display: String
)

data class TherapistItem(
    val id: String,
    val name: String,
    val title: String,
    val specialty: String,
    val experience: Int,
    val rating: Float,
    val fee: Double,
    val avatarColor: Color,
    val serviceTypes: List<String>,
    val storeIds: List<String>,
    val accountType: TherapistAccountType,
    val serviceLocationLabel: String
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BookingScreen(
    navController: NavController,
    session: AuthSession
) {
    var step by remember { mutableStateOf(BookingJourneyStep.HOME) }
    var searchQuery by remember { mutableStateOf("") }
    var selectedServiceType by remember { mutableStateOf("线下到店体验") }
    var sortByNearest by remember { mutableStateOf(true) }
    var selectedStore by remember { mutableStateOf<StoreInfo?>(null) }
    var selectedDate by remember { mutableStateOf<DateInfo?>(null) }
    var selectedTimeSlot by remember { mutableStateOf<String?>(null) }
    var selectedTherapist by remember { mutableStateOf<TherapistItem?>(null) }
    var serviceNotes by remember { mutableStateOf("") }
    var createdBooking by remember { mutableStateOf<Booking?>(null) }
    var bookingError by remember { mutableStateOf<String?>(null) }

    val sharedBookings by TherapistBusinessRepository.bookings.collectAsState()
    val serviceTypes = listOf("线下到店体验", "线下康复评估", "1对1康复指导")
    val dates = getNext7Days()
    val timeSlots = getTimeSlots()
    val stores = remember(selectedServiceType, sortByNearest) {
        TherapistBusinessRepository.getStoresForService(selectedServiceType)
            .filter { selectedServiceType in it.serviceTypes }
            .let { list ->
                if (sortByNearest) list.sortedBy { it.distanceKm } else list.sortedByDescending { it.distanceKm }
            }
    }
    val therapists = remember(searchQuery, selectedServiceType, selectedStore) {
        TherapistBusinessRepository.getTherapistsForBooking(
            serviceType = selectedServiceType,
            storeId = selectedStore?.id
        ).map { it.toUiItem(selectedStore?.id) }.filter { therapist ->
            val searchMatched = searchQuery.isBlank() ||
                therapist.name.contains(searchQuery) ||
                therapist.specialty.contains(searchQuery)
            searchMatched
        }
    }
    val pendingSyncCount = remember(sharedBookings, session.userId) {
        sharedBookings.count { it.userId == session.userId && it.status == BookingStatus.PENDING }
    }
    val isSelectedSlotAvailable = remember(sharedBookings, selectedTherapist, selectedDate) {
        val therapistId = selectedTherapist?.id
        val date = selectedDate?.date
        { slot: String ->
            slot != "12:00-13:00" && (therapistId == null || date == null ||
                TherapistBusinessRepository.isTimeSlotAvailable(therapistId, date, slot))
        }
    }

    LaunchedEffect(selectedServiceType) {
        if (selectedStore != null && selectedServiceType !in selectedStore!!.serviceTypes) {
            selectedStore = null
            selectedTherapist = null
        }
    }

    val title = when (step) {
        BookingJourneyStep.HOME -> "线下到店预约"
        BookingJourneyStep.STORE_SELECTION -> "选择服务地点"
        BookingJourneyStep.CONFIRMATION -> "确认订单"
        BookingJourneyStep.SUCCESS -> "预约成功"
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(title, fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = {
                        when (step) {
                            BookingJourneyStep.STORE_SELECTION -> step = BookingJourneyStep.HOME
                            BookingJourneyStep.CONFIRMATION -> step = BookingJourneyStep.HOME
                            BookingJourneyStep.SUCCESS -> navController.popBackStack()
                            BookingJourneyStep.HOME -> navController.popBackStack()
                        }
                    }) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "返回")
                    }
                },
                actions = {
                    if (step == BookingJourneyStep.HOME) {
                        TextButton(onClick = { navController.navigate(Screen.BookingHistory.route) }) {
                            Icon(Icons.Default.History, contentDescription = null)
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("历史预约")
                        }
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background
                )
            )
        }
    ) { innerPadding ->
        when (step) {
            BookingJourneyStep.HOME -> BookingHomeContent(
                innerPadding = innerPadding,
                serviceTypes = serviceTypes,
                selectedServiceType = selectedServiceType,
                onServiceTypeSelected = {
                    selectedServiceType = it
                    selectedTherapist = null
                },
                selectedStore = selectedStore,
                onChooseStore = { step = BookingJourneyStep.STORE_SELECTION },
                nearbyStores = stores.take(2),
                dates = dates,
                selectedDate = selectedDate,
                onDateSelected = {
                    selectedDate = it
                    if (selectedTimeSlot != null && !isSelectedSlotAvailable(selectedTimeSlot!!)) selectedTimeSlot = null
                },
                timeSlots = timeSlots,
                isTimeSlotAvailable = isSelectedSlotAvailable,
                selectedTimeSlot = selectedTimeSlot,
                onTimeSelected = { slot -> if (isSelectedSlotAvailable(slot)) selectedTimeSlot = slot },
                searchQuery = searchQuery,
                onSearchChange = { searchQuery = it },
                therapists = therapists,
                selectedTherapist = selectedTherapist,
                onTherapistSelected = {
                    selectedTherapist = it
                    if (selectedTimeSlot != null && !isSelectedSlotAvailable(selectedTimeSlot!!)) selectedTimeSlot = null
                },
                pendingSyncCount = pendingSyncCount,
                canProceed = selectedDate != null &&
                    selectedTimeSlot != null &&
                    selectedTherapist != null &&
                    (selectedTherapist?.accountType == TherapistAccountType.INDEPENDENT || selectedStore != null),
                onProceed = { step = BookingJourneyStep.CONFIRMATION }
            )

            BookingJourneyStep.STORE_SELECTION -> StoreSelectionContent(
                innerPadding = innerPadding,
                selectedServiceType = selectedServiceType,
                sortByNearest = sortByNearest,
                onSortChanged = { sortByNearest = it },
                stores = stores,
                selectedStore = selectedStore,
                onSelectStore = {
                    selectedStore = it
                    selectedTherapist = null
                    step = BookingJourneyStep.HOME
                }
            )

            BookingJourneyStep.CONFIRMATION -> BookingConfirmationPage(
                innerPadding = innerPadding,
                selectedServiceType = selectedServiceType,
                selectedStore = selectedStore,
                selectedDate = selectedDate,
                selectedTimeSlot = selectedTimeSlot,
                selectedTherapist = selectedTherapist,
                notes = serviceNotes,
                onNotesChange = { serviceNotes = it },
                onConfirm = {
                    val therapist = selectedTherapist ?: return@BookingConfirmationPage
                    val date = selectedDate ?: return@BookingConfirmationPage
                    val timeSlot = selectedTimeSlot ?: return@BookingConfirmationPage
                    runCatching {
                        TherapistBusinessRepository.createBooking(
                            session = session,
                            serviceType = selectedServiceType,
                            therapistId = therapist.id,
                            date = date.date,
                            timeSlot = timeSlot,
                            notes = serviceNotes.ifBlank { null },
                            storeId = selectedStore?.id
                        )
                    }.onSuccess { booking ->
                        bookingError = null
                        createdBooking = booking
                        step = BookingJourneyStep.SUCCESS
                    }.onFailure { error ->
                        bookingError = error.message ?: "\u9884\u7ea6\u63d0\u4ea4\u5931\u8d25\uff0c\u8bf7\u7a0d\u540e\u518d\u8bd5"
                    }
                },
                bookingError = bookingError,
                onDismissError = { bookingError = null }
            )

            BookingJourneyStep.SUCCESS -> BookingSuccessPage(
                innerPadding = innerPadding,
                booking = createdBooking,
                onViewHistory = { navController.navigate(Screen.BookingHistory.route) },
                onBookAgain = {
                    selectedDate = null
                    selectedTimeSlot = null
                    selectedTherapist = null
                    serviceNotes = ""
                    createdBooking = null
                    step = BookingJourneyStep.HOME
                }
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun BookingHomeContent(
    innerPadding: PaddingValues,
    serviceTypes: List<String>,
    selectedServiceType: String,
    onServiceTypeSelected: (String) -> Unit,
    selectedStore: StoreInfo?,
    onChooseStore: () -> Unit,
    nearbyStores: List<StoreInfo>,
    dates: List<DateInfo>,
    selectedDate: DateInfo?,
    onDateSelected: (DateInfo) -> Unit,
    timeSlots: List<String>,
    isTimeSlotAvailable: (String) -> Boolean,
    selectedTimeSlot: String?,
    onTimeSelected: (String) -> Unit,
    searchQuery: String,
    onSearchChange: (String) -> Unit,
    therapists: List<TherapistItem>,
    selectedTherapist: TherapistItem?,
    onTherapistSelected: (TherapistItem) -> Unit,
    pendingSyncCount: Int,
    canProceed: Boolean,
    onProceed: () -> Unit
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize().padding(innerPadding).padding(horizontal = UiTokens.ScreenPadding),
        contentPadding = PaddingValues(bottom = 36.dp),
        verticalArrangement = Arrangement.spacedBy(UiTokens.SectionSpacing)
    ) {
        item { BookingStepper(0) }
        item { ServiceIntroCard(pendingSyncCount, selectedStore, selectedDate, selectedTimeSlot, selectedTherapist) }
        item {
            SectionHeader(title = "\u9009\u62e9\u670d\u52a1", subtitle = "\u9009\u5b9a\u540e\u53ef\u67e5\u770b\u5bf9\u5e94\u7684\u95e8\u5e97\u4e0e\u5eb7\u590d\u5e08")
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(serviceTypes) { type -> BookingChoiceChip(type, selectedServiceType == type) { onServiceTypeSelected(type) } }
            }
        }
        item {
            SectionHeader(title = "\u9009\u62e9\u670d\u52a1\u5730\u70b9", subtitle = "\u95e8\u5e97\u548c\u4e2a\u4f53\u5eb7\u590d\u5e08\u90fd\u53ef\u63d0\u4f9b\u9884\u7ea6")
            if (selectedStore == null) EmptyStorePrompt(onChooseStore) else SelectedStoreSummary(selectedStore, onChooseStore)
        }
        if (nearbyStores.isNotEmpty() && selectedStore == null) {
            item { SectionHeader(title = "\u9644\u8fd1\u95e8\u5e97", subtitle = "\u9009\u62e9\u95e8\u5e97\u540e\u53ef\u67e5\u770b\u66f4\u8be6\u7ec6\u7684\u5230\u5e97\u4fe1\u606f") }
            items(nearbyStores) { store -> StoreCompactCard(store, onChooseStore) }
        }
        item {
            SectionHeader(title = "\u9009\u62e9\u65f6\u6bb5", subtitle = if (selectedDate == null || selectedTimeSlot == null) "\u8bf7\u9009\u62e9\u5230\u5e97\u65e5\u671f\u4e0e\u65f6\u95f4" else "\u5df2\u9009\u62e9\uff1a${selectedDate.dayOfWeek}${selectedDate.display}  $selectedTimeSlot")
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(dates) { date -> DateChip(date, selectedDate == date) { onDateSelected(date) } }
            }
            Spacer(modifier = Modifier.height(10.dp))
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(timeSlots) { slot -> TimeChip(slot, selectedTimeSlot == slot, isTimeSlotAvailable(slot)) { onTimeSelected(slot) } }
            }
        }
        item {
            SectionHeader(title = "\u9009\u62e9\u5eb7\u590d\u5e08", subtitle = if (selectedStore == null) "\u5f53\u524d\u5c55\u793a\u53ef\u72ec\u7acb\u63a5\u5355\u7684\u5eb7\u590d\u5e08" else "\u5df2\u5339\u914d ${selectedStore.name} \u7684\u5eb7\u590d\u5e08")
            if (selectedStore == null) {
                SurfaceCard(containerColor = MaterialTheme.colorScheme.surfaceVariant) {
                    Text("\u5982\u9700\u9884\u7ea6\u95e8\u5e97\u6240\u5c5e\u5eb7\u590d\u5e08\uff0c\u8bf7\u5148\u9009\u62e9\u5230\u5e97\u95e8\u5e97\u3002", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                Spacer(modifier = Modifier.height(10.dp))
            }
            OutlinedTextField(value = searchQuery, onValueChange = onSearchChange, modifier = Modifier.fillMaxWidth(), placeholder = { Text("\u641c\u7d22\u59d3\u540d\u6216\u4e13\u957f") }, singleLine = true, leadingIcon = { Icon(Icons.Default.Search, null) }, shape = RoundedCornerShape(UiTokens.RadiusMd))
        }
        if (therapists.isEmpty()) item {
            SurfaceCard(containerColor = MaterialTheme.colorScheme.surfaceVariant) { Text("\u6682\u65e0\u7b26\u5408\u6761\u4ef6\u7684\u5eb7\u590d\u5e08\uff0c\u53ef\u8c03\u6574\u670d\u52a1\u7c7b\u578b\u6216\u66f4\u6362\u95e8\u5e97\u540e\u518d\u8bd5\u3002", color = MaterialTheme.colorScheme.onSurfaceVariant) }
        } else items(therapists) { therapist -> TherapistCard(therapist, selectedTherapist?.id == therapist.id) { onTherapistSelected(therapist) } }
        item {
            Button(onClick = onProceed, enabled = canProceed, modifier = Modifier.fillMaxWidth().height(UiTokens.ControlHeight), shape = RoundedCornerShape(UiTokens.RadiusMd)) {
                Text(if (canProceed) "\u8fdb\u5165\u8ba2\u5355\u786e\u8ba4" else "\u5b8c\u6210\u9009\u62e9\u540e\u7ee7\u7eed")
            }
        }
    }
}



@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun StoreSelectionContent(
    innerPadding: PaddingValues,
    selectedServiceType: String,
    sortByNearest: Boolean,
    onSortChanged: (Boolean) -> Unit,
    stores: List<StoreInfo>,
    selectedStore: StoreInfo?,
    onSelectStore: (StoreInfo) -> Unit
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize().padding(innerPadding).padding(horizontal = UiTokens.ScreenPadding),
        contentPadding = PaddingValues(bottom = 36.dp),
        verticalArrangement = Arrangement.spacedBy(UiTokens.SectionSpacing)
    ) {
        item { BookingStepper(1) }
        item {
            SurfaceCard(modifier = Modifier.border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(UiTokens.RadiusLg)), containerColor = MaterialTheme.colorScheme.surface) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Surface(modifier = Modifier.size(42.dp), shape = RoundedCornerShape(14.dp), color = MaterialTheme.colorScheme.primaryContainer) {
                        Box(contentAlignment = Alignment.Center) { Icon(Icons.Default.Storefront, null, tint = MaterialTheme.colorScheme.primary) }
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text("\u4e3a\u6b64\u670d\u52a1\u9009\u62e9\u95e8\u5e97", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                        Text(selectedServiceType, color = MaterialTheme.colorScheme.primary, style = MaterialTheme.typography.bodyMedium)
                    }
                }
                Spacer(modifier = Modifier.height(12.dp))
                Text("\u70b9\u51fb\u95e8\u5e97\u53ef\u67e5\u770b\u4f4d\u7f6e\u3001\u8425\u4e1a\u65f6\u95f4\u548c\u5bf9\u5e94\u5eb7\u590d\u5e08\u3002", color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                BookingChoiceChip("\u8ddd\u79bb\u7531\u8fd1\u5230\u8fdc", sortByNearest) { onSortChanged(true) }
                BookingChoiceChip("\u8ddd\u79bb\u7531\u8fdc\u5230\u8fd1", !sortByNearest) { onSortChanged(false) }
            }
        }
        item { Text("\u5171 ${stores.size} \u5bb6\u53ef\u9884\u7ea6\u95e8\u5e97", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.onSurfaceVariant) }
        items(stores) { store ->
            StoreInfoCard(store, Modifier.fillMaxWidth(), true, if (selectedStore?.id == store.id) "\u5df2\u9009\u62e9" else "\u9009\u62e9\u6b64\u95e8\u5e97") { onSelectStore(store) }
        }
    }
}



@Composable
private fun BookingConfirmationPage(
    innerPadding: PaddingValues,
    selectedServiceType: String,
    selectedStore: StoreInfo?,
    selectedDate: DateInfo?,
    selectedTimeSlot: String?,
    selectedTherapist: TherapistItem?,
    notes: String,
    onNotesChange: (String) -> Unit,
    onConfirm: () -> Unit,
    bookingError: String?,
    onDismissError: () -> Unit
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize().padding(innerPadding).padding(horizontal = UiTokens.ScreenPadding),
        contentPadding = PaddingValues(bottom = 36.dp),
        verticalArrangement = Arrangement.spacedBy(UiTokens.SectionSpacing)
    ) {
        item { BookingStepper(3) }
        bookingError?.let { error ->
            item {
                SurfaceCard(
                    modifier = Modifier.border(1.dp, MaterialTheme.colorScheme.error, RoundedCornerShape(UiTokens.RadiusLg)),
                    containerColor = MaterialTheme.colorScheme.errorContainer,
                    onClick = onDismissError
                ) {
                    Text(error, color = MaterialTheme.colorScheme.onErrorContainer, fontWeight = FontWeight.Medium)
                    Spacer(modifier = Modifier.height(6.dp))
                    Text("\u70b9\u51fb\u6b64\u5904\u5173\u95ed\u63d0\u793a", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onErrorContainer)
                }
            }
        }
        item {
            SurfaceCard(modifier = Modifier.border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(UiTokens.RadiusLg)), containerColor = MaterialTheme.colorScheme.surface) {
                Text("\u63d0\u4ea4\u524d\u8bf7\u518d\u6b21\u6838\u5bf9", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                Spacer(modifier = Modifier.height(6.dp))
                Text("\u9884\u7ea6\u63d0\u4ea4\u540e\uff0c\u5eb7\u590d\u5e08\u5c06\u5728\u5e73\u53f0\u4e2d\u786e\u8ba4\u6216\u4e0e\u60a8\u6c9f\u901a\u65f6\u95f4\u3002", color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
        item { BookingReviewCard(selectedServiceType, selectedDate?.date ?: "\u672a\u9009\u62e9", selectedTimeSlot ?: "\u672a\u9009\u62e9", selectedTherapist?.name ?: "\u672a\u9009\u62e9", selectedStore?.name ?: selectedTherapist?.serviceLocationLabel.orEmpty()) }
        if (selectedStore != null) item {
            SectionHeader(title = "\u95e8\u5e97\u4fe1\u606f", subtitle = "\u53ef\u76f4\u63a5\u5bfc\u822a\u6216\u81f4\u7535\u95e8\u5e97")
            StoreInfoCard(selectedStore, Modifier.fillMaxWidth(), false, "") {}
        } else if (selectedTherapist != null) item {
            SurfaceCard(containerColor = MaterialTheme.colorScheme.surfaceVariant) {
                Text("\u4e2a\u4f53\u5eb7\u590d\u5e08\u670d\u52a1", fontWeight = FontWeight.Bold)
                Spacer(modifier = Modifier.height(8.dp))
                Text(selectedTherapist.serviceLocationLabel, color = MaterialTheme.colorScheme.primary)
            }
        }
        item {
            SectionHeader(title = "\u8865\u5145\u8bf4\u660e", subtitle = "\u9009\u586b\uff0c\u4fbf\u4e8e\u5eb7\u590d\u5e08\u63d0\u524d\u51c6\u5907")
            OutlinedTextField(value = notes, onValueChange = onNotesChange, modifier = Modifier.fillMaxWidth(), placeholder = { Text("\u4f8b\u5982\u6b65\u884c\u4e0d\u4fbf\u3001\u9700\u65e0\u969c\u788d\u901a\u9053\u3001\u505c\u8f66\u9700\u6c42\u7b49") }, minLines = 3, shape = RoundedCornerShape(UiTokens.RadiusMd))
        }
        item {
            Button(onClick = onConfirm, modifier = Modifier.fillMaxWidth().height(UiTokens.ControlHeight), shape = RoundedCornerShape(UiTokens.RadiusMd), enabled = selectedDate != null && selectedTimeSlot != null && selectedTherapist != null && (selectedStore != null || selectedTherapist.accountType == TherapistAccountType.INDEPENDENT)) { Text("\u786e\u8ba4\u9884\u7ea6\u5e76\u751f\u6210\u8ba2\u5355") }
        }
    }
}



@Composable
private fun BookingSuccessPage(
    innerPadding: PaddingValues,
    booking: Booking?,
    onViewHistory: () -> Unit,
    onBookAgain: () -> Unit
) {
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(innerPadding)
            .padding(horizontal = UiTokens.ScreenPadding),
        verticalArrangement = Arrangement.spacedBy(UiTokens.SectionSpacing)
    ) {
        item {
            BookingStepper(BOOKING_STEPS.size)
        }
        item {
            SurfaceCard(
                shape = RoundedCornerShape(UiTokens.CardRadius + 4.dp),
                containerColor = MaterialTheme.colorScheme.secondaryContainer
            ) {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Icon(
                        Icons.Default.CheckCircle,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(48.dp)
                    )
                    Text("预约提交成功", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
                    Text(
                        text = "订单号：${booking?.orderCode ?: "--"}",
                        color = MaterialTheme.colorScheme.onSecondaryContainer
                    )
                }
            }
        }
        item {
            SummaryInfoCard(
                entries = listOf(
                    "服务类型" to (booking?.serviceType ?: "--"),
                    "到店时间" to "${booking?.date ?: "--"} ${booking?.timeSlot ?: ""}".trim(),
                    "服务康复师" to (booking?.therapistName ?: "--"),
                    "服务地点" to (booking?.serviceLocationLabel ?: "--"),
                    "订单状态" to (booking?.status?.displayName ?: "--")
                )
            )
        }
        booking?.store?.let { store ->
            item {
                HistoryStoreInfoCard(store)
            }
        }
        item {
            Button(
                onClick = onViewHistory,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("查看历史预约")
            }
        }
        item {
            OutlinedActionButton(
                text = "继续预约其他服务",
                onClick = onBookAgain
            )
        }
        item { Spacer(modifier = Modifier.height(16.dp)) }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BookingHistoryScreen(
    navController: NavController,
    session: AuthSession
) {
    val history by TherapistBusinessRepository.bookings.collectAsState()
    val userHistory = history.filter { it.userId == session.userId }
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("\u5386\u53f2\u9884\u7ea6", fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "\u8fd4\u56de")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.background)
            )
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = UiTokens.ScreenPadding),
            contentPadding = PaddingValues(bottom = 36.dp),
            verticalArrangement = Arrangement.spacedBy(UiTokens.SectionSpacing)
        ) {
            item { BookingHistoryOverview(userHistory) }
            if (userHistory.isEmpty()) {
                item { BookingHistoryEmptyState() }
            } else {
                item {
                    SectionHeader(
                        title = "\u5168\u90e8\u9884\u7ea6",
                        subtitle = "\u70b9\u51fb\u8bb0\u5f55\u53ef\u67e5\u770b\u65f6\u95f4\u3001\u95e8\u5e97\u4e0e\u5bfc\u822a\u4fe1\u606f"
                    )
                }
                items(items = userHistory, key = { it.id }) { booking ->
                    BookingHistoryCard(
                        booking = booking,
                        onClick = { navController.navigate(Screen.BookingDetail.createRoute(booking.id)) }
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BookingDetailScreen(
    navController: NavController,
    bookingId: String,
    session: AuthSession
) {
    val history by TherapistBusinessRepository.bookings.collectAsState()
    val booking = history.find { it.id == bookingId && it.userId == session.userId }
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("\u9884\u7ea6\u8be6\u60c5", fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "\u8fd4\u56de")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.background)
            )
        }
    ) { innerPadding ->
        if (booking == null) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .padding(horizontal = UiTokens.ScreenPadding),
                contentAlignment = Alignment.Center
            ) {
                BookingDetailMissingState()
            }
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .padding(horizontal = UiTokens.ScreenPadding),
                contentPadding = PaddingValues(bottom = 36.dp),
                verticalArrangement = Arrangement.spacedBy(UiTokens.SectionSpacing)
            ) {
                item { BookingDetailStatusHero(booking) }
                item { BookingDetailInfoCard(booking) }
                booking.notes?.takeIf { it.isNotBlank() }?.let { notes ->
                    item {
                        SurfaceCard(
                            modifier = Modifier.border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(UiTokens.RadiusLg)),
                            containerColor = MaterialTheme.colorScheme.surface
                        ) {
                            Text("\u8865\u5145\u8bf4\u660e", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(notes, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                }
                booking.store?.let { store ->
                    item { HistoryStoreInfoCard(store) }
                }
            }
        }
    }
}

@Composable
private fun BookingHistoryOverview(bookings: List<Booking>) {
    val waitingCount = bookings.count { it.status == BookingStatus.PENDING || it.status == BookingStatus.RESCHEDULED }
    val completedCount = bookings.count { it.status == BookingStatus.COMPLETED }
    SurfaceCard(
        modifier = Modifier.border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(UiTokens.RadiusLg)),
        containerColor = MaterialTheme.colorScheme.surface
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(5.dp)) {
                Text("\u4f60\u7684\u590d\u539f\u5b89\u6392", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                Text("\u96c6\u4e2d\u67e5\u770b\u8fd1\u671f\u670d\u52a1\u3001\u9884\u7ea6\u72b6\u6001\u4e0e\u95e8\u5e97\u4fe1\u606f\u3002", color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            Surface(shape = RoundedCornerShape(UiTokens.RadiusMd), color = MaterialTheme.colorScheme.primaryContainer) {
                Column(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(bookings.size.toString(), color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold)
                    Text("\u4e2a\u9884\u7ea6", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onPrimaryContainer)
                }
            }
        }
        if (bookings.isNotEmpty()) {
            Spacer(modifier = Modifier.height(14.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                BookingStatusPill("$waitingCount \u4e2a\u5f85\u5904\u7406", BookingStatus.PENDING)
                BookingStatusPill("$completedCount \u4e2a\u5df2\u5b8c\u6210", BookingStatus.COMPLETED)
            }
        }
    }
}

@Composable
private fun BookingHistoryEmptyState() {
    SurfaceCard(
        modifier = Modifier.border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(UiTokens.RadiusLg)),
        containerColor = MaterialTheme.colorScheme.surface
    ) {
        Box(modifier = Modifier.fillMaxWidth().padding(vertical = 20.dp), contentAlignment = Alignment.Center) {
            Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Surface(modifier = Modifier.size(48.dp), shape = CircleShape, color = MaterialTheme.colorScheme.secondaryContainer) {
                    Box(contentAlignment = Alignment.Center) { Icon(Icons.Default.History, null, tint = MaterialTheme.colorScheme.primary) }
                }
                Text("\u6682\u65e0\u5386\u53f2\u9884\u7ea6", fontWeight = FontWeight.Bold)
                Text("\u5b8c\u6210\u4e00\u6b21\u670d\u52a1\u9884\u7ea6\u540e\uff0c\u8bb0\u5f55\u4f1a\u51fa\u73b0\u5728\u8fd9\u91cc\u3002", color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
    }
}

@Composable
private fun BookingDetailMissingState() {
    SurfaceCard(
        modifier = Modifier.fillMaxWidth().border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(UiTokens.RadiusLg)),
        containerColor = MaterialTheme.colorScheme.surface
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Icon(Icons.Default.History, null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(40.dp))
            Text("\u672a\u627e\u5230\u5bf9\u5e94\u9884\u7ea6", fontWeight = FontWeight.Bold)
            Text("\u8be5\u8bb0\u5f55\u53ef\u80fd\u5df2\u88ab\u66f4\u65b0\u6216\u4e0d\u5c5e\u4e8e\u5f53\u524d\u7528\u6237\u3002", color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

@Composable
private fun BookingDetailStatusHero(booking: Booking) {
    val statusIcon = when (booking.status) {
        BookingStatus.PENDING, BookingStatus.RESCHEDULED -> Icons.Default.AccessTime
        BookingStatus.CONFIRMED, BookingStatus.COMPLETED -> Icons.Default.CheckCircle
        BookingStatus.CANCELLED -> Icons.Default.History
    }
    val iconTint = when (booking.status) {
        BookingStatus.PENDING, BookingStatus.RESCHEDULED, BookingStatus.CONFIRMED -> MaterialTheme.colorScheme.primary
        BookingStatus.COMPLETED -> AppPalette.Success
        BookingStatus.CANCELLED -> MaterialTheme.colorScheme.error
    }
    SurfaceCard(
        modifier = Modifier.border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(UiTokens.RadiusLg)),
        containerColor = MaterialTheme.colorScheme.surface
    ) {
        Row(verticalAlignment = Alignment.Top) {
            Surface(modifier = Modifier.size(46.dp), shape = RoundedCornerShape(UiTokens.RadiusMd), color = MaterialTheme.colorScheme.primaryContainer) {
                Box(contentAlignment = Alignment.Center) { Icon(statusIcon, null, tint = iconTint) }
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(booking.serviceType, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                Text("${booking.date}  ${booking.timeSlot}", color = MaterialTheme.colorScheme.onSurfaceVariant)
                BookingStatusPill(booking.status.displayName, booking.status)
            }
        }
        Spacer(modifier = Modifier.height(14.dp))
        Text("\u8ba2\u5355\u53f7  ${booking.orderCode}", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

@Composable
private fun BookingDetailInfoCard(booking: Booking) {
    SurfaceCard(
        modifier = Modifier.border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(UiTokens.RadiusLg)),
        containerColor = MaterialTheme.colorScheme.surface
    ) {
        Text("\u9884\u7ea6\u4fe1\u606f", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
        Spacer(modifier = Modifier.height(14.dp))
        BookingDetailRow("\u670d\u52a1\u5eb7\u590d\u5e08", booking.therapistName)
        BookingDetailRow("\u670d\u52a1\u5730\u70b9", booking.serviceLocationLabel.ifBlank { booking.store?.name ?: "--" })
        BookingDetailRow("\u63d0\u4ea4\u65f6\u95f4", booking.createdAt)
        BookingDetailRow("\u6700\u8fd1\u66f4\u65b0", booking.updatedAt, isLast = true)
    }
}

@Composable
private fun BookingDetailRow(label: String, value: String, isLast: Boolean = false) {
    Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.Top) {
        Text(label, modifier = Modifier.width(88.dp), color = MaterialTheme.colorScheme.onSurfaceVariant, style = MaterialTheme.typography.bodyMedium)
        Text(value, modifier = Modifier.weight(1f), color = MaterialTheme.colorScheme.onSurface, fontWeight = FontWeight.Medium)
    }
    if (!isLast) Spacer(modifier = Modifier.height(12.dp))
}

@Composable
private fun BookingStatusPill(text: String, status: BookingStatus) {
    val (container, content) = when (status) {
        BookingStatus.PENDING, BookingStatus.RESCHEDULED -> MaterialTheme.colorScheme.primaryContainer to MaterialTheme.colorScheme.primary
        BookingStatus.CONFIRMED -> MaterialTheme.colorScheme.secondaryContainer to AppPalette.Info
        BookingStatus.COMPLETED -> MaterialTheme.colorScheme.tertiaryContainer to AppPalette.Success
        BookingStatus.CANCELLED -> MaterialTheme.colorScheme.errorContainer to MaterialTheme.colorScheme.error
    }
    Surface(shape = RoundedCornerShape(UiTokens.Pill), color = container) {
        Text(text, modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp), style = MaterialTheme.typography.labelMedium, color = content, fontWeight = FontWeight.Bold)
    }
}

@Composable
private fun BookingChoiceChip(label: String, selected: Boolean, onClick: () -> Unit) {
    val scale by animateFloatAsState(if (selected) 1.02f else 1f, animationSpec = spring(), label = "booking_choice_scale")
    Surface(modifier = Modifier.scale(scale).clickable(onClick = onClick).border(1.dp, if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(UiTokens.Pill)), shape = RoundedCornerShape(UiTokens.Pill), color = if (selected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surface) {
        Row(modifier = Modifier.padding(horizontal = 13.dp, vertical = 9.dp), verticalAlignment = Alignment.CenterVertically) {
            if (selected) { Icon(Icons.Default.Check, null, modifier = Modifier.size(16.dp), tint = MaterialTheme.colorScheme.primary); Spacer(modifier = Modifier.width(5.dp)) }
            Text(label, color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface, style = MaterialTheme.typography.labelLarge, fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium)
        }
    }
}

@Composable
private fun SelectedStoreSummary(store: StoreInfo, onChange: () -> Unit) {
    SurfaceCard(modifier = Modifier.border(1.dp, MaterialTheme.colorScheme.primary, RoundedCornerShape(UiTokens.RadiusLg)), containerColor = MaterialTheme.colorScheme.primaryContainer) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Surface(modifier = Modifier.size(40.dp), shape = RoundedCornerShape(13.dp), color = MaterialTheme.colorScheme.surface) { Box(contentAlignment = Alignment.Center) { Icon(Icons.Default.Storefront, null, tint = MaterialTheme.colorScheme.primary) } }
            Spacer(modifier = Modifier.width(10.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text("\u5df2\u9009\u95e8\u5e97", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary)
                Text(store.name, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                Text("${store.distanceKm}km  \u00b7  ${store.businessHours}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onPrimaryContainer)
            }
        }
        TextButton(onClick = onChange, modifier = Modifier.fillMaxWidth()) { Text("\u66f4\u6362\u95e8\u5e97") }
    }
}

@Composable
private fun BookingReviewCard(serviceType: String, date: String, time: String, therapist: String, location: String) {
    SurfaceCard(modifier = Modifier.border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(UiTokens.RadiusLg)), containerColor = MaterialTheme.colorScheme.surface) {
        Text("\u672c\u6b21\u9884\u7ea6", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
        Spacer(modifier = Modifier.height(12.dp))
        listOf("\u670d\u52a1\u7c7b\u578b" to serviceType, "\u9884\u7ea6\u65f6\u95f4" to "$date  $time", "\u5eb7\u590d\u5e08" to therapist, "\u670d\u52a1\u5730\u70b9" to location.ifBlank { "\u5f85\u786e\u8ba4" }).forEachIndexed { index, (label, value) ->
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.Top) {
                Text(label, color = MaterialTheme.colorScheme.onSurfaceVariant, style = MaterialTheme.typography.bodyMedium)
                Spacer(modifier = Modifier.width(20.dp))
                Text(value, modifier = Modifier.weight(1f), color = MaterialTheme.colorScheme.onSurface, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Medium, maxLines = 2, overflow = TextOverflow.Ellipsis)
            }
            if (index < 3) Spacer(modifier = Modifier.height(12.dp))
        }
    }
}

@Composable
private fun ServiceIntroCard(
    pendingSyncCount: Int,
    selectedStore: StoreInfo?,
    selectedDate: DateInfo?,
    selectedTimeSlot: String?,
    selectedTherapist: TherapistItem?
) {
    val completedCount = listOf(selectedStore, selectedDate, selectedTimeSlot, selectedTherapist).count { it != null }
    SurfaceCard(
        modifier = Modifier.animateContentSize().border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(UiTokens.RadiusLg)),
        containerColor = MaterialTheme.colorScheme.surface
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(5.dp)) {
                Text("\u5b89\u6392\u4f60\u7684\u590d\u539f\u65f6\u95f4", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                Text("\u9009\u670d\u52a1\u3001\u5b9a\u5730\u70b9\u3001\u914d\u5eb7\u590d\u5e08\uff0c\u5728\u4e00\u4e2a\u6d41\u7a0b\u5185\u5b8c\u6210\u3002", color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            Surface(shape = RoundedCornerShape(UiTokens.RadiusMd), color = MaterialTheme.colorScheme.primaryContainer) {
                Column(modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("$completedCount/4", color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold)
                    Text("\u5df2\u5b8c\u6210", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onPrimaryContainer)
                }
            }
        }
        if (pendingSyncCount > 0) {
            Spacer(modifier = Modifier.height(14.dp))
            Surface(shape = RoundedCornerShape(UiTokens.RadiusSm), color = MaterialTheme.colorScheme.secondaryContainer) {
                Row(modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp), verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.History, null, modifier = Modifier.size(16.dp), tint = AppPalette.Info)
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("\u6709 $pendingSyncCount \u4e2a\u9884\u7ea6\u7b49\u5f85\u5eb7\u590d\u5e08\u786e\u8ba4", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurface)
                }
            }
        }
    }
}



@Composable
private fun EmptyStorePrompt(onChooseStore: () -> Unit) {
    SurfaceCard(modifier = Modifier.border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(UiTokens.RadiusLg)), containerColor = MaterialTheme.colorScheme.surface) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Surface(modifier = Modifier.size(42.dp), shape = RoundedCornerShape(14.dp), color = MaterialTheme.colorScheme.secondaryContainer) {
                Box(contentAlignment = Alignment.Center) { Icon(Icons.Default.Storefront, null, tint = MaterialTheme.colorScheme.primary) }
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text("\u8fd8\u672a\u9009\u62e9\u95e8\u5e97", fontWeight = FontWeight.Bold)
                Text("\u5148\u67e5\u770b\u8ddd\u79bb\u3001\u8425\u4e1a\u65f6\u95f4\u548c\u4ea4\u901a\u6307\u5f15", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
        Spacer(modifier = Modifier.height(14.dp))
        Button(onClick = onChooseStore, modifier = Modifier.fillMaxWidth().height(UiTokens.ControlHeight), shape = RoundedCornerShape(UiTokens.RadiusMd)) { Text("\u9009\u62e9\u5230\u5e97\u95e8\u5e97") }
    }
}



@Composable
private fun StoreCompactCard(store: StoreInfo, onChooseStore: () -> Unit) {
    Card(modifier = Modifier.border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(UiTokens.RadiusMd)), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface), shape = RoundedCornerShape(UiTokens.RadiusMd)) {
        Row(modifier = Modifier.fillMaxWidth().padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
            Surface(modifier = Modifier.size(36.dp), shape = RoundedCornerShape(12.dp), color = MaterialTheme.colorScheme.primaryContainer) { Box(contentAlignment = Alignment.Center) { Icon(Icons.Default.LocationOn, null, modifier = Modifier.size(19.dp), tint = MaterialTheme.colorScheme.primary) } }
            Spacer(modifier = Modifier.width(10.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(store.name, fontWeight = FontWeight.Bold)
                Text("${store.distanceKm}km  \u00b7  ${store.address}", maxLines = 1, overflow = TextOverflow.Ellipsis, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            TextButton(onClick = onChooseStore) { Text("\u67e5\u770b") }
        }
    }
}



@Composable
private fun SectionTitle(text: String) {
    SectionHeader(title = text)
}

@Composable
private fun DateChip(date: DateInfo, isSelected: Boolean, onClick: () -> Unit) {
    val scale by animateFloatAsState(if (isSelected) 1.03f else 1f, animationSpec = spring(), label = "booking_date_scale")
    Card(
        modifier = Modifier.width(72.dp).scale(scale).clickable(onClick = onClick).border(1.dp, if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(UiTokens.RadiusMd)),
        colors = CardDefaults.cardColors(containerColor = if (isSelected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surface),
        shape = RoundedCornerShape(UiTokens.RadiusMd)
    ) {
        Column(modifier = Modifier.fillMaxWidth().padding(vertical = 10.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            Text(date.dayOfWeek, style = MaterialTheme.typography.labelSmall, color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant)
            Spacer(modifier = Modifier.height(3.dp))
            Text(date.display, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface)
        }
    }
}



@Composable
private fun TimeChip(slot: String, isSelected: Boolean, isAvailable: Boolean, onClick: () -> Unit) {
    val scale by animateFloatAsState(if (isSelected) 1.02f else 1f, animationSpec = spring(), label = "booking_time_scale")
    Card(
        modifier = Modifier.scale(scale).clickable(enabled = isAvailable, onClick = onClick).border(1.dp, if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(UiTokens.RadiusSm)),
        colors = CardDefaults.cardColors(containerColor = when { !isAvailable -> MaterialTheme.colorScheme.surfaceVariant; isSelected -> MaterialTheme.colorScheme.primaryContainer; else -> MaterialTheme.colorScheme.surface }),
        shape = RoundedCornerShape(UiTokens.RadiusSm)
    ) {
        Text(if (isAvailable) slot else "\u5df2\u7ea6\u6ee1", modifier = Modifier.padding(horizontal = 13.dp, vertical = 9.dp), color = when { !isAvailable -> MaterialTheme.colorScheme.onSurfaceVariant; isSelected -> MaterialTheme.colorScheme.primary; else -> MaterialTheme.colorScheme.onSurface }, style = MaterialTheme.typography.labelLarge, fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium)
    }
}



@Composable
private fun TherapistCard(therapist: TherapistItem, isSelected: Boolean, onSelect: () -> Unit) {
    val scale by animateFloatAsState(if (isSelected) 1.01f else 1f, animationSpec = spring(), label = "therapist_select_scale")
    val shape = RoundedCornerShape(UiTokens.RadiusLg)
    Card(
        modifier = Modifier.fillMaxWidth().scale(scale).clickable(onClick = onSelect).border(1.5.dp, if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant, shape),
        colors = CardDefaults.cardColors(containerColor = if (isSelected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surface), shape = shape
    ) {
        Column(modifier = Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(modifier = Modifier.size(54.dp).background(therapist.avatarColor, CircleShape), contentAlignment = Alignment.Center) { Text(therapist.name.take(1), color = Color.White, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleMedium) }
                Spacer(modifier = Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(therapist.name, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleMedium)
                    Text("${therapist.title}  \u00b7  ${therapist.experience}\u5e74\u7ecf\u9a8c", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.Star, null, tint = AppPalette.Star, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(String.format("%.1f", therapist.rating), style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
                        Spacer(modifier = Modifier.width(10.dp))
                        Text("\u00a5${therapist.fee.toInt()}/\u6b21", color = MaterialTheme.colorScheme.primary, style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
                    }
                }
                if (isSelected) Surface(modifier = Modifier.size(28.dp), shape = CircleShape, color = MaterialTheme.colorScheme.primary) { Box(contentAlignment = Alignment.Center) { Icon(Icons.Default.Check, null, tint = MaterialTheme.colorScheme.onPrimary, modifier = Modifier.size(18.dp)) } }
                else RadioButton(false, onSelect, colors = RadioButtonDefaults.colors(selectedColor = MaterialTheme.colorScheme.primary))
            }
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                therapist.specialty.split(Regex("[/\u3001]")).map { it.trim() }.filter { it.isNotBlank() }.take(2).forEach { kw -> Tag("#$kw", containerColor = MaterialTheme.colorScheme.surfaceVariant, contentColor = MaterialTheme.colorScheme.onSurfaceVariant) }
                Tag("\u53ef\u7ea6", containerColor = MaterialTheme.colorScheme.tertiaryContainer, contentColor = AppPalette.Success)
            }
            Text("${therapist.accountType.displayName}  \u00b7  ${therapist.serviceLocationLabel}", maxLines = 1, overflow = TextOverflow.Ellipsis, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.primary)
        }
    }
}



@Composable
private fun StoreInfoCard(store: StoreInfo, modifier: Modifier, showSelectButton: Boolean, actionLabel: String, onActionClick: () -> Unit) {
    val context = LocalContext.current
    val shape = RoundedCornerShape(UiTokens.RadiusLg)
    Card(modifier = modifier.border(1.dp, MaterialTheme.colorScheme.outlineVariant, shape), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface), shape = shape) {
        Column(modifier = Modifier.fillMaxWidth()) {
            AsyncImage(model = store.imageUrl, contentDescription = store.name, modifier = Modifier.fillMaxWidth().height(if (showSelectButton) 132.dp else 104.dp))
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(store.name, modifier = Modifier.weight(1f), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    Surface(shape = RoundedCornerShape(UiTokens.Pill), color = MaterialTheme.colorScheme.primaryContainer) { Text("${store.distanceKm}km", modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp), style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold) }
                }
                AddressRow(store.address) { openNavigation(context, store) }
                IconTextRow(Icons.Default.AccessTime, store.businessHours)
                IconTextRow(Icons.Default.Train, store.trafficGuide)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedActionButton("\u5bfc\u822a", Modifier.weight(1f), Icons.Default.Directions) { openNavigation(context, store) }
                    OutlinedActionButton("\u81f4\u7535", Modifier.weight(1f), Icons.Default.Call) { dialStore(context, store.phone) }
                }
                if (showSelectButton) Button(onActionClick, modifier = Modifier.fillMaxWidth().height(UiTokens.ControlHeight), shape = RoundedCornerShape(UiTokens.RadiusMd)) { Text(actionLabel) }
                else if (actionLabel.isNotBlank()) TextButton(onActionClick, modifier = Modifier.fillMaxWidth()) { Text(actionLabel) }
            }
        }
    }
}



@Composable
private fun AddressRow(text: String, onClick: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(Icons.Default.LocationOn, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
        Spacer(modifier = Modifier.width(8.dp))
        Text(text, modifier = Modifier.weight(1f), color = MaterialTheme.colorScheme.primary)
        Icon(Icons.Default.Route, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
    }
}

@Composable
private fun IconTextRow(icon: androidx.compose.ui.graphics.vector.ImageVector, text: String) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Icon(icon, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant)
        Spacer(modifier = Modifier.width(8.dp))
        Text(text, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

@Composable
private fun SummaryInfoCard(entries: List<Pair<String, String>>) {
    Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            entries.forEach { (label, value) ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(label, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Text(value, fontWeight = FontWeight.Medium)
                }
            }
        }
    }
}

@Composable
private fun BookingHistoryCard(booking: Booking, onClick: () -> Unit) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Text("订单号 ${booking.orderCode}", fontWeight = FontWeight.Bold)
            Text("${booking.serviceType} · ${booking.date} ${booking.timeSlot}")
            Text("康复师：${booking.therapistName}")
            Text("服务地点：${booking.serviceLocationLabel.ifBlank { booking.store?.name ?: "--" }}")
            Text("状态：${booking.status.displayName}", color = MaterialTheme.colorScheme.primary)
        }
    }
}

@Composable
private fun HistoryStoreInfoCard(store: StoreSnapshot) {
    val context = LocalContext.current
    Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Text("门店信息", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            Text(store.name, fontWeight = FontWeight.Bold)
            AddressRow(text = store.address, onClick = {
                openNavigation(context, store.address, store.name)
            })
            IconTextRow(Icons.Default.AccessTime, store.businessHours)
            IconTextRow(Icons.Default.Call, store.phone)
            IconTextRow(Icons.Default.Train, store.trafficGuide)
        }
    }
}

@Composable
private fun OutlinedActionButton(
    text: String,
    modifier: Modifier = Modifier,
    icon: androidx.compose.ui.graphics.vector.ImageVector? = null,
    onClick: () -> Unit
) {
    TextButton(onClick = onClick, modifier = modifier) {
        if (icon != null) {
            Icon(icon, contentDescription = null)
            Spacer(modifier = Modifier.width(6.dp))
        }
        Text(text)
    }
}

private fun openNavigation(context: Context, store: StoreInfo) {
    val uri = Uri.parse("geo:${store.latitude},${store.longitude}?q=${Uri.encode(store.name)}")
    val intent = Intent(Intent.ACTION_VIEW, uri)
    runCatching { context.startActivity(intent) }
        .recoverCatching { openNavigation(context, store.address, store.name) }
}

private fun openNavigation(context: Context, address: String, storeName: String) {
    val query = Uri.encode("$storeName $address")
    val uri = Uri.parse("geo:0,0?q=$query")
    val intent = Intent(Intent.ACTION_VIEW, uri)
    try {
        context.startActivity(intent)
    } catch (_: ActivityNotFoundException) {
    }
}

private fun dialStore(context: Context, phone: String) {
    val intent = Intent(Intent.ACTION_DIAL, Uri.parse("tel:$phone"))
    runCatching { context.startActivity(intent) }
}

fun getNext7Days(today: LocalDate = LocalDate.now()): List<DateInfo> =
    (0L..6L).map { offset ->
        val date = today.plusDays(offset)
        DateInfo(
            date = date.toString(),
            dayOfWeek = date.dayOfWeek.toChineseWeekday(),
            display = "${date.dayOfMonth}\u65e5"
        )
    }

private fun DayOfWeek.toChineseWeekday(): String = when (this) {
    DayOfWeek.MONDAY -> "\u5468\u4e00"
    DayOfWeek.TUESDAY -> "\u5468\u4e8c"
    DayOfWeek.WEDNESDAY -> "\u5468\u4e09"
    DayOfWeek.THURSDAY -> "\u5468\u56db"
    DayOfWeek.FRIDAY -> "\u5468\u4e94"
    DayOfWeek.SATURDAY -> "\u5468\u516d"
    DayOfWeek.SUNDAY -> "\u5468\u65e5"
}

fun getTimeSlots(): List<String> {
    return listOf(
        "09:00-09:30",
        "09:30-10:00",
        "10:00-10:30",
        "10:30-11:00",
        "11:00-11:30",
        "12:00-13:00",
        "14:00-14:30",
        "14:30-15:00",
        "15:00-15:30",
        "15:30-16:00"
    )
}

private fun com.yuandl.health.platform.data.model.TherapistDirectoryProfile.toUiItem(selectedStoreId: String? = null): TherapistItem {
    return TherapistItem(
        id = id,
        name = name,
        title = title,
        specialty = specialty,
        experience = experience,
        rating = rating,
        fee = fee,
        avatarColor = parseHexColor(avatarHex),
        serviceTypes = serviceTypes,
        storeIds = boundStoreIds,
        accountType = accountType,
        serviceLocationLabel = if (accountType == TherapistAccountType.STORE_BOUND) {
            (selectedStoreId?.takeIf { it in boundStoreIds } ?: boundStoreIds.firstOrNull())?.let { storeId ->
                TherapistBusinessRepository.getStoresByIds(listOf(storeId)).firstOrNull()?.name
            }.orEmpty()
        } else {
            independentServiceLabel.orEmpty()
        }
    )
}

private fun parseHexColor(value: String): Color {
    return runCatching { Color(android.graphics.Color.parseColor(value)) }
        .getOrDefault(AppPalette.Info)
}
