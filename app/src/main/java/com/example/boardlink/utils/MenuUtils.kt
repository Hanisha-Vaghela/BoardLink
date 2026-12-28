
package com.example.boardlink.utils

import android.widget.Button
import android.widget.LinearLayout

fun LinearLayout.addMenuButtons(
    menuItems: List<String>,
    onClick: (String) -> Unit
) {
    removeAllViews()

    menuItems.forEach { item ->
        val button = Button(context)

        button.text = item
        button.isAllCaps = false

        button.setOnClickListener {
            onClick(item)
        }

        addView(button)
    }
}
