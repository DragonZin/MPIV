"use client";

import { useMemo } from "react";

const cognitoDomain = process.env.NEXT_PUBLIC_COGNITO_DOMAIN;
const clientId = process.env.NEXT_PUBLIC_COGNITO_CLIENT_ID;
const redirectUri = process.env.NEXT_PUBLIC_COGNITO_REDIRECT_URI;

const scopes = ["openid", "profile", "email"];

function buildAuthorizeUrl() {
  if (!cognitoDomain || !clientId || !redirectUri) {
    return "";
  }

  const params = new URLSearchParams({
    response_type: "code",
    client_id: clientId,
    redirect_uri: redirectUri,
    scope: scopes.join(" "),
  });

  return `${cognitoDomain}/oauth2/authorize?${params.toString()}`;
}

export default function LoginPage() {
  const authorizeUrl = useMemo(() => buildAuthorizeUrl(), []);
  const hasConfig = Boolean(authorizeUrl);

  const handleLogin = () => {
    if (!authorizeUrl) return;
    window.location.href = authorizeUrl;
  };

  return (
    <div className="flex min-h-screen items-center justify-center bg-zinc-50 text-zinc-900">
      <div className="flex flex-col gap-6 rounded-2xl bg-white p-10 shadow-lg">
        <div className="space-y-2 text-center">
          <h1 className="text-2xl font-semibold">Acessar com Cognito</h1>
          <p className="text-sm text-zinc-600">
            Clique em entrar para continuar usando sua conta.
          </p>
        </div>

        {!hasConfig ? (
          <p className="text-sm text-red-600">
            Configure as variáveis NEXT_PUBLIC_COGNITO_DOMAIN, NEXT_PUBLIC_COGNITO_CLIENT_ID e
            NEXT_PUBLIC_COGNITO_REDIRECT_URI para habilitar o login.
          </p>
        ) : (
          <button
            type="button"
            onClick={handleLogin}
            className="rounded-lg bg-blue-600 px-4 py-2 text-sm font-semibold text-white shadow hover:bg-blue-700 focus:outline-none focus:ring-2 focus:ring-blue-400"
          >
            Entrar com Cognito
          </button>
        )}
      </div>
    </div>
  );
}
