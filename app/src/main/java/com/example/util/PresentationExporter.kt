package com.example.util

import android.content.Context
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Typeface
import android.graphics.pdf.PdfDocument
import com.example.data.ai.PresentationSlide
import java.io.File
import java.io.FileOutputStream
import java.util.zip.ZipEntry
import java.util.zip.ZipOutputStream

object PresentationExporter {

    /**
     * Generates a multi-page 16:9 landscape PDF deck (1 slide per page) including
     * bullets, speaker cues, and direct source citations on every slide.
     */
    fun exportLandscapePdf(
        context: Context,
        deckTitle: String,
        ceCode: String,
        slides: List<PresentationSlide>
    ): File? {
        if (slides.isEmpty()) return null
        return runCatching {
            val dir = File(context.filesDir, "exports").apply { mkdirs() }
            val file = File(dir, "skoolzz_deck_${System.currentTimeMillis()}.pdf")
            val doc = PdfDocument()

            val bgPaint = Paint().apply { color = Color.parseColor("#0B0E14") }
            val accentPaint = Paint().apply { color = Color.parseColor("#00E5CC"); strokeWidth = 4f }
            val titlePaint = Paint().apply {
                color = Color.WHITE
                textSize = 24f
                typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
                isAntiAlias = true
            }
            val subPaint = Paint().apply {
                color = Color.parseColor("#00E5CC")
                textSize = 13f
                isAntiAlias = true
            }
            val bodyPaint = Paint().apply {
                color = Color.parseColor("#E2E8F0")
                textSize = 15f
                isAntiAlias = true
            }
            val notePaint = Paint().apply {
                color = Color.parseColor("#94A3B8")
                textSize = 12f
                isAntiAlias = true
            }

            slides.forEachIndexed { idx, slide ->
                val pageInfo = PdfDocument.PageInfo.Builder(842, 474, idx + 1).create()
                val page = doc.startPage(pageInfo)
                val canvas = page.canvas
                canvas.drawRect(0f, 0f, 842f, 474f, bgPaint)
                canvas.drawLine(36f, 84f, 806f, 84f, accentPaint)

                canvas.drawText(
                    "$deckTitle • $ceCode • Folie ${slide.slideNumber}/${slides.size} • ${slide.assignedMember} (${slide.estimatedMinutes} Min)",
                    36f,
                    34f,
                    subPaint
                )
                canvas.drawText(slide.title.take(64), 36f, 68f, titlePaint)

                var y = 122f
                slide.bulletPoints.forEach { bullet ->
                    wrapText("• $bullet", 82).forEach { line ->
                        if (y < 330f) {
                            canvas.drawText(line, 44f, y, bodyPaint)
                            y += 22f
                        }
                    }
                    y += 6f
                }

                canvas.drawText("Sprechertext: ${slide.speakerScript.take(105)}", 36f, 396f, notePaint)
                canvas.drawText("Quelle: ${slide.sourceCitation}", 36f, 434f, subPaint)
                doc.finishPage(page)
            }

            FileOutputStream(file).use { doc.writeTo(it) }
            doc.close()
            file
        }.getOrNull()
    }

    /**
     * Builds a valid minimal OOXML .pptx ZIP package containing one slide XML per PresentationSlide
     * plus notes text embedded so LibreOffice / PowerPoint / Google Slides can open it cleanly offline.
     */
    fun exportPptx(
        context: Context,
        deckTitle: String,
        slides: List<PresentationSlide>
    ): File? = exportPptxToDir(File(context.filesDir, "exports"), deckTitle, slides)

    fun exportPptxToDir(
        outputDir: File,
        deckTitle: String,
        slides: List<PresentationSlide>
    ): File? {
        if (slides.isEmpty()) return null
        return runCatching {
            outputDir.mkdirs()
            val file = File(outputDir, "skoolzz_deck_${System.currentTimeMillis()}.pptx")
            ZipOutputStream(FileOutputStream(file)).use { zip ->
                writeEntry(zip, "[Content_Types].xml", buildContentTypes(slides.size))
                writeEntry(zip, "_rels/.rels", ROOT_RELS)
                writeEntry(zip, "ppt/presentation.xml", buildPresentationXml(slides.size))
                writeEntry(zip, "ppt/_rels/presentation.xml.rels", buildPresentationRels(slides.size))
                writeEntry(zip, "ppt/theme/theme1.xml", MINIMAL_THEME_XML)
                writeEntry(zip, "ppt/slideMasters/slideMaster1.xml", SLIDE_MASTER_XML)
                writeEntry(zip, "ppt/slideMasters/_rels/slideMaster1.xml.rels", SLIDE_MASTER_RELS)
                writeEntry(zip, "ppt/slideLayouts/slideLayout1.xml", SLIDE_LAYOUT_XML)
                writeEntry(zip, "ppt/slideLayouts/_rels/slideLayout1.xml.rels", SLIDE_LAYOUT_RELS)

                slides.forEachIndexed { idx, s ->
                    val n = idx + 1
                    writeEntry(zip, "ppt/slides/slide$n.xml", buildSlideXml(deckTitle, s))
                    writeEntry(zip, "ppt/slides/_rels/slide$n.xml.rels", SLIDE_RELS)
                }
            }
            file
        }.getOrNull()
    }

