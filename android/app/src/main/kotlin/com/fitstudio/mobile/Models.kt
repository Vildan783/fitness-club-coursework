package com.fitstudio.mobile

import android.app.DatePickerDialog
import android.app.TimePickerDialog
import android.content.Context
import android.widget.Toast
import java.util.Calendar

data class Named(val id: Int, val label: String) {
    override fun toString() = label
}

data class Client(
    val clientId: Int,
    val fullName: String,
    val phone: String,
    val email: String?,
    val birthDate: String,
    val registeredAt: String
)

data class Plan(val planId: Int, val name: String, val price: Double, val visitLimit: Int?) {
    override fun toString(): String {
        val visits = if (visitLimit == null) "безлимит" else "$visitLimit посещ."
        return "$name · ${price.toInt()} ₽ · $visits"
    }
}

data class Membership(
    val membershipId: Int,
    val planName: String,
    val price: Double,
    val startDate: String,
    val endDate: String,
    val visitsLeft: Int?,
    val status: String
)

data class GymClass(
    val classId: Int,
    val title: String,
    val trainerId: Int,
    val trainerName: String,
    val hallId: Int,
    val hallName: String,
    val startsAt: String,
    val durationMinutes: Int,
    val maxParticipants: Int,
    val taken: Int
)

data class Enrollment(
    val enrollmentId: Int,
    val clientId: Int,
    val clientName: String,
    val status: String,
    val enrolledAt: String
)

fun isoDate(value: String) = value.take(10)

fun isoDateTime(value: String): String {
    val text = value.replace('T', ' ')
    return if (text.length >= 16) text.take(16) else text
}

fun today(): String {
    val calendar = Calendar.getInstance()
    return "%04d-%02d-%02d".format(
        calendar.get(Calendar.YEAR),
        calendar.get(Calendar.MONTH) + 1,
        calendar.get(Calendar.DAY_OF_MONTH)
    )
}

fun Context.toast(text: String) {
    Toast.makeText(this, text, Toast.LENGTH_LONG).show()
}

fun Context.pickDate(current: String, onPick: (String) -> Unit) {
    val calendar = Calendar.getInstance()
    if (current.length >= 10) {
        calendar.set(Calendar.YEAR, current.substring(0, 4).toInt())
        calendar.set(Calendar.MONTH, current.substring(5, 7).toInt() - 1)
        calendar.set(Calendar.DAY_OF_MONTH, current.substring(8, 10).toInt())
    }
    DatePickerDialog(
        this,
        { _, year, month, day -> onPick("%04d-%02d-%02d".format(year, month + 1, day)) },
        calendar.get(Calendar.YEAR),
        calendar.get(Calendar.MONTH),
        calendar.get(Calendar.DAY_OF_MONTH)
    ).show()
}

fun Context.pickTime(current: String, onPick: (String) -> Unit) {
    val hour = current.take(2).toIntOrNull() ?: 18
    val minute = current.drop(3).take(2).toIntOrNull() ?: 0
    TimePickerDialog(this, { _, h, m -> onPick("%02d:%02d".format(h, m)) }, hour, minute, true).show()
}
