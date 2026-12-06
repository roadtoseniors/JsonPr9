package com.example.jsonpr9

import android.os.Bundle
import android.util.Log
import android.widget.Button
import android.widget.CheckBox
import android.widget.EditText
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.jsonpr9.PlantAdapter
import org.json.JSONObject

class MainActivity : AppCompatActivity() {

    private val adapter = PlantAdapter()
    private var plants = mutableListOf<Plant>()

    private lateinit var tvMessage: TextView
    private lateinit var tvAverage: TextView
    private lateinit var tvJson: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        val etFilter = findViewById<EditText>(R.id.etFilter)
        val btnFilter = findViewById<Button>(R.id.btnFilter)
        val btnReset = findViewById<Button>(R.id.btnReset)
        val btnSort = findViewById<Button>(R.id.btnSort)
        val etName = findViewById<EditText>(R.id.etName)
        val etHeight = findViewById<EditText>(R.id.etHeight)
        val etWater = findViewById<EditText>(R.id.etWater)
        val etColor = findViewById<EditText>(R.id.etColor)
        val cbFlowering = findViewById<CheckBox>(R.id.cbFlowering)
        val btnAdd = findViewById<Button>(R.id.btnAdd)
        val btnTest = findViewById<Button>(R.id.btnTest)
        val recycler = findViewById<RecyclerView>(R.id.recycler)
        tvMessage = findViewById(R.id.tvMessage)
        tvAverage = findViewById(R.id.tvAverage)
        tvJson = findViewById(R.id.tvJson)

        recycler.layoutManager = LinearLayoutManager(this)
        recycler.adapter = adapter

        // 1-2. читаем data.json из res/raw и разбираем
        try {
            val text = resources.openRawResource(R.raw.data)
                .bufferedReader().use { it.readText() }
            plants = PlantParser.parseAll(text).toMutableList()
        } catch (e: Exception) {
            tvMessage.text = "Некорректный JSON: ${e.message}"
        }
        showAll()

        // 4. фильтр: heightCm строго больше введённого числа
        btnFilter.setOnClickListener {
            val value = etFilter.text.toString().trim().toDoubleOrNull()
            if (value == null) {
                etFilter.error = "Введите число"
                return@setOnClickListener
            }
            val result = plants.filter { it.heightCm > value }
            adapter.submit(result)
            tvMessage.text = "Найдено записей: ${result.size}"
        }

        btnReset.setOnClickListener {
            showAll()
        }

        // 5. сортировка по имени по алфавиту
        btnSort.setOnClickListener {
            plants = plants.sortedBy { it.name }.toMutableList()
            showAll()
            tvMessage.text = "Отсортировано по name"
        }

        // 7. новая запись из полей ввода
        btnAdd.setOnClickListener {
            val name = etName.text.toString().trim()
            val height = etHeight.text.toString().trim().toIntOrNull()
            val water = etWater.text.toString().trim()
            val color = etColor.text.toString().trim()

            if (name.isEmpty()) {
                etName.error = "Введите название"
                return@setOnClickListener
            }
            if (height == null) {
                etHeight.error = "Введите число"
                return@setOnClickListener
            }

            // если полив не введён, care будет null
            val care = if (water.isEmpty()) null else Care(water, "—")
            val colors = if (color.isEmpty()) emptyList() else listOf(color)
            val newId = (plants.maxOfOrNull { it.id } ?: 0) + 1

            plants.add(Plant(newId, name, height, cbFlowering.isChecked, care, colors))
            showAll()
            showJson()
        }

        // 8. дополнительно: запись без объекта care
        btnTest.setOnClickListener {
            val testJson = """{"id": 100, "name": "Алоэ", "heightCm": 40, "flowering": false, "colors": ["зелёный"]}"""
            try {
                val plant = PlantParser.parsePlant(JSONObject(testJson))
                plants.add(plant)
                showAll()
                showJson()
                tvMessage.text = "Запись без care добавлена, приложение не упало"
            } catch (e: Exception) {
                tvMessage.text = "Ошибка JSON: ${e.message}"
            }
        }
    }

    // показать весь список + 6. среднее значение heightCm
    private fun showAll() {
        adapter.submit(plants)
        if (plants.isEmpty()) {
            tvAverage.text = "Средняя высота: нет данных"
        } else {
            val avg = plants.map { it.heightCm }.average()
            tvAverage.text = "Средняя высота: ${"%.1f".format(avg)} см"
        }
    }

    // список -> JSON с отступами: в Logcat и на экран
    private fun showJson() {
        val json = PlantParser.toJson(plants)
        Log.d("JSON_LAB", json)
        tvJson.text = json
    }
}
