#!/usr/bin/env bash
set -euo pipefail

# $koolZZ HS – Automatisches Supabase-Deployment
# Voraussetzungen: Supabase CLI (`npm i -g supabase`) & `supabase login`

if [[ $# -lt 1 ]]; then
  echo "Verwendung: ./supabase/deploy.sh <DEINE_SUPABASE_PROJECT_REF>"
  exit 1
fi

PROJECT_REF="$1"

echo "1/4 Projekt verknüpfen: $PROJECT_REF"
supabase link --project-ref "$PROJECT_REF"

echo "2/4 Datenbank-Schema, Storage-Bucket & RLS-Policies einspielen..."
supabase db push

echo "3/4 Edge Functions deployen (skoolzz-ai & send-super-puk)..."
supabase functions deploy skoolzz-ai
supabase functions deploy send-super-puk

if [[ -f "supabase/.env" ]]; then
  echo "4/4 Secrets aus supabase/.env hochladen..."
  supabase secrets set --env-file supabase/.env
else
  echo "4/4 Fertig! Falls noch nicht gesetzt, Secrets einmalig setzen (oder supabase/.env aus supabase/.env.example anlegen):"
  echo "  supabase secrets set GEMINI_API_KEY=<DEIN_KEY> RESEND_API_KEY=<DEIN_KEY> SUPER_PUK_FROM_EMAIL=noreply@deine-domain.de"
fi
