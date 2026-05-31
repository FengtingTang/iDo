package com.ido.todo.data

enum class TodoPriority(val value: Int) {
    LOW(0),
    MEDIUM(1),
    HIGH(2);

    companion object {
        fun fromValue(value: Int): TodoPriority {
            return entries.firstOrNull { it.value == value } ?: MEDIUM
        }
    }
}
