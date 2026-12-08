package com.example.data.ai

import android.graphics.Bitmap
import android.util.Base64
import android.util.Log
import com.aistudio.skoolzzhs.shared.sync.SupabaseEndpointConfig
import com.aistudio.skoolzzhs.shared.sync.SupabaseSyncClient
import com.google.firebase.Firebase
import com.google.firebase.ai.GenerativeModel
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.QuotaExceededException
import com.google.firebase.ai.type.RequestTimeoutException
import com.google.firebase.ai.type.Schema
import com.google.firebase.ai.type.ServerException
import com.google.firebase.ai.type.ThinkingLevel
import com.google.firebase.ai.type.content
import com.google.firebase.ai.type.generationConfig
import com.google.firebase.ai.type.thinkingConfig
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.withTimeout
import org.json.JSONArray
import org.json.JSONObject
import java.io.ByteArrayOutputStream

private const val TAG = "SkoolzzAiRepo"
private const val PRIMARY_TIMEOUT_MS = 25_000L
private const val FALLBACK_TIMEOUT_MS = 35_000L

private val TRANSIENT_HTTP_STATUS_REGEX = Regex("\\b(?:429|503|504)\\b")
private val NON_TRANSIENT_HTTP_STATUS_REGEX = Regex("\\b(?:400|401|403)\\b")
private val TRANSIENT_SERVER_ERROR_PHRASES = listOf(
    "unavailable",
    "overloaded",
    "high demand",
    "resource exhausted",
    "resource_exhausted",
    "quota",
    "rate limit",
    "too many requests",
    "deadline exceeded",
)

data class PresentationSlide(
    val slideNumber: Int,
    val title: String,
    val bulletPoints: List<String>,
    val assignedMember: String,
    val memberColorHex: String,
    val speakerScript: String,
    val estimatedMinutes: Int,
    val sourceCitation: String
)

data class GeneratedPresentation(
    val title: String,
    val slides: List<PresentationSlide>
)

data class ScanAnalysisResult(
    val documentType: String,
    val suggestedCeCode: String,
    val title: String,
    val correctedOcrText: String,
    val uncertainWords: String,
    val qrNotice: String
)

data class AiOutcome<T>(
    val value: T,
    val isPlaceholder: Boolean,
    val notice: String? = null
)

interface AiRepository {
    fun sanitizePii(raw: String): String

    suspend fun streamTextAnalysis(
        prompt: String,
        onChunk: (String) -> Unit
    ): AiOutcome<String>

    suspend fun streamMultimodalAnalysis(
        prompt: String,
        images: List<Bitmap>,
        onChunk: (String) -> Unit
    ): AiOutcome<String> = streamTextAnalysis(prompt, onChunk)

    suspend fun analyzeImageDiagram(
        bitmap: Bitmap,
        contextTitle: String
    ): AiOutcome<String>

    suspend fun analyzeScannedDocument(
        bitmap: Bitmap?,
        rawNotes: String
    ): AiOutcome<ScanAnalysisResult>

    suspend fun generateGroupPresentation(
        topic: String,
        participantNames: List<String>,
        totalMinutes: Int,
        themeName: String,
        sourceContext: String,
        attachmentImages: List<Bitmap> = emptyList()
    ): AiOutcome<GeneratedPresentation>
}

private const val PLACEHOLDER_NOTICE =
    "Hinweis: Live-KI nutzt Supabase Edge Function „skoolzz-ai“ oder Firebase AI Logic (Gemini). Aktuell wird eine gekennzeichnete Beispielantwort angezeigt."

class PlaceholderAiRepository : AiRepository {

    override fun sanitizePii(raw: String): String {
        val emailRegex = Regex("[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}")
        val phoneRegex = Regex("\\+?\\d[\\d\\s\\-/]{6,}\\d")
        return raw
            .replace(emailRegex, "[E-MAIL ENTFERNT]")
            .replace(phoneRegex, "[NUMMER ENTFERNT]")
    }

