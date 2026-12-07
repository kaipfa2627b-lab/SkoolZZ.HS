// $koolZZ HS Supabase Edge Function: send-super-puk
// Deploy: supabase functions deploy send-super-puk
// Secrets: supabase secrets set RESEND_API_KEY=<key> SUPER_PUK_FROM_EMAIL="noreply@deine-domain.de"

const corsHeaders = {
  "Access-Control-Allow-Origin": "*",
  "Access-Control-Allow-Headers": "authorization, x-client-info, apikey, content-type",
};

const EMAIL_REGEX = /^[^\s@]+@[^\s@]+\.[^\s@]{2,}$/;
const PUK_CODE_REGEX = /^\d{6}$/;

Deno.serve(async (req: Request) => {
  if (req.method === "OPTIONS") {
    return new Response("ok", { headers: corsHeaders });
  }

  try {
    const authHeader = req.headers.get("authorization") ?? "";
    const apiKeyHeader = req.headers.get("apikey") ?? "";
    if (!authHeader && !apiKeyHeader) {
      return new Response(
        JSON.stringify({ sent: false, error: "Missing Supabase apikey or authorization header." }),
        { status: 401, headers: { ...corsHeaders, "Content-Type": "application/json" } },
      );
    }

    const resendKey = Deno.env.get("RESEND_API_KEY") ?? "";
    const fromEmail = Deno.env.get("SUPER_PUK_FROM_EMAIL") ?? "onboarding@resend.dev";
    if (!resendKey) {
      return new Response(
        JSON.stringify({ sent: false, error: "RESEND_API_KEY is not configured in Supabase Secrets." }),
        { status: 503, headers: { ...corsHeaders, "Content-Type": "application/json" } },
      );
    }

    const body = await req.json();
    const email = String(body.email ?? "").trim();
    const code = String(body.code ?? "").trim();
    const expiresMinutes = Math.min(30, Math.max(1, Number(body.expiresMinutes ?? 10) || 10));

    if (!EMAIL_REGEX.test(email) || !PUK_CODE_REGEX.test(code)) {
      return new Response(
        JSON.stringify({ sent: false, error: "Valid email and 6-digit numeric code are required." }),
        { status: 400, headers: { ...corsHeaders, "Content-Type": "application/json" } },
      );
    }

    const mailRes = await fetch("https://api.resend.com/emails", {
      method: "POST",
      headers: {
        Authorization: `Bearer ${resendKey}`,
        "Content-Type": "application/json",
      },
      body: JSON.stringify({
        from: `$koolZZ HS Sicherheit <${fromEmail}>`,
        to: [email],
        subject: "Dein einmaliger $koolZZ HS Super-PUK",
        text: `Dein 6-stelliger Super-PUK lautet: ${code}\n\nDieser Einmalcode ist ${expiresMinutes} Minuten gültig.`,
      }),
    });

    if (!mailRes.ok) {
      const errBody = await mailRes.text();
      return new Response(
        JSON.stringify({ sent: false, error: errBody }),
        { status: 502, headers: { ...corsHeaders, "Content-Type": "application/json" } },
      );
    }

    return new Response(JSON.stringify({ sent: true }), {
      status: 200,
      headers: { ...corsHeaders, "Content-Type": "application/json" },
    });
  } catch (err) {
    return new Response(
      JSON.stringify({ sent: false, error: String(err) }),
      { status: 500, headers: { ...corsHeaders, "Content-Type": "application/json" } },
    );
  }
});
