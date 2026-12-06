package com.example.courtmate.data.repository

import android.content.Context
import com.example.courtmate.data.local.CourtMateDatabaseHelper
import com.example.courtmate.data.model.*
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.util.UUID

object CourtMateRepository {

    private var dbHelper: CourtMateDatabaseHelper? = null
    private var appContext: Context? = null

    // Collections
    private val _users = MutableStateFlow<MutableList<User>>(mutableListOf())
    val users: StateFlow<List<User>> = _users.asStateFlow()

    private val _currentUser = MutableStateFlow<User?>(null)
    val currentUser: StateFlow<User?> = _currentUser.asStateFlow()

    private val _courts = MutableStateFlow<MutableList<Court>>(mutableListOf())
    val courts: StateFlow<List<Court>> = _courts.asStateFlow()

    private val _reviews = MutableStateFlow<MutableList<CourtReview>>(mutableListOf())
    val reviews: StateFlow<List<CourtReview>> = _reviews.asStateFlow()

    private val _schedules = MutableStateFlow<MutableList<Schedule>>(mutableListOf())
    val schedules: StateFlow<List<Schedule>> = _schedules.asStateFlow()

    private val _bookings = MutableStateFlow<MutableList<Booking>>(mutableListOf())
    val bookings: StateFlow<List<Booking>> = _bookings.asStateFlow()

    private val _payments = MutableStateFlow<MutableList<Payment>>(mutableListOf())
    val payments: StateFlow<List<Payment>> = _payments.asStateFlow()

    private val _notifications = MutableStateFlow<MutableList<Notification>>(mutableListOf())
    val notifications: StateFlow<List<Notification>> = _notifications.asStateFlow()

    fun initDatabase(context: Context) {
        val applicationCtx = context.applicationContext
        appContext = applicationCtx
        val helper = CourtMateDatabaseHelper(applicationCtx)
        dbHelper = helper

        // Load data from SQLite DB
        val loadedBookings = helper.getAllBookings()
        val loadedSchedules = helper.getAllSchedules()

        // Sync schedule availability for any completed/cancelled/rejected bookings
        for (b in loadedBookings) {
            if (b.status == "completed" || b.status == "cancelled" || b.status == "rejected") {
                val idx = loadedSchedules.indexOfFirst {
                    (it.courtId == b.courtId || it.courtId.isEmpty() || it.courtId == "c1") && it.date == b.date && it.timeSlot == b.timeSlot
                }
                if (idx >= 0 && !loadedSchedules[idx].isAvailable) {
                    val updatedSched = loadedSchedules[idx].copy(isAvailable = true)
                    loadedSchedules[idx] = updatedSched
                    helper.insertOrUpdateSchedule(updatedSched)
                }
            }
        }

        _users.value = helper.getAllUsers()
        _courts.value = helper.getAllCourts()
        _schedules.value = loadedSchedules
        _bookings.value = loadedBookings
        _payments.value = helper.getAllPayments()
        _notifications.value = helper.getAllNotifications()
        _reviews.value = helper.getAllReviews()
    }

    // Auth functions
    fun login(email: String, pass: String): Boolean {
        val found = _users.value.find { it.email.equals(email, ignoreCase = true) }
        if (found != null) {
            _currentUser.value = found
            return true
        }
        return false
    }

    fun register(name: String, email: String, phone: String, role: String = "customer"): User {
        val newUser = User(
            uid = "u_" + UUID.randomUUID().toString().substring(0, 6),
            name = name,
            email = email,
            role = role,
            phone = phone,
            bio = "Pengguna CourtMate",
            avatarUrl = ""
        )
        val list = _users.value
        list.add(newUser)
        _users.value = ArrayList(list)
        _currentUser.value = newUser

        dbHelper?.insertUser(newUser)
        return newUser
    }

    fun logout() {
        _currentUser.value = null
    }

    fun updateUserProfile(name: String, phone: String, bio: String) {
        val curr = _currentUser.value ?: return
        val updated = curr.copy(name = name, phone = phone, bio = bio)
        _currentUser.value = updated

        val list = _users.value
        val index = list.indexOfFirst { it.uid == curr.uid }
        if (index >= 0) {
            list[index] = updated
            _users.value = ArrayList(list)
        }

        dbHelper?.insertUser(updated)
    }

    fun deleteUser(userId: String) {
        val list = _users.value
        list.removeAll { it.uid == userId }
        _users.value = ArrayList(list)

        dbHelper?.deleteUser(userId)
    }