    override suspend fun streamTextAnalysis(
        prompt: String,
        onChunk: (String) -> Unit
    ): AiOutcome<String> {
        val clean = sanitizePii(prompt).trim()
        val response = when {
            clean.contains("Extrahiere alle Unterrichtsstunden", ignoreCase = true) -> {
                "[Beispielantwort • Platzhalter]\n" +
                    "Pflegeprozess & Vitalzeichen | CE 01 • Pflegeprozess | R 204 | Fr. Weber | 08:00-09:30\n" +
                    "Hygieneplan & Desinfektion | CE 02 • Hygiene | R 108 | Hr. Klein | 09:50-11:20"
            }
            clean.contains("Extrahiere alle Aufgaben", ignoreCase = true) -> {
                "[Beispielantwort • Platzhalter]\n" +
                    "Vitalzeichen-Protokoll vervollständigen | CE 01 | Blutdruck- und Pulswerte aus Fallbeispiel auswerten | 2\n" +
                    "Händedesinfektion 5 Momente wiederholen | CE 02 | Einwirkzeit und Indikationen schriftlich notieren | 4"
            }
            clean.contains("strukturierte Unterrichtsnotizen", ignoreCase = true) -> {
                "[Beispielantwort • Platzhalter]\n" +
                    "• Kernaussage: Systematische Pflegebeobachtung & Dokumentation aller Vitalzeichen.\n" +
                    "• Praxisregel: Normwerte abgleichen und Abweichungen sofort im Team melden.\n" +
                    "• Kontrollfrage: Welche Sofortmaßnahmen sind bei veränderten Vitalparametern erforderlich?"
            }
            clean.contains("Pflegefachbegriff", ignoreCase = true) -> {
                val term = clean.substringAfter("'", "").substringBefore("'", "Pflegebegriff")
                "[Beispielantwort • Platzhalter für „$term“]\n" +
                    "• Pflegepraxis: Systematische Beobachtung von Atmung, Puls, Blutdruck und Hautkolorit.\n" +
                    "• Vitalzeichen-Relevanz: Abweichungen sofort dokumentieren und im Team melden.\n" +
                    "• Quelle: \$koolZZ HS PFA 26.27b Beispiel-Kompendium."
            }
            else -> {
                "[Beispielantwort • Platzhalter]\n" +
                    "Zusammenfassung der ausgewählten PFA 26.27b Lernmaterialien:\n" +
                    "1. Kerninhalte strukturiert nach Beobachtungskriterien und Pflegeplanung.\n" +
                    "2. Dokumentierte Vitalwerte stets mit Ausgangsbefund vergleichen.\n" +
                    "3. Prüfungsfragen:\n" +
                    "   - Welche Sofortmaßnahmen gelten bei akuter Atemnot?\n" +
                    "   - Wie unterscheidet man objektive und subjektive Pflegeinformationen?\n" +
                    "   - Welche Hygieneschritte sind vor dem Verbandswechsel Pflicht?"
            }
        }
        onChunk(response)
        return AiOutcome(value = response, isPlaceholder = true, notice = PLACEHOLDER_NOTICE)
    }

    override suspend fun streamMultimodalAnalysis(
        prompt: String,
        images: List<Bitmap>,
        onChunk: (String) -> Unit
    ): AiOutcome<String> = streamTextAnalysis(prompt, onChunk)

    override suspend fun analyzeImageDiagram(
        bitmap: Bitmap,
        contextTitle: String
    ): AiOutcome<String> {
        val cleanTitle = sanitizePii(contextTitle).ifBlank { "Abbildung" }
        val text = "[Beispielantwort • Platzhalter zur Bildanalyse „$cleanTitle“ (${bitmap.width}×${bitmap.height} px)]\n" +
            "• Sichtbare Struktur: Anatomische Darstellung mit funktionellen Leitungsbahnen.\n" +
            "• Pflegepraxis-Bezug: Relevante Vitalzeichen (Puls, RR, SpO₂) regelmäßig erfassen und Auffälligkeiten dokumentieren.\n" +
            "• Hinweis: Dies ist eine lokal erzeugte Beispielantwort ohne aktiven Cloud-KI-Endpunkt."
        return AiOutcome(value = text, isPlaceholder = true, notice = PLACEHOLDER_NOTICE)
    }

