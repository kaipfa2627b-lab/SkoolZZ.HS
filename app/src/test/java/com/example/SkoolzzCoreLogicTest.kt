package com.example

import com.aistudio.skoolzzhs.shared.security.SkoolzzVaultCrypto
import com.example.data.SkoolzzDomainRules
import com.example.data.ai.PresentationSlide
import com.example.data.local.LearningMaterialEntity
import com.example.data.local.MaterialCategory
import com.example.util.PresentationExporter
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.nio.file.Files
import java.util.zip.ZipFile

class SkoolzzCoreLogicTest {

    @Test
    fun `pin cooldown and 5 attempts require super puk with 10 min expiry`() {
        val now = 1_700_000_000_000L
        assertTrue(SkoolzzDomainRules.isPinCooldownActive(now + 60_000L, now + 30_000L))
        assertFalse(SkoolzzDomainRules.isPinCooldownActive(now + 60_000L, now + 61_000L))

        assertFalse(SkoolzzDomainRules.shouldRequireSuperPuk(4))
        assertTrue(SkoolzzDomainRules.shouldRequireSuperPuk(5))

        assertTrue(SkoolzzDomainRules.isSuperPukValid("482910", "482910", now + 600_000L, now + 120_000L))
        assertFalse(SkoolzzDomainRules.isSuperPukValid("482910", "482910", now + 600_000L, now + 600_001L))
        assertFalse(SkoolzzDomainRules.isSuperPukValid("000000", "482910", now + 600_000L, now))
    }

    @Test
    fun `30 day reauth and 90 day inactivity rules trigger accurately`() {
        val base = 1_700_000_000_000L
        val day = 86_400_000L

        assertFalse(SkoolzzDomainRules.isReauth30DaysDue(base, base + 29 * day))
        assertTrue(SkoolzzDomainRules.isReauth30DaysDue(base, base + 30 * day))

        assertFalse(SkoolzzDomainRules.isInactive90DaysDue(base, base + 89 * day))
        assertTrue(SkoolzzDomainRules.isInactive90DaysDue(base, base + 90 * day))
    }

    @Test
    fun `break timer computes remaining time from real timestamps across restarts`() {
        val start = 1_700_000_000_000L
        assertTrue(SkoolzzDomainRules.isBreakActive(start, 20, start + 5 * 60_000L))
        assertEquals(900L, SkoolzzDomainRules.computeRemainingBreakSeconds(start, 20, start + 5 * 60_000L))
        assertFalse(SkoolzzDomainRules.isBreakActive(start, 20, start + 21 * 60_000L))
        assertEquals(0L, SkoolzzDomainRules.computeRemainingBreakSeconds(start, 20, start + 21 * 60_000L))
    }

    @Test
    fun `central search corrects medical typos and excludes hidden or non-material items`() {
        val docs = listOf(
            LearningMaterialEntity(
                id = 1L,
                title = "Vitalzeichen Blutdruck",
                ceCode = "CE 03",
                topicGroup = "Kardio",
                category = MaterialCategory.FACHBUCH.name,
                originalContent = "Bei Tachykardie liegt der Puls über 100/min.",
                editableContent = "",
                isHiddenOrArchived = false
            ),
            LearningMaterialEntity(
                id = 2L,
                title = "Archivierte Notiz",
                ceCode = "CE 01",
                topicGroup = "Alt",
                category = MaterialCategory.COLLEGEBLOCK.name,
                originalContent = "Tachykardie Test",
                editableContent = "",
                isHiddenOrArchived = true
            ),
            LearningMaterialEntity(
                id = 3L,
                title = "Spicker",
                ceCode = "CE 03",
                topicGroup = "Watch",
                category = "WATCH_CHEAT_SHEET",
                originalContent = "Tachykardie",
                editableContent = "",
                isHiddenOrArchived = false
            )
        )

        val hits = SkoolzzDomainRules.searchMaterialsOnly("tachikardie", docs)
        assertEquals(1, hits.size)
        assertEquals(1L, hits.first().first.id)
        assertTrue(hits.first().second) // background spell correction applied
    }