    // Court management
    fun saveCourt(court: Court) {
        val list = _courts.value
        val newCourt = if (court.id.isEmpty()) court.copy(id = "c_" + UUID.randomUUID().toString().substring(0, 6)) else court
        val index = list.indexOfFirst { it.id == newCourt.id }
        if (index >= 0) {
            list[index] = newCourt
        } else {
            list.add(newCourt)
        }
        _courts.value = ArrayList(list)

        dbHelper?.insertOrUpdateCourt(newCourt)
    }

    fun deleteCourt(courtId: String) {
        val list = _courts.value
        list.removeAll { it.id == courtId }
        _courts.value = ArrayList(list)

        dbHelper?.deleteCourt(courtId)
    }

    // Review management
    fun addReview(courtId: String, rating: Float, comment: String) {
        val user = _currentUser.value ?: return
        val review = CourtReview(
            id = "r_" + UUID.randomUUID().toString().substring(0, 6),
            courtId = courtId,
            userId = user.uid,
            userName = user.name,
            rating = rating,
            comment = comment,
            createdAt = System.currentTimeMillis()
        )
        val list = _reviews.value
        list.add(0, review)
        _reviews.value = ArrayList(list)
        dbHelper?.insertReview(review)

        // Update court rating average
        val courtReviews = list.filter { it.courtId == courtId }
        val avgRating = courtReviews.map { it.rating.toDouble() }.average()
        val courtList = _courts.value
        val courtIndex = courtList.indexOfFirst { it.id == courtId }
        if (courtIndex >= 0) {
            val updatedCourt = courtList[courtIndex].copy(
                rating = (Math.round(avgRating * 10.0) / 10.0),
                reviewCount = courtReviews.size
            )
            courtList[courtIndex] = updatedCourt
            _courts.value = ArrayList(courtList)
            dbHelper?.insertOrUpdateCourt(updatedCourt)
        }
    }

    fun getReviewsForCourt(courtId: String): List<CourtReview> {
        return _reviews.value.filter { it.courtId == courtId }
    }

    // Booking management
    fun createBooking(courtId: String, courtName: String, date: String, timeSlot: String, price: Double): Booking {
        val user = _currentUser.value ?: return Booking()
        val newBooking = Booking(
            id = "b_" + UUID.randomUUID().toString().substring(0, 6),
            userId = user.uid,
            userName = user.name,
            courtId = courtId,
            courtName = courtName,
            date = date,
            timeSlot = timeSlot,
            totalPrice = price,
            status = "pending_payment",
            createdAt = System.currentTimeMillis()
        )
        val list = _bookings.value
        list.add(0, newBooking)
        _bookings.value = ArrayList(list)
        dbHelper?.insertOrUpdateBooking(newBooking)

        // Mark schedule as unavailable
        val schedList = _schedules.value
        val schedIndex = schedList.indexOfFirst { it.courtId == courtId && it.date == date && it.timeSlot == timeSlot }
        if (schedIndex >= 0) {
            val updatedSched = schedList[schedIndex].copy(isAvailable = false)
            schedList[schedIndex] = updatedSched
            _schedules.value = ArrayList(schedList)
            dbHelper?.insertOrUpdateSchedule(updatedSched)
        } else {
            val newSched = Schedule(
                id = "s_" + UUID.randomUUID().toString().substring(0, 6),
                courtId = courtId,
                date = date,
                timeSlot = timeSlot,
                isAvailable = false,
                price = price
            )
            schedList.add(newSched)
            _schedules.value = ArrayList(schedList)
            dbHelper?.insertOrUpdateSchedule(newSched)
        }

        addNotification(user.uid, "Booking Dibuat 📝", "Booking $courtName ($date | $timeSlot) berhasil dibuat. Silakan lakukan pembayaran.")
        return newBooking
    }