    override suspend fun analyzeScannedDocument(
        bitmap: Bitmap?,
        rawNotes: String
    ): AiOutcome<ScanAnalysisResult> {
        val cleanNotes = sanitizePii(rawNotes).trim()
        val cePattern = Regex("CE\\s?\\d{1,2}", RegexOption.IGNORE_CASE).find(cleanNotes)?.value?.uppercase()
        val guessedCe = cePattern ?: ""
        val result = ScanAnalysisResult(
            documentType = if (bitmap != null) "Foto-Scan / Arbeitsblatt (Beispiel)" else "Notiz-Scan (Beispiel)",
            suggestedCeCode = guessedCe,
            title = if (guessedCe.isNotBlank()) "Beispiel-Scan PFA 26.27b ($guessedCe)" else "Beispiel-Scan PFA 26.27b",
            correctedOcrText = cleanNotes.ifBlank { "[Beispielantwort] Erkannter Pflege-Lerninhalt zur weiteren Bearbeitung." },
            uncertainWords = "Tachykardie, Dyspnoe",
            qrNotice = ""
        )
        return AiOutcome(value = result, isPlaceholder = true, notice = PLACEHOLDER_NOTICE)
    }

    override suspend fun generateGroupPresentation(
        topic: String,
        participantNames: List<String>,
        totalMinutes: Int,
        themeName: String,
        sourceContext: String,
        attachmentImages: List<Bitmap>
    ): AiOutcome<GeneratedPresentation> {
        val cleanTopic = sanitizePii(topic).ifBlank { "Pflegepraxis PFA 26.27b" }
        val members = participantNames.ifEmpty { listOf("Team PFA 26.27b") }
        val colors = listOf("#00E5CC", "#9D4EDD", "#FF4D8D", "#38BDF8")
        val perSlideMinutes = (totalMinutes / (members.size + 1).coerceAtLeast(2)).coerceAtLeast(1)

        val slides = buildList {
            add(
                PresentationSlide(
                    slideNumber = 1,
                    title = "$cleanTopic (Beispiel-Titelblatt)",
                    bulletPoints = listOf(
                        "Klasse PFA 26.27b • Design: $themeName",
                        "Gruppe: ${members.joinToString(", ")}",
                        "Datum: 07.12.2026 • Beispielmodus"
                    ),
                    assignedMember = members.first(),
                    memberColorHex = colors.first(),
                    speakerScript = "[Beispiel-Sprechertext] Herzlich willkommen zu unserer Gruppenpräsentation zum Thema $cleanTopic. Nächste Folie.",
                    estimatedMinutes = perSlideMinutes,
                    sourceCitation = "PFA 26.27b Lernmaterial (Beispiel)"
                )
            )
            members.forEachIndexed { idx, member ->
                add(
                    PresentationSlide(
                        slideNumber = idx + 2,
                        title = "Schwerpunkt ${idx + 1}: Pflege & Beobachtung",
                        bulletPoints = listOf(
                            "Systematische Krankenbeobachtung & Dokumentation",
                            "Sichere Hygiene- und Vitalzeichenstandards anwenden",
                            "Praxistransfer für den Stationsalltag"
                        ),
                        assignedMember = member,
                        memberColorHex = colors[(idx + 1) % colors.size],
                        speakerScript = "[Beispiel-Sprechertext für $member] Auf dieser Folie fassen wir die wichtigsten Praxisregeln zusammen und übergeben danach weiter.",
                        estimatedMinutes = perSlideMinutes,
                        sourceCitation = "Fachbuch PFA 26.27b, S. ${42 + idx * 18}"
                    )
                )
            }
        }
        return AiOutcome(
            value = GeneratedPresentation(title = "$cleanTopic (Beispiel)", slides = slides),
            isPlaceholder = true,
            notice = PLACEHOLDER_NOTICE
        )
    }
}

/**
 * Routet KI-Anfragen ausschließlich über das [AiRepository]-Interface:
 * 1) Wenn Supabase konfiguriert ist, wird vorrangig die Supabase Edge Function `skoolzz-ai` genutzt.
 * 2) Wenn keine Supabase-Edge-Function aktiv ist und [useFirebaseAi] aktiv ist, nutzt die App
 *    direkt Gemini via Firebase AI Logic (`gemini-4-hydrogen` + automatisches `gemini-3.5-flash-lite` Failover).
 * 3) In reinen JVM-Tests ohne Android-Kontext greift [PlaceholderAiRepository].
 */
