"use client";

import {
  createContext,
  useCallback,
  useContext,
  useEffect,
  useMemo,
  useState,
  type ReactNode,
} from "react";
import { usePathname, useRouter } from "next/navigation";

interface JwtPayload {
  sub?: string;
  email?: string;
  name?: string;
  given_name?: string;
  family_name?: string;
  exp?: number;
  [key: string]: unknown;
}

interface AuthContextValue {
  user: JwtPayload | null;
  accessToken: string | null;
  isAuthenticated: boolean;
  login: () => void;
  logout: () => void;
}

const AuthContext = createContext<AuthContextValue | undefined>(undefined);

function decodeJwt(token: string): JwtPayload | null {
  try {
    const [, payload] = token.split(".");
    if (!payload) return null;
    const base64 = payload.replace(/-/g, "+").replace(/_/g, "/");
    const jsonPayload = atob(base64);
    return JSON.parse(jsonPayload) as JwtPayload;
  } catch (error) {
    console.error("Erro ao decodificar JWT", error);
    return null;
  }
}

export function AuthProvider({ children }: { children: ReactNode }) {
  const router = useRouter();
  const pathname = usePathname();
  const [user, setUser] = useState<JwtPayload | null>(null);
  const [accessToken, setAccessToken] = useState<string | null>(null);
  const [isAuthenticated, setIsAuthenticated] = useState(false);

  const resetSession = useCallback(() => {
    sessionStorage.removeItem("id_token");
    sessionStorage.removeItem("access_token");
    sessionStorage.removeItem("refresh_token");
    setUser(null);
    setAccessToken(null);
    setIsAuthenticated(false);
  }, []);

  const handleLogout = useCallback(() => {
    resetSession();
    router.replace("/login");
  }, [resetSession, router]);

  const handleLogin = useCallback(() => {
    router.push("/login");
  }, [router]);

  const ensureValidSession = useCallback(() => {
    const storedIdToken = sessionStorage.getItem("id_token");
    const storedAccessToken = sessionStorage.getItem("access_token");

    if (!storedIdToken || !storedAccessToken) {
      resetSession();
      return;
    }

    const decoded = decodeJwt(storedIdToken);

    if (!decoded?.exp || decoded.exp * 1000 < Date.now()) {
      // Espaço reservado para fluxo de refresh token se habilitado no Cognito.
      handleLogout();
      return;
    }

    setUser({
      ...decoded,
      name: decoded.name ?? decoded.given_name,
    });
    setAccessToken(storedAccessToken);
    setIsAuthenticated(true);
  }, [handleLogout, resetSession]);

  useEffect(() => {
    // A validação da sessão precisa ajustar o estado do provider assim que a rota mudar.
    // eslint-disable-next-line react-hooks/set-state-in-effect
    ensureValidSession();
  }, [ensureValidSession, pathname]);

  const value = useMemo(
    () => ({
      user,
      accessToken,
      isAuthenticated,
      login: handleLogin,
      logout: handleLogout,
    }),
    [accessToken, handleLogin, handleLogout, isAuthenticated, user],
  );

  return <AuthContext.Provider value={value}>{children}</AuthContext.Provider>;
}

export function useAuth() {
  const context = useContext(AuthContext);

  if (!context) {
    throw new Error("useAuth deve ser usado dentro de um AuthProvider");
  }

  return context;
}