    private fun writeEntry(zip: ZipOutputStream, name: String, content: String) {
        zip.putNextEntry(ZipEntry(name))
        zip.write(content.toByteArray(Charsets.UTF_8))
        zip.closeEntry()
    }

    private fun wrapText(text: String, maxChars: Int): List<String> {
        val words = text.split(" ")
        val lines = mutableListOf<String>()
        var current = StringBuilder()
        words.forEach { w ->
            if (current.length + w.length + 1 > maxChars && current.isNotEmpty()) {
                lines += current.toString()
                current = StringBuilder("  $w")
            } else {
                if (current.isNotEmpty()) current.append(' ')
                current.append(w)
            }
        }
        if (current.isNotEmpty()) lines += current.toString()
        return lines
    }

    private fun esc(s: String): String = s
        .replace("&", "&amp;")
        .replace("<", "&lt;")
        .replace(">", "&gt;")
        .replace("\"", "&quot;")

    private fun buildContentTypes(slideCount: Int): String = buildString {
        append("""<?xml version="1.0" encoding="UTF-8" standalone="yes"?>""")
        append("""<Types xmlns="http://schemas.openxmlformats.org/package/2006/content-types">""")
        append("""<Default Extension="rels" ContentType="application/vnd.openxmlformats-package.relationships+xml"/>""")
        append("""<Default Extension="xml" ContentType="application/xml"/>""")
        append("""<Override PartName="/ppt/presentation.xml" ContentType="application/vnd.openxmlformats-officedocument.presentationml.presentation.main+xml"/>""")
        append("""<Override PartName="/ppt/slideMasters/slideMaster1.xml" ContentType="application/vnd.openxmlformats-officedocument.presentationml.slideMaster+xml"/>""")
        append("""<Override PartName="/ppt/slideLayouts/slideLayout1.xml" ContentType="application/vnd.openxmlformats-officedocument.presentationml.slideLayout+xml"/>""")
        append("""<Override PartName="/ppt/theme/theme1.xml" ContentType="application/vnd.openxmlformats-officedocument.theme+xml"/>""")
        for (i in 1..slideCount) {
            append("""<Override PartName="/ppt/slides/slide$i.xml" ContentType="application/vnd.openxmlformats-officedocument.presentationml.slide+xml"/>""")
        }
        append("""</Types>""")
    }

    private fun buildPresentationXml(slideCount: Int): String = buildString {
        append("""<?xml version="1.0" encoding="UTF-8" standalone="yes"?>""")
        append("""<p:presentation xmlns:a="http://schemas.openxmlformats.org/drawingml/2006/main" xmlns:r="http://schemas.openxmlformats.org/officeDocument/2006/relationships" xmlns:p="http://schemas.openxmlformats.org/presentationml/2006/main">""")
        append("""<p:sldMasterIdLst><p:sldMasterId id="2147483648" r:id="rId1"/></p:sldMasterIdLst>""")
        append("""<p:sldIdLst>""")
        for (i in 1..slideCount) {
            append("""<p:sldId id="${255 + i}" r:id="rId${i + 1}"/>""")
        }
        append("""</p:sldIdLst>""")
        append("""<p:sldSz cx="9144000" cy="5143500" type="screen16x9"/>""")
        append("""<p:notesSz cx="6858000" cy="9144000"/>""")
        append("""</p:presentation>""")
    }

