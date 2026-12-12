package com.example.uth_todo.utils

import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import java.util.TimeZone

object DateUtils {

    private val vietnamTimeZone: TimeZone = TimeZone.getTimeZone("Asia/Ho_Chi_Minh")

    fun getTodayIsoDate(): String {
        return SimpleDateFormat("yyyy-MM-dd", Locale.US).apply {
            timeZone = vietnamTimeZone
        }.format(Date())
    }

    fun getOffsetIsoDate(daysOffset: Int): String {
        val cal = Calendar.getInstance(vietnamTimeZone)
        cal.add(Calendar.DAY_OF_YEAR, daysOffset)
        return SimpleDateFormat("yyyy-MM-dd", Locale.US).apply {
            timeZone = vietnamTimeZone
        }.format(cal.time)
    }

    fun getCurrentTimeHHmm(): String {
        return SimpleDateFormat("HH:mm", Locale.US).apply {
            timeZone = vietnamTimeZone
        }.format(Date())
    }

    /**
     * Chuẩn hóa ngày API về định dạng yyyy-MM-dd
     */
    fun normalizeApiDate(value: String?): String? {
        if (value.isNullOrBlank()) return null
        val date = value.trim()

        if (date.matches(Regex("^\\d{4}-\\d{2}-\\d{2}.*"))) {
            return date.take(10)
        }

        val formats = listOf("dd/MM/yyyy", "dd-MM-yyyy")
        for (pattern in formats) {
            try {
                val parser = SimpleDateFormat(pattern, Locale.US).apply {
                    isLenient = false
                    timeZone = vietnamTimeZone
                }
                val parsed = parser.parse(date) ?: continue
                return SimpleDateFormat("yyyy-MM-dd", Locale.US).apply {
                    timeZone = vietnamTimeZone
                }.format(parsed)
            } catch (_: Exception) {
                // Thử định dạng tiếp theo
            }
        }
        return null
    }

    /**
     * Hiển thị ngày giờ thân thiện tiếng Việt (VD: "Hôm nay, 14:00", "Ngày mai, 09:00", "15/12/2026, 08:30")
     */
    fun formatDisplayDateTime(date: String?, time: String?): String {
        val normalized = normalizeApiDate(date)
        val cleanTime = time?.trim().orEmpty()

        if (normalized == null) {
            return cleanTime.ifEmpty { "Chưa đặt thời gian" }
        }

        val today = getTodayIsoDate()
        val tomorrow = getOffsetIsoDate(1)
        val yesterday = getOffsetIsoDate(-1)

        val dayLabel = when (normalized) {
            today -> "Hôm nay"
            tomorrow -> "Ngày mai"
            yesterday -> "Hôm qua"
            else -> {
                try {
                    val parsed = SimpleDateFormat("yyyy-MM-dd", Locale.US).apply {
                        timeZone = vietnamTimeZone
                    }.parse(normalized)
                    if (parsed != null) {
                        SimpleDateFormat("dd/MM/yyyy", Locale.US).apply {
                            timeZone = vietnamTimeZone
                        }.format(parsed)
                    } else {
                        normalized
                    }
                } catch (_: Exception) {
                    normalized
                }
            }
        }

        return if (cleanTime.isNotEmpty()) "$dayLabel, $cleanTime" else dayLabel
    }

    /**
     * Kiểm tra ngày có nằm trước hôm nay hay không
     */
    fun isOverdue(date: String?): Boolean {
        val normalized = normalizeApiDate(date) ?: return false
        return normalized < getTodayIsoDate()
    }

    /**
     * Trả về chỉ số ngày trong tuần hiện tại (0 = T2, ..., 6 = CN) nếu ngày thuộc tuần hiện tại, ngược lại null.
     */
    fun getDayOfWeekIndexInCurrentWeek(date: String?): Int? {
        val normalized = normalizeApiDate(date) ?: return null
        val parser = SimpleDateFormat("yyyy-MM-dd", Locale.US).apply {
            isLenient = false
            timeZone = vietnamTimeZone
        }
        val parsedDate = try {
            parser.parse(normalized)
        } catch (_: Exception) {
            null
        } ?: return null

        val weekStart = Calendar.getInstance(vietnamTimeZone).apply {
            firstDayOfWeek = Calendar.MONDAY
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
            val currentDow = get(Calendar.DAY_OF_WEEK)
            val diffToMonday = if (currentDow == Calendar.SUNDAY) -6 else Calendar.MONDAY - currentDow
            add(Calendar.DAY_OF_YEAR, diffToMonday)
        }

        val weekEnd = (weekStart.clone() as Calendar).apply {
            add(Calendar.DAY_OF_YEAR, 7)
        }

        val targetCal = Calendar.getInstance(vietnamTimeZone).apply {
            time = parsedDate
            set(Calendar.HOUR_OF_DAY, 12)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }

        if (targetCal.before(weekStart) || !targetCal.before(weekEnd)) {
            return null
        }

        val dow = targetCal.get(Calendar.DAY_OF_WEEK)
        return if (dow == Calendar.SUNDAY) 6 else dow - Calendar.MONDAY
    }

    /**
     * Trả về chỉ số của hôm nay trong tuần (0 = T2, ..., 6 = CN)
     */
    fun getTodayDayOfWeekIndex(): Int {
        val cal = Calendar.getInstance(vietnamTimeZone)
        val dow = cal.get(Calendar.DAY_OF_WEEK)
        return if (dow == Calendar.SUNDAY) 6 else dow - Calendar.MONDAY
    }
}
