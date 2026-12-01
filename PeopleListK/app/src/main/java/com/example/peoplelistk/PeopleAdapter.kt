package com.example.peoplelistk

import android.content.Context
import android.graphics.Typeface
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ArrayAdapter
import android.widget.ListView
import android.widget.TextView
import androidx.core.content.ContextCompat

class PeopleAdapter(
    context: Context,
    people: MutableList<Person>
) : ArrayAdapter<Person>(context, R.layout.item_person, R.id.tvPersonName, people) {

    var selectedPosition: Int = ListView.INVALID_POSITION

    private class ViewHolder(view: View) {
        val tvIndex: TextView = view.findViewById(R.id.tvPersonIndex)
        val tvName: TextView = view.findViewById(R.id.tvPersonName)
    }

    override fun getView(position: Int, convertView: View?, parent: ViewGroup): View {
        val view = convertView ?: LayoutInflater.from(context)
            .inflate(R.layout.item_person, parent, false)
            .also { it.tag = ViewHolder(it) }

        val holder = view.tag as ViewHolder
        val person = getItem(position)

        holder.tvIndex.text = "${position + 1}."
        holder.tvName.text = person?.fullName.orEmpty()

        val isSelected = position == selectedPosition
        val bgColor = ContextCompat.getColor(
            context,
            if (isSelected) R.color.item_selected_bg else R.color.item_default_bg
        )
        val nameColor = ContextCompat.getColor(
            context,
            if (isSelected) R.color.item_selected_text else R.color.item_default_text
        )
        val indexColor = ContextCompat.getColor(
            context,
            if (isSelected) R.color.item_selected_text else R.color.item_index_default_text
        )

        view.setBackgroundColor(bgColor)
        holder.tvName.setTextColor(nameColor)
        holder.tvName.setTypeface(null, if (isSelected) Typeface.BOLD else Typeface.NORMAL)
        holder.tvIndex.setTextColor(indexColor)

        return view
    }
}