    @Test
    fun `conflict merge preserves both local and remote edits without silent overwrite`() {
        val merged = SkoolzzDomainRules.mergeConflictPreservingBoth(
            localContent = "Puls 76/min regelmäßig",
            remoteContent = "Blutdruck 120/80 mmHg nach Ruhephase",
            sourceDevice = "Smartphone Haupt-App"
        )
        assertTrue(merged.contains("Puls 76/min regelmäßig"))
        assertTrue(merged.contains("Blutdruck 120/80 mmHg nach Ruhephase"))
        assertTrue(merged.contains("Smartphone Haupt-App"))
    }

    @Test
    fun `aes gcm passphrase encryption roundtrip succeeds`() {
        val plain = "PFA 26.27b Vertrauliche Lernnotiz CE 03"
        val pass = "Skoolzz-E2EE-Key"
        val encrypted = SkoolzzVaultCrypto.encryptWithPassphrase(plain, pass)
        val decrypted = SkoolzzVaultCrypto.decryptWithPassphrase(encrypted, pass)
        assertEquals(plain, decrypted)
    }

    @Test
    fun `presentation exporter creates valid pptx zip archive`() {
        val tempDir = Files.createTempDirectory("skoolzz_pptx_test").toFile()
        val slides = listOf(
            PresentationSlide(
                slideNumber = 1,
                title = "Vitalzeichenkontrolle",
                bulletPoints = listOf("Blutdruck 120/80 mmHg", "Puls 60–80/min"),
                assignedMember = "Lena",
                memberColorHex = "#00E5CC",
                speakerScript = "Wir beginnen mit den Normwerten.",
                estimatedMinutes = 3,
                sourceCitation = "Fachbuch S. 64"
            ),
            PresentationSlide(
                slideNumber = 2,
                title = "Händehygiene",
                bulletPoints = listOf("30 Sekunden Einwirkzeit"),
                assignedMember = "Emre",
                memberColorHex = "#A855F7",
                speakerScript = "5 Momente der WHO beachten.",
                estimatedMinutes = 3,
                sourceCitation = "PDF Hygieneplan S. 4"
            )
        )

        val pptx = PresentationExporter.exportPptxToDir(tempDir, "Vitalzeichen", slides)
        assertNotNull(pptx)
        assertTrue(pptx!!.exists() && pptx.length() > 500L)

        ZipFile(pptx).use { zip ->
            assertNotNull(zip.getEntry("[Content_Types].xml"))
            assertNotNull(zip.getEntry("ppt/presentation.xml"))
            assertNotNull(zip.getEntry("ppt/slides/slide1.xml"))
            assertNotNull(zip.getEntry("ppt/slides/slide2.xml"))
        }
        tempDir.deleteRecursively()
    }

    @Test
    fun `qr matrix helper encodes scannable 29x29 version 3 matrix with finder patterns`() {
        val matrix = com.example.util.QrMatrixHelper.encodeQrVersion3("skoolzz://pair?t=SKZ-1234")
        assertEquals(29, matrix.size)
        assertEquals(29, matrix[0].size)
        // Top-left, top-right, bottom-left 7x7 finder center modules must all be dark (true)
        assertTrue(matrix[3][3])
        assertTrue(matrix[3][25])
        assertTrue(matrix[25][3])
        // Quiet separator ring inside finder (1,1) is light (false)
        assertFalse(matrix[1][1])
    }