    private fun buildPresentationRels(slideCount: Int): String = buildString {
        append("""<?xml version="1.0" encoding="UTF-8" standalone="yes"?>""")
        append("""<Relationships xmlns="http://schemas.openxmlformats.org/package/2006/relationships">""")
        append("""<Relationship Id="rId1" Type="http://schemas.openxmlformats.org/officeDocument/2006/relationships/slideMaster" Target="slideMasters/slideMaster1.xml"/>""")
        for (i in 1..slideCount) {
            append("""<Relationship Id="rId${i + 1}" Type="http://schemas.openxmlformats.org/officeDocument/2006/relationships/slide" Target="slides/slide$i.xml"/>""")
        }
        append("""</Relationships>""")
    }

    private fun buildSlideXml(deckTitle: String, slide: PresentationSlide): String {
        val bodyLines = buildList {
            slide.bulletPoints.forEach { add("• $it") }
            add("")
            add("Sprecher (${slide.assignedMember}, ${slide.estimatedMinutes} Min): ${slide.speakerScript}")
            add("Quelle: ${slide.sourceCitation}")
        }.joinToString("") { line ->
            """<a:p><a:r><a:rPr lang="de-DE" sz="1800"/><a:t>${esc(line)}</a:t></a:r></a:p>"""
        }

        return """
            <?xml version="1.0" encoding="UTF-8" standalone="yes"?>
            <p:sld xmlns:a="http://schemas.openxmlformats.org/drawingml/2006/main" xmlns:r="http://schemas.openxmlformats.org/officeDocument/2006/relationships" xmlns:p="http://schemas.openxmlformats.org/presentationml/2006/main">
              <p:cSld>
                <p:bg><p:bgPr><a:solidFill><a:srgbClr val="0B0E14"/></a:solidFill><a:effectLst/></p:bgPr></p:bg>
                <p:spTree>
                  <p:nvGrpSpPr><p:cNvPr id="1" name=""/><p:cNvGrpSpPr/><p:nvPr/></p:nvGrpSpPr>
                  <p:grpSpPr/>
                  <p:sp>
                    <p:nvSpPr><p:cNvPr id="2" name="Titel"/><p:cNvSpPr><a:spLocks noGrp="1"/></p:cNvSpPr><p:nvPr><p:ph type="title"/></p:nvPr></p:nvSpPr>
                    <p:spPr><a:xfrm><a:off x="457200" y="274638"/><a:ext cx="8229600" cy="850000"/></a:xfrm></p:spPr>
                    <p:txBody><a:bodyPr/><a:lstStyle/><a:p><a:r><a:rPr lang="de-DE" sz="2800" b="1"><a:solidFill><a:srgbClr val="00E5CC"/></a:solidFill></a:rPr><a:t>${esc("${slide.slideNumber}. ${slide.title} ($deckTitle)")}</a:t></a:r></a:p></p:txBody>
                  </p:sp>
                  <p:sp>
                    <p:nvSpPr><p:cNvPr id="3" name="Inhalt"/><p:cNvSpPr><a:spLocks noGrp="1"/></p:cNvSpPr><p:nvPr><p:ph idx="1"/></p:nvPr></p:nvSpPr>
                    <p:spPr><a:xfrm><a:off x="457200" y="1250000"/><a:ext cx="8229600" cy="3400000"/></a:xfrm></p:spPr>
                    <p:txBody><a:bodyPr/><a:lstStyle/>$bodyLines</p:txBody>
                  </p:sp>
                </p:spTree>
              </p:cSld>
            </p:sld>
        """.trimIndent()
    }

