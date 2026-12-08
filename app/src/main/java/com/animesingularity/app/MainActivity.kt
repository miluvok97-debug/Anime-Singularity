package com.animesingularity.app

import android.app.Activity
import android.os.Bundle
import android.graphics.Color
import android.graphics.Typeface
import android.view.Gravity
import android.view.View
import android.widget.*
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL
import java.io.OutputStreamWriter
import java.util.concurrent.Executors

class MainActivity : Activity() {
    private val worker = Executors.newSingleThreadExecutor()
    private lateinit var queryInput: EditText
    private lateinit var output: LinearLayout
    private lateinit var status: TextView
    private var mode = "ANIME"

    private val bg = Color.rgb(7, 9, 20)
    private val panel = Color.rgb(20, 20, 43)
    private val purple = Color.rgb(177, 130, 255)
    private val cyan = Color.rgb(75, 220, 255)
    private val white = Color.rgb(238, 239, 255)
    private val muted = Color.rgb(165, 166, 195)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.statusBarColor = bg
        window.navigationBarColor = bg

        val scroll = ScrollView(this).apply { setBackgroundColor(bg) }
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(22, 28, 22, 28)
            setBackgroundColor(bg)
        }
        scroll.addView(root)
        setContentView(scroll)

        root.addView(label("ANIME SINGULARITY ∞", 27f, purple, true))
        root.addView(label("MULTI-ENGINE ANIME INTELLIGENCE", 11f, cyan, true))
        root.addView(space(22))
        val statusPanel = panel()
        status = label("● ONLINE  |  AniList adatbázis elérhető kereséshez", 12f, cyan, false)
        statusPanel.addView(status)
        root.addView(statusPanel)
        root.addView(space(20))
        root.addView(label("Mit szeretnél megtalálni?", 18f, white, true))
        root.addView(space(8))

        queryInput = EditText(this).apply {
            hint = "Anime vagy karakter neve..."
            setHintTextColor(muted)
            setTextColor(white)
            textSize = 16f
            singleLine = true
            setPadding(16, 14, 16, 14)
            setBackgroundColor(panel)
        }
        root.addView(queryInput, LinearLayout.LayoutParams(-1, -2))
        root.addView(space(12))

        val modes = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL }
        val animeBtn = button("ANIME KERESÉS")
        val charBtn = button("KARAKTER KERESÉS")
        animeBtn.setOnClickListener { mode = "ANIME"; search() }
        charBtn.setOnClickListener { mode = "CHARACTER"; search() }
        modes.addView(animeBtn, LinearLayout.LayoutParams(0, -2, 1f))
        modes.addView(charBtn, LinearLayout.LayoutParams(0, -2, 1f).apply { leftMargin = 8 })
        root.addView(modes)
        root.addView(space(20))
        root.addView(label("TALÁLATOK", 15f, purple, true))
        root.addView(space(8))
        output = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }
        root.addView(output)
        addResult("Kezdéshez írj be egy anime- vagy karakternevet, majd válaszd ki a keresést.")
        root.addView(space(24))
        root.addView(label("v1.0 • Android MVP • Ingyenes AniList GraphQL kapcsolat", 10f, muted, false))
    }

    private fun search() {
        val term = queryInput.text.toString().trim()
        if (term.isEmpty()) {
            status.text = "Írj be egy keresési kifejezést."
            return
        }
        status.text = "● KERESÉS FOLYAMATBAN..."
        output.removeAllViews()
        addResult("Kapcsolódás az AniList adatbázishoz…")
        worker.execute {
            try {
                val query = if (mode == "ANIME") {
                    """query (${'$'}search: String) {
                      Page(page: 1, perPage: 8) {
                        media(search: ${'$'}search, type: ANIME, sort: SEARCH_MATCH) {
                          id title { romaji english native }
                          seasonYear format episodes averageScore
                          description(asHtml: false)
                          siteUrl
                        }
                      }
                    }"""
                } else {
                    """query (${'$'}search: String) {
                      Page(page: 1, perPage: 8) {
                        characters(search: ${'$'}search, sort: SEARCH_MATCH) {
                          id name { full native }
                          description(asHtml: false)
                          siteUrl
                        }
                      }
                    }"""
                }
                val payload = JSONObject()
                    .put("query", query)
                    .put("variables", JSONObject().put("search", term))
                val conn = (URL("https://anilist.co").openConnection() as HttpURLConnection)
                conn.requestMethod = "POST"
                conn.connectTimeout = 15000
                conn.readTimeout = 20000
                conn.doOutput = true
                conn.setRequestProperty("Content-Type", "application/json")
                conn.setRequestProperty("Accept", "application/json")
                OutputStreamWriter(conn.outputStream, Charsets.UTF_8).use { it.write(payload.toString()) }
                val response = conn.inputStream.bufferedReader().use { it.readText() }
                val json = JSONObject(response)
                val page = json.getJSONObject("data").getJSONObject("Page")
                val arr = if (mode == "ANIME") page.getJSONArray("media") else page.getJSONArray("characters")
                runOnUiThread {
                    output.removeAllViews()
                    status.text = "● KÉSZ  |  ${arr.length()} találat"
                    if (arr.length() == 0) addResult("Nincs találat. Próbálj másik írásmódot.")
                    for (i in 0 until arr.length()) {
                        val item = arr.getJSONObject(i)
                        if (mode == "ANIME") {
                            val title = item.getJSONObject("title")
                            val name = title.optString("english").ifBlank { title.optString("romaji") }
                            val native = title.optString("native")
                            val desc = clean(item.optString("description"))
                            val meta = listOf(
                                item.optString("format"),
                                item.optInt("seasonYear").takeIf { it > 0 }?.toString(),
                                item.optInt("episodes").takeIf { it > 0 }?.let { "$it epizód" },
                                item.optInt("averageScore").takeIf { it > 0 }?.let { "$it/100" }
                            ).filterNotNull().filter { it.isNotBlank() }.joinToString(" • ")
                            addResult("$name\n$native\n$meta\n\n${desc.take(420)}\n\n${item.optString("siteUrl")}")
                        } else {
                            val nameObj = item.getJSONObject("name")
                            val name = nameObj.optString("full")
                            val native = nameObj.optString("native")
                            val desc = clean(item.optString("description"))
                            addResult("$name\n$native\n\n${desc.take(420)}\n\n${item.optString("siteUrl")}")
                        }
                    }
                }
            } catch (e: Exception) {
                runOnUiThread {
                    status.text = "● KERESÉSI HIBA"
                    output.removeAllViews()
                    addResult("Nem sikerült elérni az AniListet.\nEllenőrizd az internetkapcsolatot, majd próbáld újra.\n\nTechnikai részlet: ${e.localizedMessage ?: "ismeretlen hiba"}")
                }
            }
        }
    }

    private fun clean(s: String): String =
        s.replace(Regex("<[^>]*>"), " ").replace("&amp;", "&")
            .replace("&quot;", "\"").replace("&#039;", "'")
            .replace(Regex("\\s+"), " ").trim()

    private fun addResult(text: String) {
        val card = panel()
        val tv = label(text, 13f, white, false)
        tv.setLineSpacing(5f, 1f)
        card.addView(tv)
        val lp = LinearLayout.LayoutParams(-1, -2)
        lp.bottomMargin = 10
        output.addView(card, lp)
    }

    private fun panel() = LinearLayout(this).apply {
        orientation = LinearLayout.VERTICAL
        setPadding(16, 16, 16, 16)
        setBackgroundColor(panel)
    }

    private fun label(text: String, size: Float, color: Int, bold: Boolean): TextView =
        TextView(this).apply {
            this.text = text
            textSize = size
            setTextColor(color)
            if (bold) typeface = Typeface.DEFAULT_BOLD
        }

    private fun button(text: String) = Button(this).apply {
        this.text = text
        textSize = 11f
        setTextColor(Color.WHITE)
        setBackgroundColor(Color.rgb(85, 55, 145))
        isAllCaps = false
    }

    private fun space(height: Int) = View(this).apply {
        layoutParams = LinearLayout.LayoutParams(1, height)
    }

    override fun onDestroy() {
        worker.shutdownNow()
        super.onDestroy()
    }
}