    @Test
    fun `fachbuch catalog starts without ce units and assigns single chapter when folder created`() {
        assertEquals(688, com.example.ui.screens.FachbuchCatalog.DEFAULT_TOTAL_PAGES)
        assertTrue(com.example.ui.screens.FachbuchCatalog.units.isEmpty())
        assertEquals(null, com.example.ui.screens.FachbuchCatalog.unitForPage(15))

        val folder = com.example.data.local.CeFolderEntity(
            id = 1L,
            subjectName = "Basishygiene",
            ceCode = "CE 02",
            chapterTitle = "Hygiene & Desinfektion",
            startPage = 10,
            endPage = 45,
            notes = "Händedesinfektion 30 Sekunden"
        )
        val assigned = com.example.ui.screens.FachbuchCatalog.unitsFromFolders(listOf(folder))
        assertEquals(1, assigned.size)
        val inside = com.example.ui.screens.FachbuchCatalog.unitForPage(15, assigned)
        assertNotNull(inside)
        assertEquals("CE 02", inside!!.ceCode)
        assertEquals(null, com.example.ui.screens.FachbuchCatalog.unitForPage(60, assigned))
    }

    @Test
    fun `watch snapshot json roundtrip preserves periods homework and cheat sheets`() {
        val original = com.aistudio.skoolzzhs.shared.data.WatchSyncedSnapshot(
            currentSubject = "Anatomie",
            currentRoom = "R 204",
            currentTimeRange = "08:00–09:30",
            nextSubject = "Hygiene",
            breakStartMillis = 123456L,
            breakDurationMinutes = 20,
            openHomeworkCount = 1,
            overdueCount = 0,
            periods = listOf(
                com.aistudio.skoolzzhs.shared.data.WatchPeriodPayload("Anatomie", "CE 03", "R 204", 8, 0, 9, 30)
            ),
            homework = listOf(
                com.aistudio.skoolzzhs.shared.data.WatchHomeworkPayload(42L, "Protokoll", "Morgen", isOverdue = false, isCompleted = false)
            ),
            cheatSheets = listOf(
                com.aistudio.skoolzzhs.shared.data.WatchCheatSheetPayload("Vitalwerte", "CE 03", "Puls 60-80")
            )
        )
        val decoded = com.aistudio.skoolzzhs.shared.data.WatchSyncedSnapshot.fromJson(original.toJson())
        assertNotNull(decoded)
        assertEquals(original.currentSubject, decoded!!.currentSubject)
        assertEquals(1, decoded.periods.size)
        assertEquals(1, decoded.homework.size)
        assertEquals(1, decoded.cheatSheets.size)
    }

    @Test
    fun `pairing qr parser and 6-digit ack code match between watch scanner and haupt-app`() {
        val watchPayload = com.aistudio.skoolzzhs.shared.data.SkoolzzContracts.buildDevicePairQrPayload("WATCH_WEAROS", "SKZ-W-4821")
        val scannerPayload = com.aistudio.skoolzzhs.shared.data.SkoolzzContracts.buildDevicePairQrPayload("SCANNER", "SKZ-S-9104")

        val parsedWatch = com.aistudio.skoolzzhs.shared.data.SkoolzzContracts.parsePairQrPayload(watchPayload)
        val parsedScanner = com.aistudio.skoolzzhs.shared.data.SkoolzzContracts.parsePairQrPayload(scannerPayload)
        val parsedRawId = com.aistudio.skoolzzhs.shared.data.SkoolzzContracts.parsePairQrPayload("SKZ-W-4821")

        assertNotNull(parsedWatch)
        assertEquals("WATCH_WEAROS", parsedWatch!!.endpointType)
        assertEquals("SKZ-W-4821", parsedWatch.deviceCode)

        assertNotNull(parsedScanner)
        assertEquals("SCANNER", parsedScanner!!.endpointType)
        assertEquals("SKZ-S-9104", parsedScanner.deviceCode)

        assertNotNull(parsedRawId)
        assertEquals("WATCH_WEAROS", parsedRawId!!.endpointType)

        val ack = com.aistudio.skoolzzhs.shared.data.SkoolzzContracts.computePairingAckCode("SKZ-W-4821")
        assertEquals(6, ack.length)
        assertTrue(ack.all { it.isDigit() })
        assertEquals(ack, com.aistudio.skoolzzhs.shared.data.SkoolzzContracts.computePairingAckCode("skz-w-4821"))
    }