    fun updateBookingStatus(bookingId: String, newStatus: String) {
        val list = _bookings.value
        val index = list.indexOfFirst { it.id == bookingId }
        if (index >= 0) {
            val booking = list[index]
            val updated = booking.copy(status = newStatus)
            list[index] = updated
            _bookings.value = ArrayList(list)
            dbHelper?.insertOrUpdateBooking(updated)

            if (newStatus == "cancelled" || newStatus == "rejected" || newStatus == "completed") {
                val schedList = _schedules.value
                val schedIndex = schedList.indexOfFirst { 
                    (it.courtId == booking.courtId || it.courtId.isEmpty() || it.courtId == "c1") && it.date == booking.date && it.timeSlot == booking.timeSlot 
                }
                if (schedIndex >= 0) {
                    val updatedSched = schedList[schedIndex].copy(isAvailable = true)
                    schedList[schedIndex] = updatedSched
                    _schedules.value = ArrayList(schedList)
                    dbHelper?.insertOrUpdateSchedule(updatedSched)
                } else {
                    val fallbackIndex = schedList.indexOfFirst { it.date == booking.date && it.timeSlot == booking.timeSlot }
                    if (fallbackIndex >= 0) {
                        val updatedSched = schedList[fallbackIndex].copy(isAvailable = true)
                        schedList[fallbackIndex] = updatedSched
                        _schedules.value = ArrayList(schedList)
                        dbHelper?.insertOrUpdateSchedule(updatedSched)
                    }
                }
            }

            val title = when (newStatus) {
                "confirmed" -> "Pembayaran Dikonfirmasi! ✅"
                "completed" -> "Sesi Main Selesai 🏸"
                "rejected" -> "Pembayaran Ditolak ❌"
                else -> "Status Booking Diperbarui"
            }
            val msg = when (newStatus) {
                "confirmed" -> "Selamat! Booking ${updated.courtName} pada ${updated.date} telah dikonfirmasi admin."
                "completed" -> "Terima kasih telah bermain di CourtMate! Berikan ulasan terbaikmu."
                "rejected" -> "Maaf, bukti pembayaran untuk booking ${updated.courtName} tidak valid."
                else -> "Status booking ${updated.courtName} diubah menjadi: $newStatus"
            }
            addNotification(updated.userId, title, msg)
        }
    }

    // Payment upload
    fun submitPayment(bookingId: String, amount: Double, bankName: String, accountNumber: String, proofUrl: String): Payment {
        val user = _currentUser.value ?: return Payment()
        val payment = Payment(
            id = "p_" + UUID.randomUUID().toString().substring(0, 6),
            bookingId = bookingId,
            userId = user.uid,
            amount = amount,
            bankName = bankName,
            accountNumber = accountNumber,
            transferProofUrl = proofUrl,
            status = "pending",
            createdAt = System.currentTimeMillis()
        )
        val list = _payments.value
        list.add(0, payment)
        _payments.value = ArrayList(list)
        dbHelper?.insertOrUpdatePayment(payment)

        updateBookingStatus(bookingId, "waiting_verification")
        return payment
    }

    fun verifyPayment(paymentId: String, isApproved: Boolean) {
        val payList = _payments.value
        val index = payList.indexOfFirst { it.id == paymentId }
        if (index >= 0) {
            val payment = payList[index]
            val newPayStatus = if (isApproved) "verified" else "rejected"
            val updatedPay = payment.copy(status = newPayStatus)
            payList[index] = updatedPay
            _payments.value = ArrayList(payList)
            dbHelper?.insertOrUpdatePayment(updatedPay)

            val newBookingStatus = if (isApproved) "confirmed" else "rejected"
            updateBookingStatus(payment.bookingId, newBookingStatus)
        }
    }

    fun addNotification(userId: String, title: String, message: String) {
        val notif = Notification(
            id = "n_" + UUID.randomUUID().toString().substring(0, 6),
            userId = userId,
            title = title,
            message = message,
            timestamp = System.currentTimeMillis(),
            isRead = false
        )
        val list = _notifications.value
        list.add(0, notif)
        _notifications.value = ArrayList(list)
        dbHelper?.insertOrUpdateNotification(notif)

        appContext?.let { ctx ->
            com.example.courtmate.utils.NotificationHelper.showNotification(ctx, title, message)
        }
    }

    fun markNotificationAsRead(notifId: String) {
        val list = _notifications.value
        val index = list.indexOfFirst { it.id == notifId }
        if (index >= 0) {
            val updatedNotif = list[index].copy(isRead = true)
            list[index] = updatedNotif
            _notifications.value = ArrayList(list)
            dbHelper?.insertOrUpdateNotification(updatedNotif)
        }
    }

    fun toggleScheduleAvailability(scheduleId: String) {
        val list = _schedules.value
        val index = list.indexOfFirst { it.id == scheduleId }
        if (index >= 0) {
            val sched = list[index]
            val updated = sched.copy(isAvailable = !sched.isAvailable)
            list[index] = updated
            _schedules.value = ArrayList(list)
            dbHelper?.insertOrUpdateSchedule(updated)
        }
    }

    fun getSchedulesForCourt(courtId: String): List<Schedule> {
        return _schedules.value.filter { it.courtId == courtId }
    }
}
