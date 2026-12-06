package com.example.courtmate.ui.customer

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.courtmate.R
import com.example.courtmate.data.model.CourtReview
import com.example.courtmate.data.repository.CourtMateRepository

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CustomerDashboardScreen(
    onNavigateToCourtList: () -> Unit,
    onNavigateToCourtDetail: (String) -> Unit,
    onNavigateToHistory: () -> Unit,
    onNavigateToNotifications: () -> Unit,
    onNavigateToProfile: () -> Unit,
    onNavigateToPayment: (String) -> Unit = {},
    onLogout: () -> Unit
) {
    val user by CourtMateRepository.currentUser.collectAsState()
    val courts by CourtMateRepository.courts.collectAsState()
    val bookings by CourtMateRepository.bookings.collectAsState()
    val notifications by CourtMateRepository.notifications.collectAsState()

    val userBookings = bookings.filter { it.userId == user?.uid }
    val userNotifications = notifications.filter { it.userId == user?.uid }
    val unreadNotifsCount = userNotifications.count { !it.isRead }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Surface(
                            shape = CircleShape,
                            color = MaterialTheme.colorScheme.primaryContainer,
                            modifier = Modifier.size(40.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Text("🏸", fontSize = 20.sp)
                            }
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Column {
                            Text("Halo, ${user?.name ?: "Pelanggan"} 👋", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                            Text("Siap smash hari ini?", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                },
                actions = {
                    IconButton(onClick = onNavigateToNotifications) {
                        BadgedBox(
                            badge = {
                                if (unreadNotifsCount > 0) {
                                    Badge { Text("$unreadNotifsCount") }
                                }
                            }
                        ) {
                            Icon(Icons.Default.Notifications, contentDescription = "Notifikasi")
                        }
                    }
                    IconButton(onClick = onNavigateToProfile) {
                        Icon(Icons.Default.Person, contentDescription = "Profil")
                    }
                }
            )
        },
        bottomBar = {
            NavigationBar {
                NavigationBarItem(
                    icon = { Icon(Icons.Default.Home, contentDescription = "Home") },
                    label = { Text("Beranda") },
                    selected = true,
                    onClick = {}
                )
                NavigationBarItem(
                    icon = { Icon(Icons.Default.List, contentDescription = "Riwayat") },
                    label = { Text("Riwayat") },
                    selected = false,
                    onClick = onNavigateToHistory
                )
                NavigationBarItem(
                    icon = { Icon(Icons.Default.AccountCircle, contentDescription = "Profil") },
                    label = { Text("Profil") },
                    selected = false,
                    onClick = onNavigateToProfile
                )
            }
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Banner Hero Card
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Column(modifier = Modifier.padding(20.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("CourtMate Arena 🏆", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onPrimaryContainer)
                            AssistChip(
                                onClick = {},
                                label = { Text("Promo 20%") }
                            )
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = "Temukan & booking lapangan badminton berkualitas tinggi dengan standar turnamen internasional.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.9f)
                        )
                        Spacer(modifier = Modifier.height(14.dp))
                        Button(
                            onClick = onNavigateToCourtList,
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Icon(Icons.Default.Search, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Jelajahi Lapangan")
                        }
                    }
                }
            }

            // Quick Status Card
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Card(
                        modifier = Modifier.weight(1f).clickable { onNavigateToHistory() },
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer),
                        shape = RoundedCornerShape(14.dp)
                    ) {
                        Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.DateRange, contentDescription = null, tint = MaterialTheme.colorScheme.onSecondaryContainer)
                            Spacer(modifier = Modifier.width(12.dp))
                            Column {
                                Text("Total Booking", style = MaterialTheme.typography.labelMedium)
                                Text("${userBookings.size}", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                            }
                        }
                    }

                    Card(
                        modifier = Modifier.weight(1f).clickable { onNavigateToNotifications() },
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.tertiaryContainer),
                        shape = RoundedCornerShape(14.dp)
                    ) {
                        Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.Notifications, contentDescription = null, tint = MaterialTheme.colorScheme.onTertiaryContainer)
                            Spacer(modifier = Modifier.width(12.dp))
                            Column {
                                Text("Pesan Baru", style = MaterialTheme.typography.labelMedium)
                                Text("$unreadNotifsCount", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }

            // Lapangan Rekomendasi Section Header
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Lapangan Populer", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                    TextButton(onClick = onNavigateToCourtList) {
                        Text("Lihat Semua")
                    }
                }
            }

            // Lapangan Cards dengan Background Transparan
            items(courts) { court ->
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onNavigateToCourtDetail(court.id) },
                    shape = RoundedCornerShape(16.dp),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                ) {
                    Box(modifier = Modifier.fillMaxWidth()) {
                        CourtCardBackground(courtType = court.type, alpha = 0.25f)
                        Column(modifier = Modifier.padding(16.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(court.name, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                                SuggestionChip(
                                    onClick = {},
                                    label = { Text("⭐ ${court.rating} (${court.reviewCount})") }
                                )
                            }
                            Spacer(modifier = Modifier.height(4.dp))
                            Text("Tipe: ${court.type}", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            Spacer(modifier = Modifier.height(8.dp))
                            
                            // Facilities Chips Preview
                            LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                items(court.facilities.take(3)) { f ->
                                    AssistChip(
                                        onClick = {},
                                        label = { Text(f, fontSize = 11.sp) }
                                    )
                                }
                            }
                            
                            Spacer(modifier = Modifier.height(8.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text("Rp ${court.pricePerHour.toInt()} / jam", style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold)
                                Button(
                                    onClick = { onNavigateToCourtDetail(court.id) },
                                    shape = RoundedCornerShape(10.dp)
                                ) {
                                    Text("Pilih")
                                }
                            }
                        }
                    }
                }
            }

            // Booking Aktif Anda
            item {
                Spacer(modifier = Modifier.height(8.dp))
                Text("Booking Aktif Anda", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
            }

            if (userBookings.isEmpty()) {
                item {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
                    ) {
                        Box(modifier = Modifier.padding(24.dp).fillMaxWidth(), contentAlignment = Alignment.Center) {
                            Text("Belum ada booking aktif saat ini.", color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                }
            } else {
                items(userBookings.take(2)) { booking ->
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(14.dp)
                    ) {
                        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text(booking.courtName, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleMedium)
                                StatusBadge(status = booking.status)
                            }
                            Text("📅 Tanggal: ${booking.date} | ${booking.timeSlot}", style = MaterialTheme.typography.bodyMedium)
                            Text("💰 Total: Rp ${booking.totalPrice.toInt()}", fontWeight = FontWeight.SemiBold, color = MaterialTheme.colorScheme.primary)

                            if (booking.status == "pending_payment") {
                                Spacer(modifier = Modifier.height(4.dp))
                                Button(
                                    onClick = { onNavigateToPayment(booking.id) },
                                    modifier = Modifier.fillMaxWidth(),
                                    shape = RoundedCornerShape(10.dp)
                                ) {
                                    Icon(Icons.Default.ShoppingCart, contentDescription = null, modifier = Modifier.size(18.dp))
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text("Bayar Sekarang 💳", fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NotificationScreen(
    onNavigateBack: () -> Unit
) {
    val user by CourtMateRepository.currentUser.collectAsState()
    val notifications by CourtMateRepository.notifications.collectAsState()
    val userNotifs = notifications.filter { it.userId == user?.uid }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Notifikasi Saya 🔔") },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Kembali")
                    }
                }
            )
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            if (userNotifs.isEmpty()) {
                item {
                    Box(modifier = Modifier.fillMaxSize().padding(32.dp), contentAlignment = Alignment.Center) {
                        Text("Belum ada notifikasi.", color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            } else {
                items(userNotifs) { notif ->
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { CourtMateRepository.markNotificationAsRead(notif.id) },
                        colors = CardDefaults.cardColors(
                            containerColor = if (!notif.isRead) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.4f) else MaterialTheme.colorScheme.surface
                        ),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Row(
                            modifier = Modifier.padding(16.dp).fillMaxWidth(),
                            verticalAlignment = Alignment.Top
                        ) {
                            Icon(
                                imageVector = if (!notif.isRead) Icons.Default.Notifications else Icons.Default.Check,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.padding(top = 2.dp)
                            )
                            Spacer(modifier = Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(notif.title, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleMedium)
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(notif.message, style = MaterialTheme.typography.bodyMedium)
                            }
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CourtListScreen(
    onNavigateBack: () -> Unit,
    onNavigateToDetail: (String) -> Unit
) {
    val courts by CourtMateRepository.courts.collectAsState()
    var searchQuery by remember { mutableStateOf("") }
    var selectedTypeFilter by remember { mutableStateOf("Semua") }

    val filteredCourts = courts.filter { court ->
        val matchesQuery = court.name.contains(searchQuery, ignoreCase = true) || court.description.contains(searchQuery, ignoreCase = true)
        val matchesType = if (selectedTypeFilter == "Semua") true else court.type.equals(selectedTypeFilter, ignoreCase = true)
        matchesQuery && matchesType
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Daftar Lapangan Badminton") },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Kembali")
                    }
                }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp)
        ) {
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                label = { Text("Cari nama lapangan atau deskripsi...") },
                modifier = Modifier.fillMaxWidth(),
                leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                singleLine = true,
                shape = RoundedCornerShape(12.dp)
            )
            Spacer(modifier = Modifier.height(12.dp))

            // Type Filter Chips
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                val filters = listOf("Semua", "Vinyl", "Synthetic", "Wood")
                items(filters) { f ->
                    FilterChip(
                        selected = selectedTypeFilter == f,
                        onClick = { selectedTypeFilter = f },
                        label = { Text(f) }
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            LazyColumn(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                items(filteredCourts) { court ->
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onNavigateToDetail(court.id) },
                        shape = RoundedCornerShape(14.dp)
                    ) {
                        Box(modifier = Modifier.fillMaxWidth()) {
                            CourtCardBackground(courtType = court.type, alpha = 0.25f)
                            Column(modifier = Modifier.padding(16.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(court.name, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                                    Text("⭐ ${court.rating}", fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                                }
                                Spacer(modifier = Modifier.height(4.dp))
                                Text("Tipe Karpet: ${court.type}", style = MaterialTheme.typography.bodyMedium)
                                Text(court.description, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                Spacer(modifier = Modifier.height(8.dp))
                                Text("Rp ${court.pricePerHour.toInt()} / jam", style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CourtDetailScreen(
    courtId: String,
    onNavigateBack: () -> Unit,
    onNavigateToSchedule: (String) -> Unit
) {
    val courts by CourtMateRepository.courts.collectAsState()
    val reviews by CourtMateRepository.reviews.collectAsState()

    val court = courts.find { it.id == courtId }
    val courtReviews = reviews.filter { it.courtId == courtId }

    var showReviewDialog by remember { mutableStateOf(false) }
    var reviewRating by remember { mutableStateOf(5.0f) }
    var reviewComment by remember { mutableStateOf("") }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(court?.name ?: "Detail Lapangan") },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Kembali")
                    }
                }
            )
        },
        bottomBar = {
            Surface(tonalElevation = 8.dp) {
                Box(modifier = Modifier.padding(16.dp).fillMaxWidth()) {
                    Button(
                        onClick = { onNavigateToSchedule(courtId) },
                        modifier = Modifier.fillMaxWidth().height(48.dp),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text("Pilih Jadwal & Booking", fontWeight = FontWeight.Bold, fontSize = 16.sp)
                    }
                }
            }
        }
    ) { padding ->
        if (court == null) {
            Box(modifier = Modifier.fillMaxSize().padding(padding), contentAlignment = Alignment.Center) {
                Text("Lapangan tidak ditemukan")
            }
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                item {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp)
                    ) {
                        Box(modifier = Modifier.fillMaxWidth()) {
                            CourtCardBackground(courtType = court.type, alpha = 0.28f)
                            Column(modifier = Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                    Text(court.name, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
                                    Text("⭐ ${court.rating}", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                                }
                                Text("Tipe Karpet: ${court.type}", style = MaterialTheme.typography.bodyLarge)
                                Text("Tarif: Rp ${court.pricePerHour.toInt()} / jam", style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold)
                                HorizontalDivider()
                                Text("Deskripsi Lapangan:", fontWeight = FontWeight.Bold)
                                Text(court.description, style = MaterialTheme.typography.bodyMedium)
                            }
                        }
                    }
                }

                // Fasilitas Chips
                item {
                    Text("Fasilitas Lapangan", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    Spacer(modifier = Modifier.height(8.dp))
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(court.facilities) { facility ->
                            AssistChip(
                                onClick = {},
                                label = { Text("✔ $facility") }
                            )
                        }
                    }
                }

                // Ulasan & Rating Section
                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Ulasan Pelanggan (${courtReviews.size})", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                        TextButton(onClick = { showReviewDialog = true }) {
                            Text("+ Tulis Ulasan")
                        }
                    }
                }

                if (courtReviews.isEmpty()) {
                    item {
                        Text("Belum ada ulasan untuk lapangan ini.", color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                } else {
                    items(courtReviews) { review ->
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                    Text(review.userName, fontWeight = FontWeight.Bold)
                                    Text("⭐ ${review.rating}", color = MaterialTheme.colorScheme.primary)
                                }
                                Text(review.comment, style = MaterialTheme.typography.bodyMedium)
                            }
                        }
                    }
                }
            }

            // Dialog Tulis Ulasan
            if (showReviewDialog) {
                AlertDialog(
                    onDismissRequest = { showReviewDialog = false },
                    title = { Text("Tulis Ulasan Lapangan") },
                    text = {
                        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                            Text("Beri Penilaian:")
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                listOf(1, 2, 3, 4, 5).forEach { star ->
                                    FilterChip(
                                        selected = reviewRating.toInt() == star,
                                        onClick = { reviewRating = star.toFloat() },
                                        label = { Text("$star ⭐") }
                                    )
                                }
                            }
                            OutlinedTextField(
                                value = reviewComment,
                                onValueChange = { reviewComment = it },
                                label = { Text("Tulis komentar ulasan Anda...") },
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                    },
                    confirmButton = {
                        Button(onClick = {
                            if (reviewComment.isNotBlank()) {
                                CourtMateRepository.addReview(courtId, reviewRating, reviewComment)
                                showReviewDialog = false
                                reviewComment = ""
                            }
                        }) {
                            Text("Kirim Ulasan")
                        }
                    },
                    dismissButton = {
                        TextButton(onClick = { showReviewDialog = false }) {
                            Text("Batal")
                        }
                    }
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ScheduleSelectionScreen(
    courtId: String,
    onNavigateBack: () -> Unit,
    onNavigateToConfirmation: (String, String, String, Double) -> Unit
) {
    val allSchedules by CourtMateRepository.schedules.collectAsState()
    val schedules = allSchedules.filter { it.courtId == courtId }
    var selectedDate by remember { mutableStateOf("2026-11-20") }
    var selectedTimeSlot by remember { mutableStateOf("08:00 - 10:00") }
    var selectedPrice by remember { mutableStateOf(120000.0) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Pilih Jadwal Main") },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Kembali")
                    }
                }
            )
        },
        bottomBar = {
            Surface(tonalElevation = 8.dp) {
                Box(modifier = Modifier.padding(16.dp).fillMaxWidth()) {
                    Button(
                        onClick = {
                            onNavigateToConfirmation(courtId, selectedDate, selectedTimeSlot, selectedPrice)
                        },
                        modifier = Modifier.fillMaxWidth().height(48.dp),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text("Lanjut ke Konfirmasi Booking", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Text("Pilih Tanggal Main", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            OutlinedTextField(
                value = selectedDate,
                onValueChange = { selectedDate = it },
                label = { Text("Tanggal (YYYY-MM-DD)") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                shape = RoundedCornerShape(12.dp)
            )

            Text("Pilih Slot Jam Operasional", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)

            LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                items(schedules) { schedule ->
                    val isSelected = schedule.timeSlot == selectedTimeSlot
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable {
                                if (schedule.isAvailable) {
                                    selectedTimeSlot = schedule.timeSlot
                                    selectedPrice = schedule.price
                                }
                            },
                        colors = CardDefaults.cardColors(
                            containerColor = if (isSelected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surface
                        ),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Row(
                            modifier = Modifier.padding(16.dp).fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text(schedule.timeSlot, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleMedium)
                                Text("Rp ${schedule.price.toInt()}", color = MaterialTheme.colorScheme.primary)
                            }
                            Text(
                                text = if (schedule.isAvailable) "Tersedia ✔" else "Dibooking ✖",
                                color = if (schedule.isAvailable) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.error,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BookingConfirmationScreen(
    courtId: String,
    date: String,
    timeSlot: String,
    price: Double,
    onNavigateBack: () -> Unit,
    onNavigateToPayment: (String) -> Unit
) {
    val courts by CourtMateRepository.courts.collectAsState()
    val court = courts.find { it.id == courtId }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Konfirmasi Booking") },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Kembali")
                    }
                }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Card(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(16.dp)) {
                Column(modifier = Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("Ringkasan Pemesanan 📝", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                    HorizontalDivider()
                    Text("Lapangan: ${court?.name ?: "-"}", style = MaterialTheme.typography.bodyLarge)
                    Text("Tipe Karpet: ${court?.type ?: "-"}")
                    Text("Tanggal: $date")
                    Text("Jam Main: $timeSlot")
                    HorizontalDivider()
                    Text("Total Tagihan: Rp ${price.toInt()}", style = MaterialTheme.typography.titleLarge, color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold)
                }
            }

            Spacer(modifier = Modifier.weight(1f))

            Button(
                onClick = {
                    val booking = CourtMateRepository.createBooking(
                        courtId = courtId,
                        courtName = court?.name ?: "Lapangan Badminton",
                        date = date,
                        timeSlot = timeSlot,
                        price = price
                    )
                    onNavigateToPayment(booking.id)
                },
                modifier = Modifier.fillMaxWidth().height(48.dp),
                shape = RoundedCornerShape(12.dp)
            ) {
                Text("Konfirmasi & Lanjut Pembayaran", fontWeight = FontWeight.Bold)
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PaymentScreen(
    bookingId: String,
    onNavigateBack: () -> Unit,
    onNavigateToUploadProof: (String, Double) -> Unit
) {
    val bookings by CourtMateRepository.bookings.collectAsState()
    val booking = bookings.find { it.id == bookingId }
    var selectedBank by remember { mutableStateOf("BCA") }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Metode Pembayaran") },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Kembali")
                    }
                }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
                shape = RoundedCornerShape(16.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text("Total Tagihan Pembayaran", style = MaterialTheme.typography.bodyMedium)
                    Text("Rp ${booking?.totalPrice?.toInt() ?: 0}", style = MaterialTheme.typography.headlineLarge, color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold)
                    Text("⏰ Batas waktu pembayaran: 2 Jam dari sekarang", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.error)
                }
            }

            Text("Pilih Rekening Tujuan Transfer", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)

            val paymentMethods = listOf(
                "QRIS - Scan QRIS (Semua Bank / E-Wallet)",
                "BCA - 1234567890 (a.n CourtMate Arena)",
                "BSI - 5566778899 (a.n CourtMate Arena)",
                "Mandiri - 0987654321 (a.n CourtMate Arena)",
                "GoPay - 081234567890 (a.n CourtMate)"
            )

            paymentMethods.forEach { method ->
                val methodKey = method.split(" - ")[0]
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { selectedBank = methodKey },
                    colors = CardDefaults.cardColors(
                        containerColor = if (selectedBank == methodKey) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surface
                    ),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text(method, modifier = Modifier.padding(16.dp), fontWeight = FontWeight.Medium)
                }
            }

            Spacer(modifier = Modifier.weight(1f))

            Button(
                onClick = {
                    onNavigateToUploadProof(bookingId, booking?.totalPrice ?: 0.0)
                },
                modifier = Modifier.fillMaxWidth().height(48.dp),
                shape = RoundedCornerShape(12.dp)
            ) {
                Text("Sudah Transfer, Upload Bukti", fontWeight = FontWeight.Bold)
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun UploadProofScreen(
    bookingId: String,
    amount: Double,
    onNavigateBack: () -> Unit,
    onNavigateToHistory: () -> Unit
) {
    var bankName by remember { mutableStateOf("BCA") }
    var accountNumber by remember { mutableStateOf("") }
    var selectedImageUri by remember { mutableStateOf<Uri?>(null) }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    val galleryLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        if (uri != null) {
            selectedImageUri = uri
            errorMessage = null
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Upload Bukti Pembayaran") },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Kembali")
                    }
                }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Text("Konfirmasi Rekening Pengirim", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)

            OutlinedTextField(
                value = bankName,
                onValueChange = { bankName = it; errorMessage = null },
                label = { Text("Nama Bank / E-Wallet Pengirim") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                shape = RoundedCornerShape(12.dp)
            )

            OutlinedTextField(
                value = accountNumber,
                onValueChange = { accountNumber = it; errorMessage = null },
                label = { Text("Nomor Rekening / HP Pengirim") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                shape = RoundedCornerShape(12.dp)
            )

            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(140.dp)
                    .clickable { galleryLauncher.launch("image/*") },
                colors = CardDefaults.cardColors(
                    containerColor = if (selectedImageUri != null) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceVariant
                ),
                shape = RoundedCornerShape(14.dp)
            ) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.padding(16.dp)) {
                        Icon(
                            imageVector = if (selectedImageUri != null) Icons.Default.CheckCircle else Icons.Default.Add,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = if (selectedImageUri != null) "✔ Foto Struk Transfer Terpilih dari Galeri HP" else "📷 Tap untuk pilih foto bukti transfer dari Galeri HP",
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            fontWeight = if (selectedImageUri != null) FontWeight.Bold else FontWeight.Normal
                        )
                    }
                }
            }

            if (errorMessage != null) {
                Text(text = errorMessage!!, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
            }

            Spacer(modifier = Modifier.weight(1f))

            Button(
                onClick = {
                    if (accountNumber.isBlank()) {
                        errorMessage = "Nomor rekening / HP pengirim wajib diisi!"
                    } else if (selectedImageUri == null) {
                        errorMessage = "Silakan pilih foto struk transfer dari galeri HP Anda!"
                    } else {
                        CourtMateRepository.submitPayment(
                            bookingId = bookingId,
                            amount = amount,
                            bankName = bankName,
                            accountNumber = accountNumber,
                            proofUrl = selectedImageUri.toString()
                        )
                        onNavigateToHistory()
                    }
                },
                modifier = Modifier.fillMaxWidth().height(48.dp),
                shape = RoundedCornerShape(12.dp)
            ) {
                Text("Kirim Bukti Pembayaran", fontWeight = FontWeight.Bold)
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BookingHistoryScreen(
    onNavigateBack: () -> Unit,
    onNavigateToPayment: (String) -> Unit = {}
) {
    val user by CourtMateRepository.currentUser.collectAsState()
    val bookings by CourtMateRepository.bookings.collectAsState()
    val userBookings = bookings.filter { it.userId == user?.uid }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Riwayat Booking Saya") },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Kembali")
                    }
                }
            )
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            if (userBookings.isEmpty()) {
                item {
                    Text("Belum ada riwayat booking.")
                }
            } else {
                items(userBookings) { booking ->
                    Card(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(14.dp)) {
                        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text(booking.courtName, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                                StatusBadge(status = booking.status)
                            }
                            Text("📅 Tanggal: ${booking.date} | ${booking.timeSlot}")
                            Text("💰 Total: Rp ${booking.totalPrice.toInt()}", color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold)

                            if (booking.status == "pending_payment") {
                                Spacer(modifier = Modifier.height(4.dp))
                                Button(
                                    onClick = { onNavigateToPayment(booking.id) },
                                    modifier = Modifier.fillMaxWidth(),
                                    shape = RoundedCornerShape(10.dp)
                                ) {
                                    Icon(Icons.Default.ShoppingCart, contentDescription = null, modifier = Modifier.size(18.dp))
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text("Bayar Sekarang 💳", fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CustomerProfileScreen(
    onNavigateBack: () -> Unit,
    onLogout: () -> Unit
) {
    val user by CourtMateRepository.currentUser.collectAsState()

    var showEditProfileDialog by remember { mutableStateOf(false) }
    var editName by remember { mutableStateOf(user?.name ?: "") }
    var editPhone by remember { mutableStateOf(user?.phone ?: "") }
    var editBio by remember { mutableStateOf(user?.bio ?: "") }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Profil Pengguna") },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Kembali")
                    }
                }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Card(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(16.dp)) {
                Column(modifier = Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(user?.name ?: "-", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                            Text(user?.email ?: "-", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        IconButton(onClick = {
                            editName = user?.name ?: ""
                            editPhone = user?.phone ?: ""
                            editBio = user?.bio ?: ""
                            showEditProfileDialog = true
                        }) {
                            Icon(Icons.Default.Edit, contentDescription = "Edit Profil")
                        }
                    }
                    HorizontalDivider()
                    Text("📱 Nomor HP: ${user?.phone?.ifEmpty { "-" }}")
                    Text("💬 Bio: ${user?.bio?.ifEmpty { "-" }}")
                    Text("🛡️ Peran: Pelanggan CourtMate")
                }
            }

            Spacer(modifier = Modifier.weight(1f))

            Button(
                onClick = {
                    CourtMateRepository.logout()
                    onLogout()
                },
                modifier = Modifier.fillMaxWidth().height(48.dp),
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error)
            ) {
                Text("Logout Akun", fontWeight = FontWeight.Bold)
            }
        }

        if (showEditProfileDialog) {
            AlertDialog(
                onDismissRequest = { showEditProfileDialog = false },
                title = { Text("Edit Profil Saya") },
                text = {
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        OutlinedTextField(
                            value = editName,
                            onValueChange = { editName = it },
                            label = { Text("Nama Lengkap") },
                            modifier = Modifier.fillMaxWidth()
                        )
                        OutlinedTextField(
                            value = editPhone,
                            onValueChange = { editPhone = it },
                            label = { Text("Nomor Telepon") },
                            modifier = Modifier.fillMaxWidth()
                        )
                        OutlinedTextField(
                            value = editBio,
                            onValueChange = { editBio = it },
                            label = { Text("Bio / Catatan Profil") },
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                },
                confirmButton = {
                    Button(onClick = {
                        CourtMateRepository.updateUserProfile(editName, editPhone, editBio)
                        showEditProfileDialog = false
                    }) {
                        Text("Simpan")
                    }
                },
                dismissButton = {
                    TextButton(onClick = { showEditProfileDialog = false }) {
                        Text("Batal")
                    }
                }
            )
        }
    }
}

@Composable
fun StatusBadge(status: String) {
    val (label, color) = when (status) {
        "confirmed" -> "Terkonfirmasi ✅" to MaterialTheme.colorScheme.primary
        "waiting_verification" -> "Menunggu Verifikasi ⏳" to MaterialTheme.colorScheme.tertiary
        "pending_payment" -> "Menunggu Bayar 💳" to MaterialTheme.colorScheme.secondary
        "rejected" -> "Ditolak ❌" to MaterialTheme.colorScheme.error
        "completed" -> "Selesai Main 🏆" to Color(0xFF4CAF50)
        else -> status to MaterialTheme.colorScheme.onSurfaceVariant
    }

    Surface(
        color = color.copy(alpha = 0.15f),
        shape = RoundedCornerShape(8.dp)
    ) {
        Text(
            text = label,
            color = color,
            style = MaterialTheme.typography.labelMedium,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
        )
    }
}

@Composable
fun CourtCardBackground(
    courtType: String,
    alpha: Float = 0.22f,
    modifier: Modifier = Modifier
) {
    val imageRes = if (courtType.contains("Wood", ignoreCase = true)) {
        R.drawable.court_wood
    } else {
        R.drawable.court_vinyl
    }

    Image(
        painter = painterResource(id = imageRes),
        contentDescription = null,
        contentScale = ContentScale.Crop,
        alpha = alpha,
        modifier = modifier.fillMaxSize()
    )
}