    @Test
    fun `supabase config prefers user jwt bearer token and ai repository uses labeled placeholder when offline`() =
        kotlinx.coroutines.runBlocking {
            val anonCfg = com.aistudio.skoolzzhs.shared.sync.SupabaseEndpointConfig(
                projectUrl = "https://example.supabase.co",
                anonKey = "anon_key_123"
            )
            assertTrue(anonCfg.isConfigured)
            assertEquals("anon_key_123", anonCfg.bearerToken)

            val jwtCfg = anonCfg.copy(accessToken = "jwt_user_token")
            assertEquals("jwt_user_token", jwtCfg.bearerToken)

            val publishableCfg = com.aistudio.skoolzzhs.shared.sync.SupabaseEndpointConfig(
                projectUrl = "https://example.supabase.co",
                anonKey = "sb_publishable_test_key"
            )
            assertTrue(publishableCfg.isConfigured)
            assertEquals("", publishableCfg.bearerToken)
            assertEquals("jwt_user_token", publishableCfg.copy(accessToken = "jwt_user_token").bearerToken)

            val repo = com.example.data.ai.SkoolzzAiRepository(
                configProvider = { com.aistudio.skoolzzhs.shared.sync.SupabaseEndpointConfig("", "") }
            )
            val sanitized = repo.sanitizePii("Kontakt: test@pfa2627b.de oder +49 170 1234567")
            assertTrue(sanitized.contains("[E-MAIL ENTFERNT]"))
            assertTrue(sanitized.contains("[NUMMER ENTFERNT]"))

            val outcome = repo.streamTextAnalysis("Fasse CE 01 zusammen") {}
            assertTrue(outcome.isPlaceholder)
            assertTrue(outcome.value.contains("Beispielantwort"))
            assertNotNull(outcome.notice)
        }

    @Test
    fun `watch state update json roundtrip preserves break timer and toggled homework ids`() {
        val original = com.aistudio.skoolzzhs.shared.data.WatchStateUpdate(
            breakStartMillis = 1_700_000_123_000L,
            breakDurationMinutes = 15,
            completedHomeworkIds = listOf(10L, 24L),
            reopenedHomeworkIds = listOf(7L),
            updatedAtMillis = 1_700_000_200_000L
        )
        val decoded = com.aistudio.skoolzzhs.shared.data.WatchStateUpdate.fromJson(original.toJson())
        assertNotNull(decoded)
        assertEquals(original.breakStartMillis, decoded!!.breakStartMillis)
        assertEquals(15, decoded.breakDurationMinutes)
        assertEquals(listOf(10L, 24L), decoded.completedHomeworkIds)
        assertEquals(listOf(7L), decoded.reopenedHomeworkIds)
    }

    @Test
    fun `pin authentication hashes pin instead of plaintext and secure exit enforces cooldown and attempt limit`() {
        val hash = com.example.kiosk.PinAuthenticationManager.hashPin("4829")
        assertTrue(hash.length == 64)
        assertFalse(hash.contains("4829"))
        assertTrue(com.example.kiosk.PinAuthenticationManager.verifyPin("4829", hash))
        assertFalse(com.example.kiosk.PinAuthenticationManager.verifyPin("1111", hash))
        assertFalse(com.example.kiosk.PinAuthenticationManager.verifyPin("", hash))

        val now = 1_700_000_000_000L
        assertEquals(
            com.example.kiosk.SecureExitManager.ExitAuthorizationResult.Authorized,
            com.example.kiosk.SecureExitManager.authorizePinExit("4829", hash, 0, 0L, now)
        )
        assertEquals(
            com.example.kiosk.SecureExitManager.ExitAuthorizationResult.InvalidPin,
            com.example.kiosk.SecureExitManager.authorizePinExit("0000", hash, 1, 0L, now)
        )
        assertEquals(
            com.example.kiosk.SecureExitManager.ExitAuthorizationResult.CooldownActive,
            com.example.kiosk.SecureExitManager.authorizePinExit("4829", hash, 1, now + 30_000L, now)
        )
        assertEquals(
            com.example.kiosk.SecureExitManager.ExitAuthorizationResult.LockedForSuperPuk,
            com.example.kiosk.SecureExitManager.authorizePinExit("4829", hash, 5, 0L, now)
        )
    }

