
package com.example.boardlink.utils

import android.view.View
import android.widget.AdapterView
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.LinearLayout
import android.widget.Spinner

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

/** Puts a list of texts into a dropdown. */
fun Spinner.setItems(items: List<String>) {
    val adapter = ArrayAdapter(context, android.R.layout.simple_spinner_item, items)
    adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
    this.adapter = adapter
}

/** Runs the action every time the user picks a different item. */
fun Spinner.onSelect(action: () -> Unit) {
    onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
        override fun onItemSelected(parent: AdapterView<*>?, view: View?, position: Int, id: Long) {
            action()
        }

        override fun onNothingSelected(parent: AdapterView<*>?) {}
    }
}
