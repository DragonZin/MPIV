"use client";

import { useEffect, useState } from "react";
import { useRouter, useSearchParams } from "next/navigation";

const cognitoDomain = process.env.NEXT_PUBLIC_COGNITO_DOMAIN;
const clientId = process.env.NEXT_PUBLIC_COGNITO_CLIENT_ID;
const redirectUri = process.env.NEXT_PUBLIC_COGNITO_REDIRECT_URI;

interface TokenResponse {
  access_token: string;
  id_token: string;
  refresh_token?: string;
  expires_in?: number;
  token_type?: string;
}

export default function CallbackClient() {
  const router = useRouter();
  const searchParams = useSearchParams();
  const [error, setError] = useState<string | null>(null);

  useEffect(() => {
    const code = searchParams.get("code");
    const authError = searchParams.get("error");

    if (authError) {
      // Preserve the error for the login page to surface; keep the flow client-side for export compatibility.
      const redirectUrl = `/login?error=${encodeURIComponent(authError)}`;
      setError("Ocorreu um erro de autenticação. Redirecionando para login...");
      router.replace(redirectUrl);
      return;
    }

    if (!code || !cognitoDomain || !clientId || !redirectUri) {
      setError("Não foi possível completar a autenticação. Redirecionando...");
      router.replace("/login");
      return;
    }

    const exchangeCode = async () => {
      try {
        const body = new URLSearchParams({
          grant_type: "authorization_code",
          client_id: clientId,
          code,
          redirect_uri: redirectUri,
        });

        const response = await fetch(`${cognitoDomain}/oauth2/token`, {
          method: "POST",
          headers: {
            "Content-Type": "application/x-www-form-urlencoded",
          },
          body: body.toString(),
        });

        if (!response.ok) {
          throw new Error("Falha ao trocar o código por tokens");
        }

        const data = (await response.json()) as TokenResponse;

        if (!data.id_token || !data.access_token) {
          throw new Error("Tokens não recebidos");
        }

        sessionStorage.setItem("id_token", data.id_token);
        sessionStorage.setItem("access_token", data.access_token);

        if (data.refresh_token) {
          sessionStorage.setItem("refresh_token", data.refresh_token);
        }

        router.replace("/");
      } catch (err) {
        console.error(err);
        setError("Ocorreu um erro ao autenticar. Redirecionando para login...");
        sessionStorage.removeItem("id_token");
        sessionStorage.removeItem("access_token");
        sessionStorage.removeItem("refresh_token");
        router.replace("/login");
      }
    };

    void exchangeCode();
  }, [router, searchParams]);

  return (
    <div className="flex min-h-screen items-center justify-center bg-zinc-50 text-zinc-900">
      <div className="rounded-2xl bg-white p-8 text-center shadow-lg">
        <p className="text-sm font-medium text-zinc-700">Processando autenticação...</p>
        {error && <p className="mt-2 text-xs text-red-600">{error}</p>}
      </div>
    </div>
  );
}