    @Test
    fun `document perspective quad detector isolates bright sheet corners and handles low contrast`() {
        val w = 16
        val h = 16
        val luma = IntArray(w * h) { 25 } // dark desk background
        for (y in 2..13) {
            for (x in 3..12) {
                luma[y * w + x] = 235 // bright paper sheet inside desk frame
            }
        }
        val quad = com.aistudio.skoolzzhs.shared.data.DocumentPerspectiveHelper.detectQuadFromLumaGrid(luma, w, h)
        assertTrue(quad.wasAdjusted)
        assertTrue(quad.confidencePercent >= 80)
        assertTrue(quad.topLeft.x in 0.15f..0.25f)
        assertTrue(quad.topLeft.y in 0.10f..0.20f)
        assertTrue(quad.bottomRight.x in 0.75f..0.85f)
        assertTrue(quad.bottomRight.y in 0.80f..0.90f)

        val uniform = IntArray(w * h) { 210 }
        val trimQuad = com.aistudio.skoolzzhs.shared.data.DocumentPerspectiveHelper.detectQuadFromLumaGrid(uniform, w, h)
        assertTrue(trimQuad.wasAdjusted)
        assertEquals(0.02f, trimQuad.topLeft.x, 0.001f)
        assertEquals(0.98f, trimQuad.bottomRight.x, 0.001f)
    }

    @Test
    fun `offline placeholder scan analysis does not fabricate ce code when none is present`() =
        kotlinx.coroutines.runBlocking {
            val repo = com.example.data.ai.PlaceholderAiRepository()
            val plainResult = repo.analyzeScannedDocument(null, "Notizen zu Vitalzeichen und Atmung").value
            assertEquals("", plainResult.suggestedCeCode)

            val explicitCeResult = repo.analyzeScannedDocument(null, "Arbeitsblatt zu CE 04 Kommunikation").value
            assertEquals("CE 04", explicitCeResult.suggestedCeCode)
        }

    @Test
    fun `supabase connection check validates url and anon key before network call`() =
        kotlinx.coroutines.runBlocking {
            val client = com.aistudio.skoolzzhs.shared.sync.SupabaseSyncClient()
            val invalidUrl = client.testConnection(
                com.aistudio.skoolzzhs.shared.sync.SupabaseEndpointConfig("http://insecure.local", "key123")
            )
            assertFalse(invalidUrl.reachable)
            assertFalse(invalidUrl.schemaReady)

            val blankKey = client.testConnection(
                com.aistudio.skoolzzhs.shared.sync.SupabaseEndpointConfig("https://xyz.supabase.co", "")
            )
            assertFalse(blankKey.reachable)
            assertFalse(blankKey.schemaReady)
        }

