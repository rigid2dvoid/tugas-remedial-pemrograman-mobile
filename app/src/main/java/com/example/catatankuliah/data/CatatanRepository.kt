package com.example.catatankuliah.data

import android.content.Context
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import org.json.JSONArray
import org.json.JSONObject

/**
 * Repository untuk menyimpan dan memuat Catatan Keuangan secara persisten
 * dengan 4 kolom data (id, judul, nominal, kategori, isi).
 */
class CatatanRepository(context: Context) {
    private val prefs = context.getSharedPreferences("catatan_keuangan_prefs", Context.MODE_PRIVATE)

    private val data = mutableListOf<Catatan>()
    private var idBerikutnya = 1

    private val _catatan = MutableStateFlow<List<Catatan>>(emptyList())
    val catatan: StateFlow<List<Catatan>> = _catatan.asStateFlow()

    init {
        loadFromPrefs()
    }

    private fun loadFromPrefs() {
        try {
            val jsonString = prefs.getString("saved_list", "[]") ?: "[]"
            val jsonArray = JSONArray(jsonString)
            data.clear()
            var maxId = 0
            for (i in 0 until jsonArray.length()) {
                val obj = jsonArray.getJSONObject(i)
                val id = obj.getInt("id")
                val judul = obj.getString("judul")
                val nominal = obj.optString("nominal", "0")
                val kategori = obj.optString("kategori", "Umum")
                val isi = obj.getString("isi")
                data.add(Catatan(id, judul, nominal, kategori, isi))
                if (id > maxId) maxId = id
            }
            idBerikutnya = maxId + 1
            _catatan.value = data.toList()
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    private fun saveToPrefs() {
        try {
            val jsonArray = JSONArray()
            for (item in data) {
                val obj = JSONObject().apply {
                    put("id", item.id)
                    put("judul", item.judul)
                    put("nominal", item.nominal)
                    put("kategori", item.kategori)
                    put("isi", item.isi)
                }
                jsonArray.put(obj)
            }
            prefs.edit().putString("saved_list", jsonArray.toString()).apply()
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    suspend fun muatAwal() {
        delay(300)
        _catatan.value = data.toList()
    }

    suspend fun tambah(judul: String, nominal: String, kategori: String, isi: String) {
        delay(200)
        val newItem = Catatan(
            id = idBerikutnya++,
            judul = judul,
            nominal = nominal,
            kategori = kategori,
            isi = isi
        )
        data.add(newItem)
        saveToPrefs()
        _catatan.value = data.toList()
    }

    suspend fun hapus(id: Int) {
        delay(150)
        data.removeAll { it.id == id }
        saveToPrefs()
        _catatan.value = data.toList()
    }
}