    private const val ROOT_RELS = """<?xml version="1.0" encoding="UTF-8" standalone="yes"?><Relationships xmlns="http://schemas.openxmlformats.org/package/2006/relationships"><Relationship Id="rId1" Type="http://schemas.openxmlformats.org/officeDocument/2006/relationships/officeDocument" Target="ppt/presentation.xml"/></Relationships>"""
    private const val SLIDE_RELS = """<?xml version="1.0" encoding="UTF-8" standalone="yes"?><Relationships xmlns="http://schemas.openxmlformats.org/package/2006/relationships"><Relationship Id="rId1" Type="http://schemas.openxmlformats.org/officeDocument/2006/relationships/slideLayout" Target="../slideLayouts/slideLayout1.xml"/></Relationships>"""
    private const val SLIDE_LAYOUT_RELS = """<?xml version="1.0" encoding="UTF-8" standalone="yes"?><Relationships xmlns="http://schemas.openxmlformats.org/package/2006/relationships"><Relationship Id="rId1" Type="http://schemas.openxmlformats.org/officeDocument/2006/relationships/slideMaster" Target="../slideMasters/slideMaster1.xml"/></Relationships>"""
    private const val SLIDE_MASTER_RELS = """<?xml version="1.0" encoding="UTF-8" standalone="yes"?><Relationships xmlns="http://schemas.openxmlformats.org/package/2006/relationships"><Relationship Id="rId1" Type="http://schemas.openxmlformats.org/officeDocument/2006/relationships/slideLayout" Target="../slideLayouts/slideLayout1.xml"/><Relationship Id="rId2" Type="http://schemas.openxmlformats.org/officeDocument/2006/relationships/theme" Target="../theme/theme1.xml"/></Relationships>"""
    private const val SLIDE_LAYOUT_XML = """<?xml version="1.0" encoding="UTF-8" standalone="yes"?><p:sldLayout xmlns:a="http://schemas.openxmlformats.org/drawingml/2006/main" xmlns:r="http://schemas.openxmlformats.org/officeDocument/2006/relationships" xmlns:p="http://schemas.openxmlformats.org/presentationml/2006/main" type="obj"><p:cSld name="Skoolzz"><p:spTree><p:nvGrpSpPr><p:cNvPr id="1" name=""/><p:cNvGrpSpPr/><p:nvPr/></p:nvGrpSpPr><p:grpSpPr/></p:spTree></p:cSld></p:sldLayout>"""
    private const val SLIDE_MASTER_XML = """<?xml version="1.0" encoding="UTF-8" standalone="yes"?><p:sldMaster xmlns:a="http://schemas.openxmlformats.org/drawingml/2006/main" xmlns:r="http://schemas.openxmlformats.org/officeDocument/2006/relationships" xmlns:p="http://schemas.openxmlformats.org/presentationml/2006/main"><p:cSld><p:spTree><p:nvGrpSpPr><p:cNvPr id="1" name=""/><p:cNvGrpSpPr/><p:nvPr/></p:nvGrpSpPr><p:grpSpPr/></p:spTree></p:cSld><p:clrMap bg1="dk1" tx1="lt1" bg2="dk2" tx2="lt2" accent1="accent1" accent2="accent2" accent3="accent3" accent4="accent4" accent5="accent5" accent6="accent6" hlink="hlink" folHlink="folHlink"/><p:sldLayoutIdLst><p:sldLayoutId id="2147483649" r:id="rId1"/></p:sldLayoutIdLst></p:sldMaster>"""
    private const val MINIMAL_THEME_XML = """<?xml version="1.0" encoding="UTF-8" standalone="yes"?><a:theme xmlns:a="http://schemas.openxmlformats.org/drawingml/2006/main" name="Skoolzz"><a:themeElements><a:clrScheme name="Skoolzz"><a:dk1><a:srgbClr val="0B0E14"/></a:dk1><a:lt1><a:srgbClr val="F8FAFC"/></a:lt1><a:dk2><a:srgbClr val="131924"/></a:dk2><a:lt2><a:srgbClr val="CBD5E1"/></a:lt2><a:accent1><a:srgbClr val="00E5CC"/></a:accent1><a:accent2><a:srgbClr val="A855F7"/></a:accent2><a:accent3><a:srgbClr val="EC4899"/></a:accent3><a:accent4><a:srgbClr val="38BDF8"/></a:accent4><a:accent5><a:srgbClr val="2CE69B"/></a:accent5><a:accent6><a:srgbClr val="FF4D6D"/></a:accent6><a:hlink><a:srgbClr val="00E5CC"/></a:hlink><a:folHlink><a:srgbClr val="A855F7"/></a:folHlink></a:clrScheme><a:fontScheme name="Skoolzz"><a:majorFont><a:latin typeface="Sans"/></a:majorFont><a:minorFont><a:latin typeface="Sans"/></a:minorFont></a:fontScheme><a:fmtScheme name="Skoolzz"><a:fillStyleLst><a:solidFill><a:schemeClr val="phClr"/></a:solidFill></a:fillStyleLst><a:lnStyleLst><a:ln w="9525"><a:solidFill><a:schemeClr val="phClr"/></a:solidFill></a:ln></a:lnStyleLst><a:effectStyleLst><a:effectStyle><a:effectLst/></a:effectStyle></a:effectStyleLst><a:bgFillStyleLst><a:solidFill><a:schemeClr val="phClr"/></a:solidFill></a:bgFillStyleLst></a:fmtScheme></a:themeElements></a:theme>"""
}