    @Test
    fun `supabase upsert url builder and auth session guards behave reliably`() =
        kotlinx.coroutines.runBlocking {
            assertEquals(
                "https://xyz.supabase.co/rest/v1/skoolzz_sync_records?on_conflict=record_id",
                com.aistudio.skoolzzhs.shared.sync.SupabaseSyncClient.buildUpsertUrl(
                    "https://xyz.supabase.co/rest/v1/skoolzz_sync_records",
                    "record_id"
                )
            )
            assertEquals(
                "https://xyz.supabase.co/rest/v1/skoolzz_devices?select=*&on_conflict=owner_id,device_code",
                com.aistudio.skoolzzhs.shared.sync.SupabaseSyncClient.buildUpsertUrl(
                    "https://xyz.supabase.co/rest/v1/skoolzz_devices?select=*",
                    "owner_id,device_code"
                )
            )

            val client = com.aistudio.skoolzzhs.shared.sync.SupabaseSyncClient()
            val noSessionPwd = client.updateUserPassword(
                com.aistudio.skoolzzhs.shared.sync.SupabaseEndpointConfig("https://xyz.supabase.co", "anon"),
                "secret123"
            )
            assertFalse(noSessionPwd.success)

            val shortPwd = client.updateUserPassword(
                com.aistudio.skoolzzhs.shared.sync.SupabaseEndpointConfig("https://xyz.supabase.co", "anon", "jwt"),
                "123"
            )
            assertFalse(shortPwd.success)

            assertFalse(
                client.deleteOwnRecords(
                    com.aistudio.skoolzzhs.shared.sync.SupabaseEndpointConfig("https://xyz.supabase.co", "anon")
                )
            )
        }

    @Test
    fun `multimodal attachment analysis handles homework timetable and notes fallbacks cleanly`() =
        kotlinx.coroutines.runBlocking {
            val repo = com.example.data.ai.SkoolzzAiRepository(
                configProvider = { com.aistudio.skoolzzhs.shared.sync.SupabaseEndpointConfig("", "") }
            )
            val hwOutcome = repo.streamMultimodalAnalysis(
                prompt = "Extrahiere alle Aufgaben für PFA 26.27b",
                images = emptyList()
            ) {}
            assertTrue(hwOutcome.isPlaceholder)
            assertTrue(hwOutcome.value.contains("|"))

            val noteOutcome = repo.streamMultimodalAnalysis(
                prompt = "Erstelle strukturierte Unterrichtsnotizen für PFA 26.27b",
                images = emptyList()
            ) {}
            assertTrue(noteOutcome.isPlaceholder)
            assertTrue(noteOutcome.value.contains("Kernaussage"))

            val deckOutcome = repo.generateGroupPresentation(
                topic = "Vitalzeichen",
                participantNames = listOf("Lena", "Emre"),
                totalMinutes = 10,
                themeName = "Türkis-Klinik Modern",
                sourceContext = "Angehängtes Arbeitsblatt S. 1",
                attachmentImages = emptyList()
            )
            assertTrue(deckOutcome.isPlaceholder)
            assertTrue(deckOutcome.value.slides.isNotEmpty())
        }

    @Test
    fun `standalone launcher alias component resolves directly to matching app section`() {
        assertEquals(
            com.example.ui.AppSection.FACHBUCH,
            com.example.ui.SkoolzzViewModel.resolveSectionFromComponentName("com.example.AppFachbuchAlias")
        )
        assertEquals(
            com.example.ui.AppSection.CE_LERNORDNER,
            com.example.ui.SkoolzzViewModel.resolveSectionFromComponentName("com.example.AppCeOrdnerAlias")
        )
        assertEquals(
            com.example.ui.AppSection.DOCS_BLOCK,
            com.example.ui.SkoolzzViewModel.resolveSectionFromComponentName("com.example.AppCollegeblockAlias")
        )
        assertEquals(
            com.example.ui.AppSection.STUNDENPLAN,
            com.example.ui.SkoolzzViewModel.resolveSectionFromComponentName("com.example.AppStundenplanAlias")
        )
        assertEquals(
            com.example.ui.AppSection.PRESENTATIONS,
            com.example.ui.SkoolzzViewModel.resolveSectionFromComponentName("com.example.AppLernkartenAlias")
        )
        assertEquals(
            com.example.ui.AppSection.SCHULMODUS,
            com.example.ui.SkoolzzViewModel.resolveSectionFromComponentName("com.example.AppSchulmodusAlias")
        )
        assertEquals(
            null,
            com.example.ui.SkoolzzViewModel.resolveSectionFromComponentName("com.example.MainActivity")
        )
    }
}
