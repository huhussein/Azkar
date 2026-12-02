package com.hussein.adhkar.data

import android.content.Context
import org.json.JSONArray

class AdhkarRepository(private val context: Context) {

    fun loadAllAdhkar(): List<DhikrItem> {
        val jsonString = context.assets.open("adhkar.json")
            .bufferedReader(Charsets.UTF_8)
            .use { it.readText() }

        val jsonArray = JSONArray(jsonString)
        val items = ArrayList<DhikrItem>(jsonArray.length())

        for (i in 0 until jsonArray.length()) {
            val obj = jsonArray.getJSONObject(i)
            val category = obj.getString("category")
            val title = obj.getString("title")
            val text = obj.getString("text")
            val count = if (obj.isNull("count")) null else obj.getString("count")
            val note = if (obj.isNull("note")) null else obj.getString("note")
            val source = obj.getString("source")

            items.add(
                DhikrItem(
                    id = i,
                    category = category,
                    title = title,
                    text = text,
                    count = count,
                    note = note,
                    source = source
                )
            )
        }
        return items
    }
}
