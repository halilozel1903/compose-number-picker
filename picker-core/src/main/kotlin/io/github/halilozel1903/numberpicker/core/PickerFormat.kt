package io.github.halilozel1903.numberpicker.core

/** Small label helpers for wheels. */
public object PickerFormat {

    /** `7` → `07`; negative numbers keep their sign (`-07`). */
    public fun twoDigits(value: Int): String = padded(value, 2)

    /** [value] padded with zeros to [digits] digits. */
    public fun padded(value: Int, digits: Int): String {
        val text = kotlin.math.abs(value.toLong()).toString().padStart(digits, '0')
        return if (value < 0) "-$text" else text
    }
}
