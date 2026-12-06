package com.example.courtmate.data.local

import android.content.ContentValues
import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper
import com.example.courtmate.data.model.*

class CourtMateDatabaseHelper(context: Context) : SQLiteOpenHelper(context, DATABASE_NAME, null, DATABASE_VERSION) {

    companion object {
        private const val DATABASE_NAME = "courtmate.db"
        private const val DATABASE_VERSION = 1

        // Tables
        private const val TABLE_USERS = "users"
        private const val TABLE_COURTS = "courts"
        private const val TABLE_SCHEDULES = "schedules"
        private const val TABLE_BOOKINGS = "bookings"
        private const val TABLE_PAYMENTS = "payments"
        private const val TABLE_NOTIFICATIONS = "notifications"
        private const val TABLE_REVIEWS = "reviews"
    }

    override fun onCreate(db: SQLiteDatabase) {
        db.execSQL(
            """
            CREATE TABLE $TABLE_USERS (
                uid TEXT PRIMARY KEY,
                name TEXT,
                email TEXT,
                password TEXT,
                role TEXT,
                phone TEXT,
                bio TEXT,
                avatar_url TEXT
            )
            """.trimIndent()
        )

        db.execSQL(
            """
            CREATE TABLE $TABLE_COURTS (
                id TEXT PRIMARY KEY,
                name TEXT,
                type TEXT,
                price_per_hour REAL,
                description TEXT,
                image_url TEXT,
                is_open INTEGER,
                rating REAL,
                review_count INTEGER,
                facilities TEXT
            )
            """.trimIndent()
        )

        db.execSQL(
            """
            CREATE TABLE $TABLE_SCHEDULES (
                id TEXT PRIMARY KEY,
                court_id TEXT,
                date TEXT,
                time_slot TEXT,
                is_available INTEGER,
                price REAL
            )
            """.trimIndent()
        )

        db.execSQL(
            """
            CREATE TABLE $TABLE_BOOKINGS (
                id TEXT PRIMARY KEY,
                user_id TEXT,
                user_name TEXT,
                court_id TEXT,
                court_name TEXT,
                date TEXT,
                time_slot TEXT,
                total_price REAL,
                status TEXT,
                created_at INTEGER
            )
            """.trimIndent()
        )

        db.execSQL(
            """
            CREATE TABLE $TABLE_PAYMENTS (
                id TEXT PRIMARY KEY,
                booking_id TEXT,
                user_id TEXT,
                amount REAL,
                bank_name TEXT,
                account_number TEXT,
                transfer_proof_url TEXT,
                status TEXT,
                created_at INTEGER
            )
            """.trimIndent()
        )

        db.execSQL(
            """
            CREATE TABLE $TABLE_NOTIFICATIONS (
                id TEXT PRIMARY KEY,
                user_id TEXT,
                title TEXT,
                message TEXT,
                timestamp INTEGER,
                is_read INTEGER
            )
            """.trimIndent()
        )

        db.execSQL(
            """
            CREATE TABLE $TABLE_REVIEWS (
                id TEXT PRIMARY KEY,
                court_id TEXT,
                user_id TEXT,
                user_name TEXT,
                rating REAL,
                comment TEXT,
                created_at INTEGER
            )
            """.trimIndent()
        )

        seedInitialData(db)
    }

