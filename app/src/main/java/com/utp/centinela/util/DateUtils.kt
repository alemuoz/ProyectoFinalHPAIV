package com.utp.centinela.util

import android.app.DatePickerDialog
import android.app.TimePickerDialog
import android.content.Context
import android.widget.EditText
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

object DateUtils {

    private val dateFormat = SimpleDateFormat("dd/MM/yyyy", Locale.getDefault())
    private val timeFormat = SimpleDateFormat("hh:mm a", Locale.getDefault())
    private val dateTimeFormat = SimpleDateFormat("dd/MM/yyyy hh:mm a", Locale.getDefault())

    fun attachDatePicker(context: Context, editText: EditText) {
        editText.isFocusable = false
        editText.isClickable = true
        editText.setOnClickListener {
            val calendar = Calendar.getInstance()
            val existing = editText.text.toString()
            try {
                if (existing.isNotEmpty()) {
                    dateFormat.parse(existing)?.let { calendar.time = it }
                }
            } catch (e: Exception) { }

            DatePickerDialog(
                context,
                { _, year, month, day ->
                    val picked = Calendar.getInstance()
                    picked.set(year, month, day)
                    editText.setText(dateFormat.format(picked.time))
                },
                calendar.get(Calendar.YEAR),
                calendar.get(Calendar.MONTH),
                calendar.get(Calendar.DAY_OF_MONTH)
            ).show()
        }
    }

    fun attachTimePicker(context: Context, editText: EditText) {
        editText.isFocusable = false
        editText.isClickable = true
        editText.setOnClickListener {
            val calendar = Calendar.getInstance()
            TimePickerDialog(
                context,
                { _, hour, minute ->
                    val picked = Calendar.getInstance()
                    picked.set(Calendar.HOUR_OF_DAY, hour)
                    picked.set(Calendar.MINUTE, minute)
                    editText.setText(timeFormat.format(picked.time))
                },
                calendar.get(Calendar.HOUR_OF_DAY),
                calendar.get(Calendar.MINUTE),
                false
            ).show()
        }
    }

    fun parseCitaMillis(fecha: String, hora: String): Long {
        return try {
            dateTimeFormat.parse("$fecha $hora")?.time ?: Long.MAX_VALUE
        } catch (e: Exception) {
            Long.MAX_VALUE
        }
    }

    fun isSameAsToday(fecha: String): Boolean {
        return try {
            val today = dateFormat.format(Calendar.getInstance().time)
            fecha == today
        } catch (e: Exception) {
            false
        }
    }

    fun startOfTodayMillis(): Long {
        val cal = Calendar.getInstance()
        cal.set(Calendar.HOUR_OF_DAY, 0)
        cal.set(Calendar.MINUTE, 0)
        cal.set(Calendar.SECOND, 0)
        cal.set(Calendar.MILLISECOND, 0)
        return cal.timeInMillis
    }
}