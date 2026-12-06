package com.example.jsonpr9

import org.json.JSONArray
import org.json.JSONObject

// Разбор и создание JSON вручную (org.json)
object PlantParser {

    // весь документ: {"plants": [...], "total": 3}
    fun parseAll(text: String): List<Plant> {
        val root = JSONObject(text)
        val array = root.getJSONArray("plants")
        val list = mutableListOf<Plant>()
        for (i in 0 until array.length()) {
            list.add(parsePlant(array.getJSONObject(i)))
        }
        return list
    }

    // одна запись
    fun parsePlant(obj: JSONObject): Plant {
        // optJSONObject вернёт null, если ключа нет или там null
        val careObj = obj.optJSONObject("care")
        val care = if (careObj == null) {
            null
        } else {
            Care(careObj.optString("water", "—"), careObj.optString("light", "—"))
        }

        val colors = mutableListOf<String>()
        val colorsArray = obj.optJSONArray("colors")
        if (colorsArray != null) {
            for (i in 0 until colorsArray.length()) {
                colors.add(colorsArray.getString(i))
            }
        }

        return Plant(
            id = obj.getInt("id"),
            name = obj.getString("name"),
            heightCm = obj.optInt("heightCm", 0),
            flowering = obj.optBoolean("flowering", false),
            care = care,
            colors = colors
        )
    }

    // список -> JSON-строка с отступами
    fun toJson(list: List<Plant>): String {
        val array = JSONArray()
        for (p in list) {
            val obj = JSONObject()
            obj.put("id", p.id)
            obj.put("name", p.name)
            obj.put("heightCm", p.heightCm)
            obj.put("flowering", p.flowering)
            if (p.care != null) {
                val careObj = JSONObject()
                careObj.put("water", p.care.water)
                careObj.put("light", p.care.light)
                obj.put("care", careObj)
            }
            obj.put("colors", JSONArray(p.colors))
            array.put(obj)
        }
        val root = JSONObject()
        root.put("plants", array)
        root.put("total", list.size)
        return root.toString(2)
    }
}