class SkoolzzAiRepository(
    private val supabaseClient: SupabaseSyncClient = SupabaseSyncClient(),
    private val fallbackRepo: AiRepository = PlaceholderAiRepository(),
    private val configProvider: () -> SupabaseEndpointConfig = { SupabaseEndpointConfig("", "") },
    private val useFirebaseAi: Boolean = false
) : AiRepository {

    private val systemPrompt = content {
        text(
            "Du bist ein präziser, fachlich korrekter Assistent für die Pflegefachassistenz-Klasse PFA 26.27b (\$koolZZ HS). " +
                "Antworte klar strukturiert auf Deutsch, ohne unnötige Floskeln."
        )
    }

    private fun createTextModel(modelName: String, level: ThinkingLevel): GenerativeModel =
        Firebase.ai.generativeModel(
            modelName = modelName,
            systemInstruction = systemPrompt,
            generationConfig = generationConfig {
                thinkingConfig = thinkingConfig {
                    thinkingLevel = level
                }
            }
        )

    private val primaryTextModel by lazy {
        createTextModel("gemini-4-hydrogen", ThinkingLevel.LOW)
    }

    private val fallbackTextModel by lazy {
        createTextModel("gemini-3.5-flash-lite", ThinkingLevel.MINIMAL)
    }

    private val scanAnalysisSchema by lazy {
        Schema.obj(
            properties = mapOf(
                "documentType" to Schema.string("Art des Dokuments, z. B. Arbeitsblatt, Buchseite oder Mitschrift"),
                "suggestedCeCode" to Schema.string("Nur wenn eindeutig erkennbar z. B. CE 03, sonst leerer String"),
                "title" to Schema.string("Kurzer prägnanter Dokumenttitel"),
                "correctedOcrText" to Schema.string("Bereinigter und rechtschreibgeprüfter deutscher Text"),
                "uncertainWords" to Schema.string("Kommagetrennte schwer lesbare Begriffe oder leerer String"),
                "qrNotice" to Schema.string("Optionaler Hinweis falls ein QR-Code im Text erwähnt wird, sonst leer")
            ),
            optionalProperties = listOf("uncertainWords", "qrNotice")
        )
    }

    private val presentationSchema by lazy {
        Schema.obj(
            properties = mapOf(
                "title" to Schema.string("Präsentationstitel"),
                "slides" to Schema.array(
                    items = Schema.obj(
                        properties = mapOf(
                            "slideNumber" to Schema.integer("Fortlaufende Foliennummer ab 1"),
                            "title" to Schema.string("Folientitel"),
                            "bulletPoints" to Schema.array(
                                items = Schema.string("Prägnanter Stichpunkt"),
                                description = "2 bis 4 Stichpunkte für die Folie"
                            ),
                            "assignedMember" to Schema.string("Zugewiesenes Gruppenmitglied"),
                            "speakerScript" to Schema.string("Gesprochener Vortragstext auf Deutsch"),
                            "estimatedMinutes" to Schema.integer("Vortragsdauer in Minuten (>= 1)"),
                            "sourceCitation" to Schema.string("Quellenangabe aus Material oder Fachbuch PFA 26.27b")
                        )
                    ),
                    description = "Mindestens eine Titelfolie plus mindestens eine Folie je Gruppenmitglied"
                )
            )
        )
    }

    private fun createStructuredModel(
        modelName: String,
        level: ThinkingLevel,
        schema: Schema,
        maxTokens: Int
    ): GenerativeModel = Firebase.ai.generativeModel(
        modelName = modelName,
        systemInstruction = systemPrompt,
        generationConfig = generationConfig {
            responseMimeType = "application/json"
            responseSchema = schema
            maxOutputTokens = maxTokens
            thinkingConfig = thinkingConfig {
                thinkingLevel = level
            }
        }
    )

    private val primaryScanModel by lazy {
        createStructuredModel("gemini-4-hydrogen", ThinkingLevel.LOW, scanAnalysisSchema, 4096)
    }

    private val fallbackScanModel by lazy {
        createStructuredModel("gemini-3.5-flash-lite", ThinkingLevel.MINIMAL, scanAnalysisSchema, 4096)
    }

    private val primaryPresentationModel by lazy {
        createStructuredModel("gemini-4-hydrogen", ThinkingLevel.LOW, presentationSchema, 8192)
    }

    private val fallbackPresentationModel by lazy {
        createStructuredModel("gemini-3.5-flash-lite", ThinkingLevel.MINIMAL, presentationSchema, 8192)
    }

    private fun isTransientAiFailure(e: Exception): Boolean {
        if (e is RequestTimeoutException || e is QuotaExceededException) {
            return true
        }
        if (e is ServerException) {
            val message = e.message.orEmpty().lowercase()
            if ("app check" in message || NON_TRANSIENT_HTTP_STATUS_REGEX.containsMatchIn(message)) {
                return false
            }
            return TRANSIENT_HTTP_STATUS_REGEX.containsMatchIn(message) ||
                TRANSIENT_SERVER_ERROR_PHRASES.any { phrase -> phrase in message }
        }
        return false
    }

    private suspend fun <T> runWithFallback(
        primary: GenerativeModel,
        fallback: GenerativeModel,
        block: suspend (GenerativeModel) -> T
    ): T {
        try {
            return withTimeout(PRIMARY_TIMEOUT_MS) { block(primary) }
        } catch (e: TimeoutCancellationException) {
            currentCoroutineContext().ensureActive()
            Log.w(TAG, "Primary model timed out after ${PRIMARY_TIMEOUT_MS}ms; falling back", e)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            if (!isTransientAiFailure(e)) {
                throw e
            }
            Log.w(TAG, "Primary model hit transient error; falling back", e)
        }
        return withTimeout(FALLBACK_TIMEOUT_MS) { block(fallback) }
    }

    override fun sanitizePii(raw: String): String = fallbackRepo.sanitizePii(raw)

    override suspend fun streamTextAnalysis(
        prompt: String,
        onChunk: (String) -> Unit
    ): AiOutcome<String> = streamMultimodalAnalysis(prompt, emptyList(), onChunk)

    override suspend fun streamMultimodalAnalysis(
        prompt: String,
        images: List<Bitmap>,
        onChunk: (String) -> Unit
    ): AiOutcome<String> {
        val cleanPrompt = sanitizePii(prompt)
        val safeImages = images.take(4).map { scaleBitmapForAi(it) }
        val cfg = configProvider()
        if (cfg.isConfigured) {
            val body = JSONObject().apply {
                put("action", "text_analysis")
                put("prompt", cleanPrompt)
                if (safeImages.isNotEmpty()) {
                    put("imagesBase64", JSONArray(safeImages.map { bitmapToBase64Jpeg(it) }))
                }
            }.toString()
            val edge = supabaseClient.invokeEdgeFunction(cfg, "skoolzz-ai", body)
            if (edge.success) {
                val obj = runCatching { JSONObject(edge.responseBody) }.getOrNull()
                val text = obj?.optString("text")?.ifBlank { edge.responseBody } ?: edge.responseBody
                if (text.isNotBlank()) {
                    onChunk(text)
                    return AiOutcome(value = text, isPlaceholder = false, notice = null)
                }
            }
        }

        if (!useFirebaseAi) {
            return fallbackRepo.streamMultimodalAnalysis(cleanPrompt, safeImages, onChunk)
        }

        val fullText = try {
            runWithFallback(primaryTextModel, fallbackTextModel) { model ->
                val accumulated = StringBuilder()
                val flow = if (safeImages.isEmpty()) {
                    model.generateContentStream(cleanPrompt)
                } else {
                    val multimodalPrompt = content {
                        safeImages.forEach { img -> image(img) }
                        text(cleanPrompt)
                    }
                    model.generateContentStream(multimodalPrompt)
                }
                flow.collect { chunk ->
                    val delta = chunk.text
                    if (!delta.isNullOrEmpty()) {
                        accumulated.append(delta)
                        onChunk(accumulated.toString())
                    }
                }
                accumulated.toString()
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.e(TAG, "Gemini streamMultimodalAnalysis failed", e)
            throw e
        }
        if (fullText.isBlank()) {
            throw IllegalStateException("Gemini hat eine leere Antwort zurückgegeben.")
        }
        return AiOutcome(value = fullText, isPlaceholder = false, notice = null)
    }

    override suspend fun analyzeImageDiagram(
        bitmap: Bitmap,
        contextTitle: String
    ): AiOutcome<String> {
        val cleanTitle = sanitizePii(contextTitle)
        val cfg = configProvider()
        if (cfg.isConfigured) {
            val b64 = bitmapToBase64Jpeg(bitmap)
            val body = JSONObject().apply {
                put("action", "image_diagram")
                put("title", cleanTitle)
                put("imageBase64", b64)
            }.toString()
            val edge = supabaseClient.invokeEdgeFunction(cfg, "skoolzz-ai", body)
            if (edge.success) {
                val obj = runCatching { JSONObject(edge.responseBody) }.getOrNull()
                val text = obj?.optString("text")?.ifBlank { edge.responseBody } ?: edge.responseBody
                if (text.isNotBlank()) {
                    return AiOutcome(value = text, isPlaceholder = false, notice = null)
                }
            }
        }

        if (!useFirebaseAi) {
            return fallbackRepo.analyzeImageDiagram(bitmap, cleanTitle)
        }

        val scaled = scaleBitmapForAi(bitmap)
        val prompt = content {
            image(scaled)
            text(
                "Analysiere diese Lern-Abbildung zum Thema „${cleanTitle.ifBlank { "Pflegeabbildung" }}“ " +
                    "für die Pflegefachassistenz (PFA 26.27b): 1) Sichtbare Strukturen/Prozesse, " +
                    "2) Relevanz für Vitalzeichen & Krankenbeobachtung, 3) 2 kurze Kontrollfragen."
            )
        }
        val fullText = try {
            runWithFallback(primaryTextModel, fallbackTextModel) { model ->
                val accumulated = StringBuilder()
                model.generateContentStream(prompt).collect { chunk ->
                    val delta = chunk.text
                    if (!delta.isNullOrEmpty()) {
                        accumulated.append(delta)
                    }
                }
                accumulated.toString()
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.e(TAG, "Gemini analyzeImageDiagram failed", e)
            throw e
        }
        if (fullText.isBlank()) {
            throw IllegalStateException("Bildanalyse lieferte keine Antwort.")
        }
        return AiOutcome(value = fullText, isPlaceholder = false, notice = null)
    }

    override suspend fun analyzeScannedDocument(
        bitmap: Bitmap?,
        rawNotes: String
    ): AiOutcome<ScanAnalysisResult> {
        val cleanNotes = sanitizePii(rawNotes)
        val cfg = configProvider()
        if (cfg.isConfigured) {
            val body = JSONObject().apply {
                put("action", "scan_analysis")
                put("notes", cleanNotes)
                if (bitmap != null) put("imageBase64", bitmapToBase64Jpeg(bitmap))
            }.toString()
            val edge = supabaseClient.invokeEdgeFunction(cfg, "skoolzz-ai", body)
            if (edge.success) {
                val parsed = runCatching {
                    val obj = JSONObject(edge.responseBody)
                    ScanAnalysisResult(
                        documentType = obj.optString("documentType", "Arbeitsblatt"),
                        suggestedCeCode = obj.optString("suggestedCeCode", ""),
                        title = obj.optString("title", "Neuer Scan PFA 26.27b"),
                        correctedOcrText = obj.optString("correctedOcrText", cleanNotes),
                        uncertainWords = obj.optString("uncertainWords", ""),
                        qrNotice = obj.optString("qrNotice", "")
                    )
                }.getOrNull()
                if (parsed != null) {
                    return AiOutcome(value = parsed, isPlaceholder = false, notice = null)
                }
            }
        }

        if (!useFirebaseAi) {
            return fallbackRepo.analyzeScannedDocument(bitmap, cleanNotes)
        }

        val instruction = """
            Analysiere diesen Schul-Scan für die Pflegefachassistenz (Klasse PFA 26.27b).
            Korrigiere OCR-Fehler im Text behutsam und benenne einen passenden Dokumenttitel.
            Wichtig (Zero-CE-Regel): Trage bei suggestedCeCode nur dann einen CE-Code (z. B. CE 03) ein, wenn er explizit im Dokument oder Text steht; sonst "".
            Erkannter OCR-Text:
            ${cleanNotes.ifBlank { "(Kein OCR-Vortext, bitte Bild direkt auslesen)" }}
        """.trimIndent()

        val prompt = content {
            if (bitmap != null) {
                image(scaleBitmapForAi(bitmap))
            }
            text(instruction)
        }

        val jsonString = try {
            runWithFallback(primaryScanModel, fallbackScanModel) { model ->
                val buffer = StringBuilder()
                model.generateContentStream(prompt).collect { chunk ->
                    buffer.append(chunk.text.orEmpty())
                }
                buffer.toString()
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.e(TAG, "Gemini analyzeScannedDocument failed", e)
            throw e
        }
        if (jsonString.isBlank()) {
            throw IllegalStateException("Scan-Analyse lieferte leeres JSON.")
        }
        val obj = JSONObject(jsonString)
        val parsed = ScanAnalysisResult(
            documentType = obj.optString("documentType", "Arbeitsblatt"),
            suggestedCeCode = obj.optString("suggestedCeCode", ""),
            title = obj.optString("title", "Neuer Scan PFA 26.27b"),
            correctedOcrText = obj.optString("correctedOcrText", cleanNotes),
            uncertainWords = obj.optString("uncertainWords", ""),
            qrNotice = obj.optString("qrNotice", "")
        )
        return AiOutcome(value = parsed, isPlaceholder = false, notice = null)
    }

    override suspend fun generateGroupPresentation(
        topic: String,
        participantNames: List<String>,
        totalMinutes: Int,
        themeName: String,
        sourceContext: String,
        attachmentImages: List<Bitmap>
    ): AiOutcome<GeneratedPresentation> {
        val cleanTopic = sanitizePii(topic)
        val cleanSources = sanitizePii(sourceContext)
        val safeImages = attachmentImages.take(4).map { scaleBitmapForAi(it) }
        val members = participantNames.ifEmpty { listOf("Team PFA 26.27b") }
        val colors = listOf("#00E5CC", "#9D4EDD", "#FF4D8D", "#38BDF8")

        val cfg = configProvider()
        if (cfg.isConfigured) {
            val body = JSONObject().apply {
                put("action", "group_presentation")
                put("topic", cleanTopic)
                put("participants", JSONArray(members))
                put("totalMinutes", totalMinutes)
                put("themeName", themeName)
                put("sourceContext", cleanSources)
                if (safeImages.isNotEmpty()) {
                    put("imagesBase64", JSONArray(safeImages.map { bitmapToBase64Jpeg(it) }))
                }
            }.toString()
            val edge = supabaseClient.invokeEdgeFunction(cfg, "skoolzz-ai", body)
            if (edge.success) {
                val parsed = runCatching {
                    val obj = JSONObject(edge.responseBody)
                    val slidesArray = obj.getJSONArray("slides")
                    val slides = (0 until slidesArray.length()).map { idx ->
                        val s = slidesArray.getJSONObject(idx)
                        val bulletsArr = s.optJSONArray("bulletPoints")
                        val bullets = if (bulletsArr != null) {
                            (0 until bulletsArr.length()).map { bIdx -> bulletsArr.getString(bIdx) }
                        } else emptyList()
                        PresentationSlide(
                            slideNumber = s.optInt("slideNumber", idx + 1),
                            title = s.optString("title", "Folie ${idx + 1}"),
                            bulletPoints = bullets,
                            assignedMember = s.optString("assignedMember", members.first()),
                            memberColorHex = s.optString("memberColorHex", colors[idx % colors.size]),
                            speakerScript = s.optString("speakerScript", ""),
                            estimatedMinutes = s.optInt("estimatedMinutes", 2),
                            sourceCitation = s.optString("sourceCitation", "PFA 26.27b Lernmaterial")
                        )
                    }
                    GeneratedPresentation(
                        title = obj.optString("title", cleanTopic),
                        slides = slides
                    )
                }.getOrNull()
                if (parsed != null) {
                    return AiOutcome(value = parsed, isPlaceholder = false, notice = null)
                }
            }
        }

        if (!useFirebaseAi) {
            return fallbackRepo.generateGroupPresentation(
                topic = cleanTopic,
                participantNames = members,
                totalMinutes = totalMinutes,
                themeName = themeName,
                sourceContext = cleanSources,
                attachmentImages = safeImages
            )
        }

        val prompt = """
            Erstelle eine Gruppenpräsentation für die Pflegefachassistenz-Klasse PFA 26.27b.
            Thema: $cleanTopic
            Design-Vorlage: $themeName
            Gesamtdauer: $totalMinutes Minuten
            Gruppenmitglieder (fair auf die Folien verteilen): ${members.joinToString(", ")}
            Verfügbarer Lernkontext & angehängte Materialien:
            ${cleanSources.ifBlank { "Grundlagen der Pflegefachassistenz PFA 26.27b" }}
        """.trimIndent()

        val jsonString = try {
            runWithFallback(primaryPresentationModel, fallbackPresentationModel) { model ->
                val buffer = StringBuilder()
                val flow = if (safeImages.isEmpty()) {
                    model.generateContentStream(prompt)
                } else {
                    val multimodalPrompt = content {
                        safeImages.forEach { img -> image(img) }
                        text(prompt)
                    }
                    model.generateContentStream(multimodalPrompt)
                }
                flow.collect { chunk ->
                    buffer.append(chunk.text.orEmpty())
                }
                buffer.toString()
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.e(TAG, "Gemini generateGroupPresentation failed", e)
            throw e
        }
        if (jsonString.isBlank()) {
            throw IllegalStateException("Präsentations-Generierung lieferte leeres JSON.")
        }

        val obj = JSONObject(jsonString)
        val slidesArray = obj.getJSONArray("slides")
        val memberColorMap = members.mapIndexed { i, name -> name to colors[i % colors.size] }.toMap()
        val slides = (0 until slidesArray.length()).map { idx ->
            val s = slidesArray.getJSONObject(idx)
            val bulletsArr = s.optJSONArray("bulletPoints")
            val bullets = if (bulletsArr != null) {
                (0 until bulletsArr.length()).map { bIdx -> bulletsArr.getString(bIdx) }
            } else emptyList()
            val assignee = s.optString("assignedMember", members[idx % members.size])
            PresentationSlide(
                slideNumber = s.optInt("slideNumber", idx + 1),
                title = s.optString("title", "Folie ${idx + 1}"),
                bulletPoints = bullets,
                assignedMember = assignee,
                memberColorHex = memberColorMap[assignee] ?: colors[idx % colors.size],
                speakerScript = s.optString("speakerScript", ""),
                estimatedMinutes = s.optInt("estimatedMinutes", 2).coerceAtLeast(1),
                sourceCitation = s.optString("sourceCitation", "PFA 26.27b Lernmaterial")
            )
        }
        return AiOutcome(
            value = GeneratedPresentation(
                title = obj.optString("title", cleanTopic),
                slides = slides
            ),
            isPlaceholder = false,
            notice = null
        )
    }

    private fun scaleBitmapForAi(bitmap: Bitmap, maxDimension: Int = 1280): Bitmap {
        val w = bitmap.width
        val h = bitmap.height
        if (w <= maxDimension && h <= maxDimension) return bitmap
        val ratio = minOf(maxDimension.toFloat() / w, maxDimension.toFloat() / h)
        val targetW = (w * ratio).toInt().coerceAtLeast(1)
        val targetH = (h * ratio).toInt().coerceAtLeast(1)
        return Bitmap.createScaledBitmap(bitmap, targetW, targetH, true)
    }

    private fun bitmapToBase64Jpeg(bitmap: Bitmap): String {
        val out = ByteArrayOutputStream()
        scaleBitmapForAi(bitmap).compress(Bitmap.CompressFormat.JPEG, 75, out)
        return Base64.encodeToString(out.toByteArray(), Base64.NO_WRAP)
    }
}
