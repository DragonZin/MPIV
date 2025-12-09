import { Suspense } from "react";
import CallbackClient from "./CallbackClient";

export default function AuthCallbackPage() {
  return (
    // Wrapping the client component in Suspense prevents build-time errors from hooks like useSearchParams.
    <Suspense fallback={<p>Carregando callback de autenticação...</p>}>
      <CallbackClient />
    </Suspense>
  );
}
