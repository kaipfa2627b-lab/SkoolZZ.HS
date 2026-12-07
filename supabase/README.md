# $koolZZ HS – Supabase Backend-Bereitstellung

Dieses Verzeichnis enthält die produktionsbereite SQL-Migration (`skoolzz_sync_records`, `skoolzz_devices`, privater Storage-Bucket `skoolzz-scans` inkl. benutzerisolierter `owner_id = auth.uid()` RLS-Policies), die CLI-Konfiguration (`config.toml`), ein automatisches Deploy-Skript (`deploy.sh`), eine Secrets-Vorlage (`supabase/.env.example`) und beide Edge Functions für die Android-Apps (`:app`, `:apps:scanner-app`, `:apps:smartwatch-app`):

## 1. Backend mit einem Befehl bereitstellen (Lokal / PC)
Optional `supabase/.env.example` nach `supabase/.env` kopieren und eigene API-Keys eintragen, dann:
```bash
chmod +x supabase/deploy.sh
./supabase/deploy.sh <DEINE_SUPABASE_PROJECT_REF>
```
Alternativ die einzelnen Schritte manuell:
1. **Datenbankschema, Storage & RLS-Richtlinien einspielen:**
   `supabase db push` (oder den Inhalt von `supabase/migrations/20261207000000_skoolzz_schema.sql` direkt im Supabase SQL-Editor ausführen).
2. **Secrets im Supabase-Projekt setzen (niemals im Android-Quellcode ablegen):**
   ```bash
   supabase secrets set GEMINI_API_KEY="<dein-schluessel>"
   supabase secrets set RESEND_API_KEY="<dein-resend-schluessel>"
   supabase secrets set SUPER_PUK_FROM_EMAIL="noreply@deine-domain.de"
   ```
3. **Edge Functions deployen:**
   ```bash
   supabase functions deploy skoolzz-ai
   supabase functions deploy send-super-puk
   ```

## 2. Mit der Android-App verknüpfen (2 Wege)
- **Weg A (AI Studio Secrets Panel):** `SUPABASE_URL` (`https://<ref>.supabase.co`) und `SUPABASE_ANON_KEY` in den AI Studio Secrets eintragen – die App übernimmt sie dann beim Build automatisch über `BuildConfig`.
- **Weg B (Direkt in der App):** Unter **Geräte-Sync → Supabase-Backend** URL + Anon-Key eintragen, **„Speichern“** wählen und mit **„Verbindung prüfen“** sofort testen, ob Server und Tabelle `skoolzz_sync_records` aktiv sind.
