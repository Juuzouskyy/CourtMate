package com.example.courtmate.ui.admin

import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.courtmate.R
import com.example.courtmate.data.model.Court
import com.example.courtmate.data.repository.CourtMateRepository

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AdminDashboardScreen(
    onNavigateToManageCourts: () -> Unit,
    onNavigateToManageSchedule: () -> Unit,
    onNavigateToBookingList: () -> Unit,
    onNavigateToVerifyPayment: () -> Unit,
    onNavigateToRevenueReport: () -> Unit,
    onNavigateToCustomerList: () -> Unit,
    onNavigateToProfile: () -> Unit
) {
    val user by CourtMateRepository.currentUser.collectAsState()
    val courts by CourtMateRepository.courts.collectAsState()
    val bookings by CourtMateRepository.bookings.collectAsState()
    val payments by CourtMateRepository.payments.collectAsState()
    val users by CourtMateRepository.users.collectAsState()

    val totalRevenue = bookings.filter { it.status == "confirmed" || it.status == "completed" }.sumOf { it.totalPrice }
    val pendingVerifications = payments.filter { it.status == "pending" }.size
    val totalCustomers = users.filter { it.role == "customer" }.size

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Dashboard Admin 🛡️", fontWeight = FontWeight.Bold) },
                actions = {
                    IconButton(onClick = onNavigateToProfile) {
                        Icon(Icons.Default.Person, contentDescription = "Profil")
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
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Column(modifier = Modifier.padding(20.dp)) {
                        Text("Halo, ${user?.name ?: "Admin"}!", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                        Spacer(modifier = Modifier.height(4.dp))
                        Text("Kelola seluruh aktivitas arena badminton CourtMate dengan mudah.", style = MaterialTheme.typography.bodyMedium)
                    }
                }
            }

            item {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    Card(
                        modifier = Modifier.weight(1f).clickable { onNavigateToCustomerList() },
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer),
                        shape = RoundedCornerShape(14.dp)
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Text("Total Pelanggan", style = MaterialTheme.typography.labelMedium)
                            Spacer(modifier = Modifier.height(4.dp))
                            Text("$totalCustomers", style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)
                        }
                    }
                    Card(
                        modifier = Modifier.weight(1f).clickable { onNavigateToManageCourts() },
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.tertiaryContainer),
                        shape = RoundedCornerShape(14.dp)
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Text("Total Lapangan", style = MaterialTheme.typography.labelMedium)
                            Spacer(modifier = Modifier.height(4.dp))
                            Text("${courts.size}", style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }

            item {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    Card(
                        modifier = Modifier.weight(1f).clickable { onNavigateToVerifyPayment() },
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.errorContainer),
                        shape = RoundedCornerShape(14.dp)
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Text("Verifikasi Pending", style = MaterialTheme.typography.labelMedium)
                            Spacer(modifier = Modifier.height(4.dp))
                            Text("$pendingVerifications", style = MaterialTheme.typography.headlineMedium, color = MaterialTheme.colorScheme.error, fontWeight = FontWeight.Bold)
                        }
                    }
                    Card(
                        modifier = Modifier.weight(1f).clickable { onNavigateToRevenueReport() },
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
                        shape = RoundedCornerShape(14.dp)
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Text("Total Pendapatan", style = MaterialTheme.typography.labelMedium)
                            Spacer(modifier = Modifier.height(4.dp))
                            Text("Rp ${totalRevenue.toInt()}", style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }

            item {
                Text("Menu Manajemen", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
            }

            item {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Button(
                        onClick = onNavigateToCustomerList,
                        modifier = Modifier.fillMaxWidth().height(48.dp),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Icon(Icons.Default.Person, contentDescription = null)
                        Spacer(modifier = Modifier.width(10.dp))
                        Text("Daftar Pelanggan Terdaftar ($totalCustomers)")
                    }
                    Button(
                        onClick = onNavigateToManageCourts,
                        modifier = Modifier.fillMaxWidth().height(48.dp),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Icon(Icons.Default.Build, contentDescription = null)
                        Spacer(modifier = Modifier.width(10.dp))
                        Text("Kelola Lapangan (Tambah/Edit/Hapus)")
                    }
                    Button(
                        onClick = onNavigateToManageSchedule,
                        modifier = Modifier.fillMaxWidth().height(48.dp),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Icon(Icons.Default.DateRange, contentDescription = null)
                        Spacer(modifier = Modifier.width(10.dp))
                        Text("Kelola Jadwal Operasional")
                    }
                    Button(
                        onClick = onNavigateToBookingList,
                        modifier = Modifier.fillMaxWidth().height(48.dp),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Icon(Icons.Default.List, contentDescription = null)
                        Spacer(modifier = Modifier.width(10.dp))
                        Text("Daftar Semua Booking Pelanggan")
                    }
                    Button(
                        onClick = onNavigateToVerifyPayment,
                        modifier = Modifier.fillMaxWidth().height(48.dp),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Icon(Icons.Default.CheckCircle, contentDescription = null)
                        Spacer(modifier = Modifier.width(10.dp))
                        Text("Verifikasi Pembayaran ($pendingVerifications)")
                    }
                    Button(
                        onClick = onNavigateToRevenueReport,
                        modifier = Modifier.fillMaxWidth().height(48.dp),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Icon(Icons.Default.Star, contentDescription = null)
                        Spacer(modifier = Modifier.width(10.dp))
                        Text("Laporan Pendapatan")
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ManageCourtsScreen(
    onNavigateBack: () -> Unit,
    onNavigateToAddCourt: () -> Unit,
    onNavigateToEditCourt: (String) -> Unit
) {
    val courts by CourtMateRepository.courts.collectAsState()
    var courtToDelete by remember { mutableStateOf<Court?>(null) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Kelola Lapangan") },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Kembali")
                    }
                }
            )
        },
        floatingActionButton = {
            FloatingActionButton(onClick = onNavigateToAddCourt) {
                Icon(Icons.Default.Add, contentDescription = "Tambah Lapangan")
            }
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            items(courts) { court ->
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onNavigateToEditCourt(court.id) },
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Box(modifier = Modifier.fillMaxWidth()) {
                        val imageRes = if (court.type.contains("Wood", ignoreCase = true)) R.drawable.court_wood else R.drawable.court_vinyl
                        Image(
                            painter = painterResource(id = imageRes),
                            contentDescription = null,
                            contentScale = ContentScale.Crop,
                            alpha = 0.22f,
                            modifier = Modifier.matchParentSize()
                        )
                        Row(
                            modifier = Modifier.padding(16.dp).fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(court.name, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                                Text("Tipe: ${court.type} | Rp ${court.pricePerHour.toInt()}/jam")
                                Text("⭐ Rating: ${court.rating} (${court.reviewCount} ulasan)", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.primary)
                            }
                            IconButton(onClick = { courtToDelete = court }) {
                                Icon(Icons.Default.Delete, contentDescription = "Hapus", tint = MaterialTheme.colorScheme.error)
                            }
                        }
                    }
                }
            }
        }

        if (courtToDelete != null) {
            AlertDialog(
                onDismissRequest = { courtToDelete = null },
                title = { Text("Konfirmasi Hapus Lapangan") },
                text = { Text("Apakah Anda yakin ingin menghapus '${courtToDelete?.name}'?") },
                confirmButton = {
                    Button(
                        onClick = {
                            courtToDelete?.let { CourtMateRepository.deleteCourt(it.id) }
                            courtToDelete = null
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error)
                    ) {
                        Text("Hapus")
                    }
                },
                dismissButton = {
                    TextButton(onClick = { courtToDelete = null }) {
                        Text("Batal")
                    }
                }
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddEditCourtScreen(
    courtId: String?,
    onNavigateBack: () -> Unit
) {
    val courts by CourtMateRepository.courts.collectAsState()
    val existingCourt = courts.find { it.id == courtId }

    var name by remember { mutableStateOf(existingCourt?.name ?: "") }
    var type by remember { mutableStateOf(existingCourt?.type ?: "Vinyl") }
    var pricePerHour by remember { mutableStateOf(existingCourt?.pricePerHour?.toInt()?.toString() ?: "60000") }
    var description by remember { mutableStateOf(existingCourt?.description ?: "") }
    var facilitiesText by remember { mutableStateOf(existingCourt?.facilities?.joinToString(", ") ?: "Karpet Vinyl, Lampu LED, Kantin") }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(if (courtId == null) "Tambah Lapangan" else "Edit Lapangan") },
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
            OutlinedTextField(
                value = name,
                onValueChange = { name = it },
                label = { Text("Nama Lapangan") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                shape = RoundedCornerShape(12.dp)
            )
            OutlinedTextField(
                value = type,
                onValueChange = { type = it },
                label = { Text("Tipe Lapangan (Vinyl / Synthetic / Wood)") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                shape = RoundedCornerShape(12.dp)
            )
            OutlinedTextField(
                value = pricePerHour,
                onValueChange = { pricePerHour = it },
                label = { Text("Tarif per Jam (Rp)") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                shape = RoundedCornerShape(12.dp)
            )
            OutlinedTextField(
                value = facilitiesText,
                onValueChange = { facilitiesText = it },
                label = { Text("Fasilitas (Dipisah dengan koma)") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                shape = RoundedCornerShape(12.dp)
            )
            OutlinedTextField(
                value = description,
                onValueChange = { description = it },
                label = { Text("Deskripsi") },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp)
            )

            Spacer(modifier = Modifier.weight(1f))

            Button(
                onClick = {
                    val facList = facilitiesText.split(",").map { it.trim() }.filter { it.isNotEmpty() }
                    val court = Court(
                        id = courtId ?: "",
                        name = name,
                        type = type,
                        pricePerHour = pricePerHour.toDoubleOrNull() ?: 50000.0,
                        description = description,
                        imageUrl = "",
                        isOpen = true,
                        facilities = facList
                    )
                    CourtMateRepository.saveCourt(court)
                    onNavigateBack()
                },
                modifier = Modifier.fillMaxWidth().height(48.dp),
                shape = RoundedCornerShape(12.dp)
            ) {
                Text("Simpan Lapangan", fontWeight = FontWeight.Bold)
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ManageScheduleScreen(
    onNavigateBack: () -> Unit
) {
    val schedules by CourtMateRepository.schedules.collectAsState()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Kelola Jadwal Operasional") },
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
            items(schedules) { schedule ->
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { CourtMateRepository.toggleScheduleAvailability(schedule.id) },
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(16.dp).fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text("Tanggal: ${schedule.date}", fontWeight = FontWeight.Bold)
                            Text("Slot: ${schedule.timeSlot}")
                            Text("Tarif: Rp ${schedule.price.toInt()}")
                        }
                        SuggestionChip(
                            onClick = { CourtMateRepository.toggleScheduleAvailability(schedule.id) },
                            label = {
                                Text(
                                    text = if (schedule.isAvailable) "Tersedia ✔" else "Dibooking ✖",
                                    color = if (schedule.isAvailable) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.error,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        )
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AdminBookingListScreen(
    onNavigateBack: () -> Unit
) {
    val bookings by CourtMateRepository.bookings.collectAsState()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Daftar Booking Pelanggan") },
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
            items(bookings) { booking ->
                Card(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(14.dp)) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text("Pemesan: ${booking.userName}", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleMedium)
                        Text("Lapangan: ${booking.courtName}")
                        Text("Tanggal: ${booking.date} | ${booking.timeSlot}")
                        Text("Total: Rp ${booking.totalPrice.toInt()}", color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold)
                        Text("Status: ${booking.status}", color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold)

                        if (booking.status == "confirmed") {
                            Spacer(modifier = Modifier.height(4.dp))
                            Button(
                                onClick = { CourtMateRepository.updateBookingStatus(booking.id, "completed") },
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(10.dp)
                            ) {
                                Text("Tandai Selesai Main (Completed)")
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
fun VerifyPaymentScreen(
    onNavigateBack: () -> Unit
) {
    val payments by CourtMateRepository.payments.collectAsState()
    val pendingPayments = payments.filter { it.status == "pending" }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Verifikasi Pembayaran") },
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
            if (pendingPayments.isEmpty()) {
                item {
                    Text("Tidak ada pembayaran pending yang perlu diverifikasi.")
                }
            } else {
                items(pendingPayments) { payment ->
                    Card(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(14.dp)) {
                        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text("Booking ID: ${payment.bookingId}", fontWeight = FontWeight.Bold)
                            Text("Bank: ${payment.bankName} (${payment.accountNumber})")
                            Text("Jumlah: Rp ${payment.amount.toInt()}", color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold)

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Button(
                                    onClick = { CourtMateRepository.verifyPayment(payment.id, true) },
                                    modifier = Modifier.weight(1f),
                                    shape = RoundedCornerShape(10.dp)
                                ) {
                                    Text("Setujui")
                                }
                                Button(
                                    onClick = { CourtMateRepository.verifyPayment(payment.id, false) },
                                    modifier = Modifier.weight(1f),
                                    shape = RoundedCornerShape(10.dp),
                                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error)
                                ) {
                                    Text("Tolak")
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
fun RevenueReportScreen(
    onNavigateBack: () -> Unit
) {
    val bookings by CourtMateRepository.bookings.collectAsState()
    val confirmedBookings = bookings.filter { it.status == "confirmed" || it.status == "completed" }
    val totalRevenue = confirmedBookings.sumOf { it.totalPrice }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Laporan Pendapatan") },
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
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
                shape = RoundedCornerShape(16.dp)
            ) {
                Column(modifier = Modifier.padding(20.dp)) {
                    Text("Total Pendapatan Keseluruhan", style = MaterialTheme.typography.bodyLarge)
                    Spacer(modifier = Modifier.height(8.dp))
                    Text("Rp ${totalRevenue.toInt()}", style = MaterialTheme.typography.headlineLarge, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                    Spacer(modifier = Modifier.height(4.dp))
                    Text("Dari ${confirmedBookings.size} transaksi booking yang telah dikonfirmasi.", style = MaterialTheme.typography.bodyMedium)
                }
            }

            Text("Riwayat Transaksi Masuk", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)

            LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                items(confirmedBookings) { booking ->
                    Card(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(12.dp)) {
                        Row(
                            modifier = Modifier.padding(16.dp).fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text(booking.courtName, fontWeight = FontWeight.Bold)
                                Text("${booking.date} | ${booking.userName}")
                            }
                            Text("Rp ${booking.totalPrice.toInt()}", color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CustomerListScreen(
    onNavigateBack: () -> Unit
) {
    val users by CourtMateRepository.users.collectAsState()
    var searchQuery by remember { mutableStateOf("") }
    var userToDelete by remember { mutableStateOf<com.example.courtmate.data.model.User?>(null) }

    val customers = users.filter { it.role == "customer" && (it.name.contains(searchQuery, ignoreCase = true) || it.email.contains(searchQuery, ignoreCase = true)) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Daftar Pelanggan Terdaftar") },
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
                label = { Text("Cari nama atau email pelanggan...") },
                modifier = Modifier.fillMaxWidth(),
                leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                singleLine = true,
                shape = RoundedCornerShape(12.dp)
            )
            Spacer(modifier = Modifier.height(16.dp))

            LazyColumn(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                if (customers.isEmpty()) {
                    item {
                        Text("Belum ada pelanggan terdaftar.")
                    }
                } else {
                    items(customers) { customer ->
                        Card(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(14.dp)) {
                            Row(
                                modifier = Modifier.padding(16.dp).fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                    Text(customer.name, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                                    Text("📧 Email: ${customer.email}")
                                    Text("📱 Telepon: ${customer.phone.ifEmpty { "-" }}")
                                    Text("💬 Bio: ${customer.bio.ifEmpty { "-" }}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                                IconButton(onClick = { userToDelete = customer }) {
                                    Icon(Icons.Default.Delete, contentDescription = "Hapus Pelanggan", tint = MaterialTheme.colorScheme.error)
                                }
                            }
                        }
                    }
                }
            }

            if (userToDelete != null) {
                AlertDialog(
                    onDismissRequest = { userToDelete = null },
                    title = { Text("Konfirmasi Hapus Pelanggan") },
                    text = { Text("Apakah Anda yakin ingin menghapus akun pelanggan '${userToDelete?.name}'?") },
                    confirmButton = {
                        Button(
                            onClick = {
                                userToDelete?.let { CourtMateRepository.deleteUser(it.uid) }
                                userToDelete = null
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error)
                        ) {
                            Text("Hapus")
                        }
                    },
                    dismissButton = {
                        TextButton(onClick = { userToDelete = null }) {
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
fun AdminProfileScreen(
    onNavigateBack: () -> Unit,
    onLogout: () -> Unit
) {
    val user by CourtMateRepository.currentUser.collectAsState()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Profil Admin") },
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
                Column(modifier = Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Nama: ${user?.name ?: "-"}", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                    Text("Email: ${user?.email ?: "-"}")
                    Text("Telepon: ${user?.phone ?: "-"}")
                    Text("Bio: ${user?.bio ?: "-"}")
                    Text("Peran: Administrator Utama")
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
                Text("Logout Admin", fontWeight = FontWeight.Bold)
            }
        }
    }
}
