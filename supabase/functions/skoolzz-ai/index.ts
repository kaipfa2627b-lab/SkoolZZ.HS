// $koolZZ HS Supabase Edge Function: skoolzz-ai
// Deploy: supabase functions deploy skoolzz-ai
// Secret: supabase secrets set GEMINI_API_KEY=<dein_api_key>

const corsHeaders = {
  "Access-Control-Allow-Origin": "*",
  "Access-Control-Allow-Headers": "authorization, x-client-info, apikey, content-type",
};

function stripJsonCodeFences(raw: string): string {
  const trimmed = raw.trim();
  if (trimmed.startsWith("```")) {
    return trimmed
      .replace(/^```(?:json)?\s*/i, "")
      .replace(/\s*```$/, "")
      .trim();
  }
  return trimmed;
}

Deno.serve(async (req: Request) => {
  if (req.method === "OPTIONS") {
    return new Response("ok", { headers: corsHeaders });
  }

  try {
    const authHeader = req.headers.get("authorization") ?? "";
    const apiKeyHeader = req.headers.get("apikey") ?? "";
    if (!authHeader && !apiKeyHeader) {
      return new Response(
        JSON.stringify({ error: "Missing Supabase apikey or authorization header." }),
        { status: 401, headers: { ...corsHeaders, "Content-Type": "application/json" } },
      );
    }

    const apiKey = Deno.env.get("GEMINI_API_KEY") ?? "";
    if (!apiKey) {
      return new Response(
        JSON.stringify({ error: "GEMINI_API_KEY secret is not configured in Supabase." }),
        { status: 503, headers: { ...corsHeaders, "Content-Type": "application/json" } },
      );
    }

    const body = await req.json();
    const action = String(body.action ?? "text_analysis");
    const model = Deno.env.get("SKOOLZZ_AI_MODEL") ?? "gemini-2.5-flash";
    const endpoint =
      `https://generativelanguage.googleapis.com/v1beta/models/${model}:generateContent?key=${apiKey}`;

    const parts: Array<Record<string, unknown>> = [];
    const systemPrompt =
      "Du bist ein präziser medizinisch-pädagogischer Assistent für Pflegefachassistenz (PFA 26.27b) auf Deutsch.";

    if (action === "text_analysis") {
      parts.push({ text: `${systemPrompt}\n\nAufgabe:\n${String(body.prompt ?? "").slice(0, 24_000)}` });
      if (Array.isArray(body.imagesBase64)) {
        for (const b64 of body.imagesBase64.slice(0, 4)) {
          if (b64) parts.push({ inlineData: { mimeType: "image/jpeg", data: String(b64) } });
        }
      } else if (body.imageBase64) {
        parts.push({ inlineData: { mimeType: "image/jpeg", data: String(body.imageBase64) } });
      }
    } else if (action === "image_diagram") {
      parts.push({
        text: `${systemPrompt}\nErkläre die medizinische Abbildung „${String(body.title ?? "Abbildung").slice(0, 200)}“ strukturiert für die Pflegepraxis.`,
      });
      if (body.imageBase64) {
        parts.push({ inlineData: { mimeType: "image/jpeg", data: String(body.imageBase64) } });
      }
    } else if (action === "scan_analysis") {
      parts.push({
        text: `${systemPrompt}
Antworte ausschließlich als JSON-Objekt mit genau diesen Feldern:
{
  "documentType": "Arbeitsblatt | Notiz | Fachbuch",
  "suggestedCeCode": "erkannter CE-Code oder leerer String, falls keiner erkennbar",
  "title": "kurzer Dokumenttitel",
  "correctedOcrText": "sprachlich korrigierter OCR-Text",
  "uncertainWords": "kommagetrennte unsichere Fachbegriffe",
  "qrNotice": ""
}
OCR-Rohdaten:
${String(body.notes ?? "").slice(0, 20_000)}`,
      });
      if (body.imageBase64) {
        parts.push({ inlineData: { mimeType: "image/jpeg", data: String(body.imageBase64) } });
      }
    } else if (action === "group_presentation") {
      const participants = Array.isArray(body.participants) && body.participants.length > 0
        ? body.participants.map(String)
        : ["Team"];
      parts.push({
        text: `${systemPrompt}
Erstelle eine Gruppenpräsentation als JSON-Objekt:
{
  "title": "${String(body.topic ?? "Präsentation").slice(0, 200)}",
  "slides": [
    {
      "slideNumber": 1,
      "title": "Folientitel",
      "bulletPoints": ["Punkt 1", "Punkt 2"],
      "assignedMember": "${participants[0] ?? "Team"}",
      "memberColorHex": "#00E5CC",
      "speakerScript": "Ausformulierter Sprechertext",
      "estimatedMinutes": 2,
      "sourceCitation": "Quelle"
    }
  ]
}
Thema: ${String(body.topic ?? "").slice(0, 300)}
Teilnehmer: ${participants.join(", ")}
Gesamtdauer (Min): ${Number(body.totalMinutes ?? 10)}
Theme: ${String(body.themeName ?? "Türkis")}
Materialauszug: ${String(body.sourceContext ?? "").slice(0, 12_000)}`,
      });
      if (Array.isArray(body.imagesBase64)) {
        for (const b64 of body.imagesBase64.slice(0, 4)) {
          if (b64) parts.push({ inlineData: { mimeType: "image/jpeg", data: String(b64) } });
        }
      }
    } else {
      parts.push({ text: String(body.prompt ?? "").slice(0, 24_000) });
    }

    const upstream = await fetch(endpoint, {
      method: "POST",
      headers: { "Content-Type": "application/json" },
      body: JSON.stringify({
        contents: [{ role: "user", parts }],
        generationConfig: action === "scan_analysis" || action === "group_presentation"
          ? { responseMimeType: "application/json" }
          : undefined,
      }),
    });

    const data = await upstream.json();
    const rawText: string =
      data?.candidates?.[0]?.content?.parts?.[0]?.text ?? "";

    if (!upstream.ok || !rawText) {
      return new Response(
        JSON.stringify({ error: "Upstream AI request failed", details: data }),
        { status: 502, headers: { ...corsHeaders, "Content-Type": "application/json" } },
      );
    }

    if (action === "scan_analysis" || action === "group_presentation") {
      const cleanJson = stripJsonCodeFences(rawText);
      try {
        JSON.parse(cleanJson);
      } catch {
        return new Response(
          JSON.stringify({ error: "Upstream AI did not return valid JSON", rawText: cleanJson.slice(0, 400) }),
          { status: 502, headers: { ...corsHeaders, "Content-Type": "application/json" } },
        );
      }
      return new Response(cleanJson, {
        status: 200,
        headers: { ...corsHeaders, "Content-Type": "application/json" },
      });
    }

    return new Response(JSON.stringify({ text: rawText }), {
      status: 200,
      headers: { ...corsHeaders, "Content-Type": "application/json" },
    });
  } catch (err) {
    return new Response(
      JSON.stringify({ error: String(err) }),
      { status: 500, headers: { ...corsHeaders, "Content-Type": "application/json" } },
    );
  }
});