    override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) {
        db.execSQL("DROP TABLE IF EXISTS $TABLE_USERS")
        db.execSQL("DROP TABLE IF EXISTS $TABLE_COURTS")
        db.execSQL("DROP TABLE IF EXISTS $TABLE_SCHEDULES")
        db.execSQL("DROP TABLE IF EXISTS $TABLE_BOOKINGS")
        db.execSQL("DROP TABLE IF EXISTS $TABLE_PAYMENTS")
        db.execSQL("DROP TABLE IF EXISTS $TABLE_NOTIFICATIONS")
        db.execSQL("DROP TABLE IF EXISTS $TABLE_REVIEWS")
        onCreate(db)
    }

    private fun seedInitialData(db: SQLiteDatabase) {
        // Users
        val users = listOf(
            User("u_admin", "Admin CourtMate", "admin@courtmate.com", "admin123", "admin", "081234567890", "Pengelola Resmi CourtMate Badminton Arena", ""),
            User("u_customer", "Budi Pelanggan", "customer@courtmate.com", "customer123", "customer", "089876543210", "Pemain Badminton Hobi - Smash Keras!", "")
        )
        for (u in users) {
            val cv = ContentValues().apply {
                put("uid", u.uid)
                put("name", u.name)
                put("email", u.email)
                put("password", u.password)
                put("role", u.role)
                put("phone", u.phone)
                put("bio", u.bio)
                put("avatar_url", u.avatarUrl)
            }
            db.insert(TABLE_USERS, null, cv)
        }

        // Courts
        val courts = listOf(
            Court(
                id = "c1",
                name = "Lapangan Utama A",
                type = "Vinyl",
                pricePerHour = 60000.0,
                description = "Lapangan standar internasional dengan karpet vinyl anti-slip tebal 5mm. Penerangan LED terang tanpa silau.",
                imageUrl = "https://images.unsplash.com/photo-1626224583764-f87db24ac4ea",
                isOpen = true,
                rating = 4.9,
                reviewCount = 18,
                facilities = listOf("Karpet Vinyl 5mm", "Lampu LED 500 Lux", "Tribun Penonton", "AC / Kipas Blower")
            ),
            Court(
                id = "c2",
                name = "Lapangan Bintang B",
                type = "Synthetic",
                pricePerHour = 50000.0,
                description = "Lapangan rumput sintetis empuk, mengurangi risiko cedera lutut. Cocok untuk latihan rutin & santai.",
                imageUrl = "https://images.unsplash.com/photo-1599586122549-5ef32f64522e",
                isOpen = true,
                rating = 4.7,
                reviewCount = 12,
                facilities = listOf("Sintetis Empuk", "Kantin & Wi-Fi", "Parkir Luas", "Kamar Mandi Shower")
            ),
            Court(
                id = "c3",
                name = "Lapangan VIP C",
                type = "Wood",
                pricePerHour = 80000.0,
                description = "Lapangan lantai kayu parquet premium diserap guncangan. Ruangan ber-AC eksklusif dengan sound system.",
                imageUrl = "https://images.unsplash.com/photo-1574629810360-7efbbe195018",
                isOpen = true,
                rating = 5.0,
                reviewCount = 25,
                facilities = listOf("Lantai Parquet Asli", "Full AC", "VIP Lounge", "Kamar Mandi Air Hangat", "Loker Pribadi")
            )
        )
        for (c in courts) {
            val cv = ContentValues().apply {
                put("id", c.id)
                put("name", c.name)
                put("type", c.type)
                put("price_per_hour", c.pricePerHour)
                put("description", c.description)
                put("image_url", c.imageUrl)
                put("is_open", if (c.isOpen) 1 else 0)
                put("rating", c.rating)
                put("review_count", c.reviewCount)
                put("facilities", c.facilities.joinToString(","))
            }
            db.insert(TABLE_COURTS, null, cv)
        }

        // Schedules
        val schedules = listOf(
            Schedule("s1", "c1", "2026-11-20", "08:00 - 10:00", true, 120000.0),
            Schedule("s2", "c1", "2026-11-20", "10:00 - 12:00", true, 120000.0),
            Schedule("s3", "c1", "2026-11-20", "14:00 - 16:00", false, 120000.0),
            Schedule("s4", "c2", "2026-11-20", "08:00 - 10:00", true, 100000.0),
            Schedule("s5", "c3", "2026-11-20", "16:00 - 18:00", true, 160000.0)
        )
        for (s in schedules) {
            val cv = ContentValues().apply {
                put("id", s.id)
                put("court_id", s.courtId)
                put("date", s.date)
                put("time_slot", s.timeSlot)
                put("is_available", if (s.isAvailable) 1 else 0)
                put("price", s.price)
            }
            db.insert(TABLE_SCHEDULES, null, cv)
        }

        // Bookings
        val bookings = listOf(
            Booking(
                id = "b1",
                userId = "u_customer",
                userName = "Budi Pelanggan",
                courtId = "c1",
                courtName = "Lapangan Utama A",
                date = "2026-11-20",
                timeSlot = "14:00 - 16:00",
                totalPrice = 120000.0,
                status = "confirmed",
                createdAt = System.currentTimeMillis() - 86400000
            )
        )
        for (b in bookings) {
            val cv = ContentValues().apply {
                put("id", b.id)
                put("user_id", b.userId)
                put("user_name", b.userName)
                put("court_id", b.courtId)
                put("court_name", b.courtName)
                put("date", b.date)
                put("time_slot", b.timeSlot)
                put("total_price", b.totalPrice)
                put("status", b.status)
                put("created_at", b.createdAt)
            }
            db.insert(TABLE_BOOKINGS, null, cv)
        }

        // Payments
        val payments = listOf(
            Payment(
                id = "p1",
                bookingId = "b1",
                userId = "u_customer",
                amount = 120000.0,
                bankName = "BCA",
                accountNumber = "1234567890",
                transferProofUrl = "dummy_proof.jpg",
                status = "verified",
                createdAt = System.currentTimeMillis() - 86400000
            )
        )
        for (p in payments) {
            val cv = ContentValues().apply {
                put("id", p.id)
                put("booking_id", p.bookingId)
                put("user_id", p.userId)
                put("amount", p.amount)
                put("bank_name", p.bankName)
                put("account_number", p.accountNumber)
                put("transfer_proof_url", p.transferProofUrl)
                put("status", p.status)
                put("created_at", p.createdAt)
            }
            db.insert(TABLE_PAYMENTS, null, cv)
        }

        // Notifications
        val notifications = listOf(
            Notification("n1", "u_customer", "Booking Dikonfirmasi 🎉", "Booking Lapangan Utama A tanggal 2026-11-20 telah dikonfirmasi.", System.currentTimeMillis() - 86400000, false),
            Notification("n2", "u_customer", "Selamat Datang di CourtMate 🏸", "Temukan lapangan badminton favoritmu dan nikmati kemudahan booking online.", System.currentTimeMillis() - 172800000, true)
        )
        for (n in notifications) {
            val cv = ContentValues().apply {
                put("id", n.id)
                put("user_id", n.userId)
                put("title", n.title)
                put("message", n.message)
                put("timestamp", n.timestamp)
                put("is_read", if (n.isRead) 1 else 0)
            }
            db.insert(TABLE_NOTIFICATIONS, null, cv)
        }

        // Reviews
        val reviews = listOf(
            CourtReview("r1", "c1", "u_customer", "Budi Pelanggan", 5.0f, "Karpetnya sangat empuk dan tidak licin, penerangan juga sangat memuaskan!", System.currentTimeMillis() - 172800000),
            CourtReview("r2", "c3", "u_customer", "Budi Pelanggan", 5.0f, "Ruangan AC dingin banget, mantap buat main sore-sore!", System.currentTimeMillis() - 86400000)
        )
        for (r in reviews) {
            val cv = ContentValues().apply {
                put("id", r.id)
                put("court_id", r.courtId)
                put("user_id", r.userId)
                put("user_name", r.userName)
                put("rating", r.rating)
                put("comment", r.comment)
                put("created_at", r.createdAt)
            }
            db.insert(TABLE_REVIEWS, null, cv)
        }
    }

    // USERS Operations
    fun getAllUsers(): MutableList<User> {
        val list = mutableListOf<User>()
        val db = readableDatabase
        val cursor = db.rawQuery("SELECT * FROM $TABLE_USERS", null)
        if (cursor.moveToFirst()) {
            do {
                val user = User(
                    uid = cursor.getString(cursor.getColumnIndexOrThrow("uid")),
                    name = cursor.getString(cursor.getColumnIndexOrThrow("name")),
                    email = cursor.getString(cursor.getColumnIndexOrThrow("email")),
                    password = cursor.getString(cursor.getColumnIndexOrThrow("password")),
                    role = cursor.getString(cursor.getColumnIndexOrThrow("role")),
                    phone = cursor.getString(cursor.getColumnIndexOrThrow("phone")),
                    bio = cursor.getString(cursor.getColumnIndexOrThrow("bio")),
                    avatarUrl = cursor.getString(cursor.getColumnIndexOrThrow("avatar_url"))
                )
                list.add(user)
            } while (cursor.moveToNext())
        }
        cursor.close()
        return list
    }

    fun insertUser(user: User) {
        val db = writableDatabase
        val cv = ContentValues().apply {
            put("uid", user.uid)
            put("name", user.name)
            put("email", user.email)
            put("password", user.password)
            put("role", user.role)
            put("phone", user.phone)
            put("bio", user.bio)
            put("avatar_url", user.avatarUrl)
        }
        db.insertWithOnConflict(TABLE_USERS, null, cv, SQLiteDatabase.CONFLICT_REPLACE)
    }

    fun deleteUser(uid: String) {
        val db = writableDatabase
        db.delete(TABLE_USERS, "uid = ?", arrayOf(uid))
    }

    // COURTS Operations
    fun getAllCourts(): MutableList<Court> {
        val list = mutableListOf<Court>()
        val db = readableDatabase
        val cursor = db.rawQuery("SELECT * FROM $TABLE_COURTS", null)
        if (cursor.moveToFirst()) {
            do {
                val facString = cursor.getString(cursor.getColumnIndexOrThrow("facilities"))
                val facilities = if (facString.isNullOrEmpty()) emptyList() else facString.split(",")
                val court = Court(
                    id = cursor.getString(cursor.getColumnIndexOrThrow("id")),
                    name = cursor.getString(cursor.getColumnIndexOrThrow("name")),
                    type = cursor.getString(cursor.getColumnIndexOrThrow("type")),
                    pricePerHour = cursor.getDouble(cursor.getColumnIndexOrThrow("price_per_hour")),
                    description = cursor.getString(cursor.getColumnIndexOrThrow("description")),
                    imageUrl = cursor.getString(cursor.getColumnIndexOrThrow("image_url")),
                    isOpen = cursor.getInt(cursor.getColumnIndexOrThrow("is_open")) == 1,
                    rating = cursor.getDouble(cursor.getColumnIndexOrThrow("rating")),
                    reviewCount = cursor.getInt(cursor.getColumnIndexOrThrow("review_count")),
                    facilities = facilities
                )
                list.add(court)
            } while (cursor.moveToNext())
        }
        cursor.close()
        return list
    }

    fun insertOrUpdateCourt(court: Court) {
        val db = writableDatabase
        val cv = ContentValues().apply {
            put("id", court.id)
            put("name", court.name)
            put("type", court.type)
            put("price_per_hour", court.pricePerHour)
            put("description", court.description)
            put("image_url", court.imageUrl)
            put("is_open", if (court.isOpen) 1 else 0)
            put("rating", court.rating)
            put("review_count", court.reviewCount)
            put("facilities", court.facilities.joinToString(","))
        }
        db.insertWithOnConflict(TABLE_COURTS, null, cv, SQLiteDatabase.CONFLICT_REPLACE)
    }

    fun deleteCourt(courtId: String) {
        val db = writableDatabase
        db.delete(TABLE_COURTS, "id = ?", arrayOf(courtId))
    }

    // SCHEDULES Operations
    fun getAllSchedules(): MutableList<Schedule> {
        val list = mutableListOf<Schedule>()
        val db = readableDatabase
        val cursor = db.rawQuery("SELECT * FROM $TABLE_SCHEDULES", null)
        if (cursor.moveToFirst()) {
            do {
                val schedule = Schedule(
                    id = cursor.getString(cursor.getColumnIndexOrThrow("id")),
                    courtId = cursor.getString(cursor.getColumnIndexOrThrow("court_id")),
                    date = cursor.getString(cursor.getColumnIndexOrThrow("date")),
                    timeSlot = cursor.getString(cursor.getColumnIndexOrThrow("time_slot")),
                    isAvailable = cursor.getInt(cursor.getColumnIndexOrThrow("is_available")) == 1,
                    price = cursor.getDouble(cursor.getColumnIndexOrThrow("price"))
                )
                list.add(schedule)
            } while (cursor.moveToNext())
        }
        cursor.close()
        return list
    }

    fun insertOrUpdateSchedule(schedule: Schedule) {
        val db = writableDatabase
        val cv = ContentValues().apply {
            put("id", schedule.id)
            put("court_id", schedule.courtId)
            put("date", schedule.date)
            put("time_slot", schedule.timeSlot)
            put("is_available", if (schedule.isAvailable) 1 else 0)
            put("price", schedule.price)
        }
        db.insertWithOnConflict(TABLE_SCHEDULES, null, cv, SQLiteDatabase.CONFLICT_REPLACE)
    }

    // BOOKINGS Operations
    fun getAllBookings(): MutableList<Booking> {
        val list = mutableListOf<Booking>()
        val db = readableDatabase
        val cursor = db.rawQuery("SELECT * FROM $TABLE_BOOKINGS ORDER BY created_at DESC", null)
        if (cursor.moveToFirst()) {
            do {
                val booking = Booking(
                    id = cursor.getString(cursor.getColumnIndexOrThrow("id")),
                    userId = cursor.getString(cursor.getColumnIndexOrThrow("user_id")),
                    userName = cursor.getString(cursor.getColumnIndexOrThrow("user_name")),
                    courtId = cursor.getString(cursor.getColumnIndexOrThrow("court_id")),
                    courtName = cursor.getString(cursor.getColumnIndexOrThrow("court_name")),
                    date = cursor.getString(cursor.getColumnIndexOrThrow("date")),
                    timeSlot = cursor.getString(cursor.getColumnIndexOrThrow("time_slot")),
                    totalPrice = cursor.getDouble(cursor.getColumnIndexOrThrow("total_price")),
                    status = cursor.getString(cursor.getColumnIndexOrThrow("status")),
                    createdAt = cursor.getLong(cursor.getColumnIndexOrThrow("created_at"))
                )
                list.add(booking)
            } while (cursor.moveToNext())
        }
        cursor.close()
        return list
    }

    fun insertOrUpdateBooking(booking: Booking) {
        val db = writableDatabase
        val cv = ContentValues().apply {
            put("id", booking.id)
            put("user_id", booking.userId)
            put("user_name", booking.userName)
            put("court_id", booking.courtId)
            put("court_name", booking.courtName)
            put("date", booking.date)
            put("time_slot", booking.timeSlot)
            put("total_price", booking.totalPrice)
            put("status", booking.status)
            put("created_at", booking.createdAt)
        }
        db.insertWithOnConflict(TABLE_BOOKINGS, null, cv, SQLiteDatabase.CONFLICT_REPLACE)
    }

    // PAYMENTS Operations
    fun getAllPayments(): MutableList<Payment> {
        val list = mutableListOf<Payment>()
        val db = readableDatabase
        val cursor = db.rawQuery("SELECT * FROM $TABLE_PAYMENTS ORDER BY created_at DESC", null)
        if (cursor.moveToFirst()) {
            do {
                val payment = Payment(
                    id = cursor.getString(cursor.getColumnIndexOrThrow("id")),
                    bookingId = cursor.getString(cursor.getColumnIndexOrThrow("booking_id")),
                    userId = cursor.getString(cursor.getColumnIndexOrThrow("user_id")),
                    amount = cursor.getDouble(cursor.getColumnIndexOrThrow("amount")),
                    bankName = cursor.getString(cursor.getColumnIndexOrThrow("bank_name")),
                    accountNumber = cursor.getString(cursor.getColumnIndexOrThrow("account_number")),
                    transferProofUrl = cursor.getString(cursor.getColumnIndexOrThrow("transfer_proof_url")),
                    status = cursor.getString(cursor.getColumnIndexOrThrow("status")),
                    createdAt = cursor.getLong(cursor.getColumnIndexOrThrow("created_at"))
                )
                list.add(payment)
            } while (cursor.moveToNext())
        }
        cursor.close()
        return list
    }

    fun insertOrUpdatePayment(payment: Payment) {
        val db = writableDatabase
        val cv = ContentValues().apply {
            put("id", payment.id)
            put("booking_id", payment.bookingId)
            put("user_id", payment.userId)
            put("amount", payment.amount)
            put("bank_name", payment.bankName)
            put("account_number", payment.accountNumber)
            put("transfer_proof_url", payment.transferProofUrl)
            put("status", payment.status)
            put("created_at", payment.createdAt)
        }
        db.insertWithOnConflict(TABLE_PAYMENTS, null, cv, SQLiteDatabase.CONFLICT_REPLACE)
    }

    // NOTIFICATIONS Operations
    fun getAllNotifications(): MutableList<Notification> {
        val list = mutableListOf<Notification>()
        val db = readableDatabase
        val cursor = db.rawQuery("SELECT * FROM $TABLE_NOTIFICATIONS ORDER BY timestamp DESC", null)
        if (cursor.moveToFirst()) {
            do {
                val notif = Notification(
                    id = cursor.getString(cursor.getColumnIndexOrThrow("id")),
                    userId = cursor.getString(cursor.getColumnIndexOrThrow("user_id")),
                    title = cursor.getString(cursor.getColumnIndexOrThrow("title")),
                    message = cursor.getString(cursor.getColumnIndexOrThrow("message")),
                    timestamp = cursor.getLong(cursor.getColumnIndexOrThrow("timestamp")),
                    isRead = cursor.getInt(cursor.getColumnIndexOrThrow("is_read")) == 1
                )
                list.add(notif)
            } while (cursor.moveToNext())
        }
        cursor.close()
        return list
    }

    fun insertOrUpdateNotification(notification: Notification) {
        val db = writableDatabase
        val cv = ContentValues().apply {
            put("id", notification.id)
            put("user_id", notification.userId)
            put("title", notification.title)
            put("message", notification.message)
            put("timestamp", notification.timestamp)
            put("is_read", if (notification.isRead) 1 else 0)
        }
        db.insertWithOnConflict(TABLE_NOTIFICATIONS, null, cv, SQLiteDatabase.CONFLICT_REPLACE)
    }

    // REVIEWS Operations
    fun getAllReviews(): MutableList<CourtReview> {
        val list = mutableListOf<CourtReview>()
        val db = readableDatabase
        val cursor = db.rawQuery("SELECT * FROM $TABLE_REVIEWS ORDER BY created_at DESC", null)
        if (cursor.moveToFirst()) {
            do {
                val review = CourtReview(
                    id = cursor.getString(cursor.getColumnIndexOrThrow("id")),
                    courtId = cursor.getString(cursor.getColumnIndexOrThrow("court_id")),
                    userId = cursor.getString(cursor.getColumnIndexOrThrow("user_id")),
                    userName = cursor.getString(cursor.getColumnIndexOrThrow("user_name")),
                    rating = cursor.getFloat(cursor.getColumnIndexOrThrow("rating")),
                    comment = cursor.getString(cursor.getColumnIndexOrThrow("comment")),
                    createdAt = cursor.getLong(cursor.getColumnIndexOrThrow("created_at"))
                )
                list.add(review)
            } while (cursor.moveToNext())
        }
        cursor.close()
        return list
    }

    fun insertReview(review: CourtReview) {
        val db = writableDatabase
        val cv = ContentValues().apply {
            put("id", review.id)
            put("court_id", review.courtId)
            put("user_id", review.userId)
            put("user_name", review.userName)
            put("rating", review.rating)
            put("comment", review.comment)
            put("created_at", review.createdAt)
        }
        db.insertWithOnConflict(TABLE_REVIEWS, null, cv, SQLiteDatabase.CONFLICT_REPLACE)
    }
}
