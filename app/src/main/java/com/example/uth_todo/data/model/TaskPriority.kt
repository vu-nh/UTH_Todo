package com.example.uth_todo.data.model

enum class TaskPriority {
    LOW,
    MEDIUM,
    HIGH;

    fun toApi(): String {
        return when (this) {
            LOW -> "low"
            MEDIUM -> "medium"
            HIGH -> "high"
        }
    }

    fun displayLabel(): String {
        return when (this) {
            LOW -> "Ưu tiên thấp"
            MEDIUM -> "Ưu tiên vừa"
            HIGH -> "Ưu tiên cao"
        }
    }

    companion object {
        fun fromApi(value: String?): TaskPriority {
            return when (value?.lowercase()) {
                "low" -> LOW
                "high" -> HIGH
                else -> MEDIUM
            }
        }
    }
}
