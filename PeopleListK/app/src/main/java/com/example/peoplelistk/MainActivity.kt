package com.example.peoplelistk

import android.os.Bundle
import android.view.View
import android.widget.AdapterView
import android.widget.Button
import android.widget.EditText
import android.widget.ListView
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity

class MainActivity : AppCompatActivity(), AdapterView.OnItemClickListener {

    private lateinit var lvPeople: ListView
    private lateinit var etPersonName: EditText
    private lateinit var btnAddPerson: Button
    private lateinit var tvSelectedInfo: TextView
    private lateinit var tvCount: TextView

    private lateinit var firstNames: Array<String>
    private lateinit var lastNames: Array<String>

    private val people = mutableListOf<Person>()
    private lateinit var adapter: PeopleAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        lvPeople = findViewById(R.id.lvPeople)
        etPersonName = findViewById(R.id.etPersonName)
        btnAddPerson = findViewById(R.id.btnAddPerson)
        tvSelectedInfo = findViewById(R.id.tvSelectedInfo)
        tvCount = findViewById(R.id.tvCount)

        firstNames = resources.getStringArray(R.array.first_names)
        lastNames = resources.getStringArray(R.array.last_names)

        if (savedInstanceState != null) {
            val savedFirst = savedInstanceState.getStringArrayList(KEY_FIRST_NAMES)
            val savedLast = savedInstanceState.getStringArrayList(KEY_LAST_NAMES)
            if (savedFirst != null && savedLast != null && savedFirst.size == savedLast.size) {
                for (i in savedFirst.indices) {
                    people.add(Person(savedFirst[i], savedLast[i]))
                }
            }
        }
        if (people.isEmpty()) {
            generateInitialPeople(INITIAL_PEOPLE_COUNT)
        }

        adapter = PeopleAdapter(this, people)
        if (savedInstanceState != null) {
            adapter.selectedPosition =
                savedInstanceState.getInt(KEY_SELECTED_POS, ListView.INVALID_POSITION)
        }

        lvPeople.adapter = adapter
        lvPeople.onItemClickListener = this

        btnAddPerson.setOnClickListener {
            addPerson()
        }

        updateHeaderInfo()
    }

    private fun generateInitialPeople(count: Int) {
        repeat(count) {
            people.add(createRandomPerson())
        }
    }

    private fun createRandomPerson(): Person {
        val firstName = firstNames.random()
        val lastName = lastNames.random()
        return Person(firstName, lastName)
    }

    private fun addPerson() {
        val input = etPersonName.text.toString().trim()
        val newPerson = if (input.isNotEmpty()) {
            val parts = input.split(Regex("\\s+"), limit = 2)
            etPersonName.text.clear()
            Person(parts[0], parts.getOrElse(1) { "" })
        } else {
            createRandomPerson()
        }

        people.add(newPerson)
        adapter.notifyDataSetChanged()
        updateHeaderInfo()
        lvPeople.smoothScrollToPosition(people.lastIndex)
    }

    override fun onItemClick(parent: AdapterView<*>?, view: View?, position: Int, id: Long) {
        adapter.selectedPosition = position
        adapter.notifyDataSetChanged()
        updateHeaderInfo()
    }

    private fun updateHeaderInfo() {
        tvCount.text = getString(R.string.count_format, people.size)
        val pos = adapter.selectedPosition
        if (pos in people.indices) {
            tvSelectedInfo.text = getString(R.string.selected_format, pos + 1, people[pos].fullName)
        } else {
            tvSelectedInfo.text = getString(R.string.selected_none)
        }
    }

    override fun onSaveInstanceState(outState: Bundle) {
        super.onSaveInstanceState(outState)
        outState.putStringArrayList(KEY_FIRST_NAMES, ArrayList(people.map { it.firstName }))
        outState.putStringArrayList(KEY_LAST_NAMES, ArrayList(people.map { it.lastName }))
        outState.putInt(KEY_SELECTED_POS, adapter.selectedPosition)
    }

    companion object {
        private const val INITIAL_PEOPLE_COUNT = 20
        private const val KEY_FIRST_NAMES = "key_first_names"
        private const val KEY_LAST_NAMES = "key_last_names"
        private const val KEY_SELECTED_POS = "key_selected_pos"
    }
}
