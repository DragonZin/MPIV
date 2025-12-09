"use client";

import "bootstrap/dist/css/bootstrap.min.css";
import { useEffect, useMemo, useState } from "react";

interface PastureSummary {
  id?: number | string;
  name?: string;
  areaHectares?: number;
  location?: string;
  createdAt?: string;
  updatedAt?: string;
}

interface VegetationIndexSummary {
  id?: number | string;
  indexValue?: number;
  captureDate?: string;
  createdAt?: string;
  pasture?: { name?: string };
}

interface GrazingSession {
  id?: string;
  _id?: string;
  pastureName?: string;
  herdSize?: number;
  startDate?: string;
  endDate?: string;
  averageVegetationIndex?: number;
  createdAt?: string;
}

function resolveList<T>(data: unknown): T[] {
  if (Array.isArray(data)) return data as T[];
  if (
    data &&
    typeof data === "object" &&
    "content" in data &&
    Array.isArray((data as { content: unknown }).content)
  ) {
    return (data as { content: T[] }).content;
  }
  return [];
}

function toTimestamp(value?: string) {
  const timestamp = value ? new Date(value).getTime() : NaN;
  return Number.isFinite(timestamp) ? timestamp : 0;
}

function formatDate(value?: string) {
  if (!value) return "-";
  const parsed = new Date(value);
  if (Number.isNaN(parsed.getTime())) return value;
  return parsed.toLocaleDateString();
}

const SPRING_API_BASE =
  process.env.NEXT_PUBLIC_SPRING_API_URL ?? "http://192.168.30.67/api/spring";
const NODE_API_BASE =
  process.env.NEXT_PUBLIC_NODE_API_URL ?? "http://192.168.30.67/api/node";

export default function Home() {
  const [pastures, setPastures] = useState<PastureSummary[]>([]);
  const [vegetationIndices, setVegetationIndices] =
    useState<VegetationIndexSummary[]>([]);
  const [grazingSessions, setGrazingSessions] = useState<GrazingSession[]>([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState<string | null>(null);

  useEffect(() => {
    let isMounted = true;

    const fetchData = async () => {
      setLoading(true);
      setError(null);

      try {
        const [pastureRes, vegetationRes, grazingRes] = await Promise.all([
          fetch(`${SPRING_API_BASE}/pasture`),
          fetch(`${SPRING_API_BASE}/vegetation-index`),
          fetch(`${NODE_API_BASE}/grazing-sessions`),
        ]);

        if (!pastureRes.ok || !vegetationRes.ok || !grazingRes.ok) {
          throw new Error("Não foi possível carregar todos os dados necessários.");
        }

        const [pastureJson, vegetationJson, grazingJson] = await Promise.all([
          pastureRes.json(),
          vegetationRes.json(),
          grazingRes.json(),
        ]);

        if (!isMounted) return;

        setPastures(resolveList<PastureSummary>(pastureJson));
        setVegetationIndices(resolveList<VegetationIndexSummary>(vegetationJson));
        setGrazingSessions(resolveList<GrazingSession>(grazingJson));
      } catch (err) {
        if (!isMounted) return;
        const message =
          err instanceof Error
            ? err.message
            : "Erro inesperado ao carregar os dados.";
        setError(message);
      } finally {
        if (isMounted) setLoading(false);
      }
    };

    fetchData();

    return () => {
      isMounted = false;
    };
  }, []);

  const latestPastures = useMemo(
    () =>
      [...pastures]
        .sort((a, b) => toTimestamp(b.createdAt) - toTimestamp(a.createdAt))
        .slice(0, 5),
    [pastures],
  );

  const latestVegetationIndices = useMemo(
    () =>
      [...vegetationIndices]
        .sort((a, b) => toTimestamp(b.captureDate) - toTimestamp(a.captureDate))
        .slice(0, 5),
    [vegetationIndices],
  );

  const latestGrazingSessions = useMemo(
    () =>
      [...grazingSessions]
        .sort((a, b) => toTimestamp(b.startDate) - toTimestamp(a.startDate))
        .slice(0, 5),
    [grazingSessions],
  );

  const totalPastures = pastures.length;
  const totalVegetationIndices = vegetationIndices.length;
  const totalGrazingSessions = grazingSessions.length;

  if (loading) {
    return (
      <div className="d-flex align-items-center justify-content-center vh-100">
        <div className="spinner-border text-primary" role="status" aria-hidden="true" />
        <span className="ms-3">Carregando dados do painel...</span>
      </div>
    );
  }

  return (
    <div className="container py-4">
      <div className="mb-4">
        <h1 className="fw-bold">Painel de Monitoramento</h1>
        <p className="text-muted mb-0">
          Visão geral dos dados mais recentes de pastagens e sessões de pastejo.
        </p>
      </div>

      {error && (
        <div className="alert alert-danger" role="alert">
          {error}
        </div>
      )}

      <div className="row g-3 mb-4">
        <div className="col-md-4">
          <div className="card shadow-sm h-100">
            <div className="card-body">
              <h5 className="card-title">Pastagens</h5>
              <p className="card-text display-6 mb-2">{totalPastures}</p>
              <p className="text-muted mb-0">Total de pastagens cadastradas</p>
            </div>
          </div>
        </div>
        <div className="col-md-4">
          <div className="card shadow-sm h-100">
            <div className="card-body">
              <h5 className="card-title">Índices de Vegetação</h5>
              <p className="card-text display-6 mb-2">{totalVegetationIndices}</p>
              <p className="text-muted mb-0">Registros mais recentes do Spring</p>
            </div>
          </div>
        </div>
        <div className="col-md-4">
          <div className="card shadow-sm h-100">
            <div className="card-body">
              <h5 className="card-title">Sessões de Pastejo</h5>
              <p className="card-text display-6 mb-2">{totalGrazingSessions}</p>
              <p className="text-muted mb-0">Sessões registradas via Node</p>
            </div>
          </div>
        </div>
      </div>

      <div className="row g-4">
        <div className="col-lg-4">
          <div className="card h-100 shadow-sm">
            <div className="card-header bg-white fw-bold">Últimas Pastagens</div>
            <div className="card-body p-0">
              {latestPastures.length === 0 ? (
                <p className="text-center text-muted py-4 mb-0">
                  Nenhuma pastagem encontrada.
                </p>
              ) : (
                <ul className="list-group list-group-flush">
                  {latestPastures.map((pasture) => (
                    <li key={pasture.id ?? pasture.name} className="list-group-item">
                      <div className="d-flex justify-content-between align-items-start">
                        <div>
                          <div className="fw-semibold">{pasture.name ?? "Pastagem"}</div>
                          <div className="text-muted small">
                            Área: {pasture.areaHectares ?? "-"} ha
                          </div>
                        </div>
                        <span className="badge text-bg-light">
                          {formatDate(pasture.createdAt)}
                        </span>
                      </div>
                      {pasture.location && (
                        <div className="mt-1 text-muted small">{pasture.location}</div>
                      )}
                    </li>
                  ))}
                </ul>
              )}
            </div>
          </div>
        </div>

        <div className="col-lg-4">
          <div className="card h-100 shadow-sm">
            <div className="card-header bg-white fw-bold">Últimos Índices</div>
            <div className="card-body p-0">
              {latestVegetationIndices.length === 0 ? (
                <p className="text-center text-muted py-4 mb-0">
                  Nenhum índice de vegetação encontrado.
                </p>
              ) : (
                <ul className="list-group list-group-flush">
                  {latestVegetationIndices.map((index) => (
                    <li key={index.id} className="list-group-item">
                      <div className="d-flex justify-content-between align-items-start">
                        <div>
                          <div className="fw-semibold">
                            {index.pasture?.name ?? "Pastagem"}
                          </div>
                          <div className="text-muted small">
                            Índice: {index.indexValue ?? "-"}
                          </div>
                        </div>
                        <span className="badge text-bg-light">
                          {formatDate(index.captureDate || index.createdAt)}
                        </span>
                      </div>
                    </li>
                  ))}
                </ul>
              )}
            </div>
          </div>
        </div>

        <div className="col-lg-4">
          <div className="card h-100 shadow-sm">
            <div className="card-header bg-white fw-bold">Sessões de Pastejo</div>
            <div className="card-body p-0">
              {latestGrazingSessions.length === 0 ? (
                <p className="text-center text-muted py-4 mb-0">
                  Nenhuma sessão de pastejo encontrada.
                </p>
              ) : (
                <div className="table-responsive">
                  <table className="table mb-0 align-middle">
                    <thead>
                      <tr>
                        <th>Pastagem</th>
                        <th className="text-end">Rebanho</th>
                        <th>Início</th>
                        <th>Fim</th>
                      </tr>
                    </thead>
                    <tbody>
                      {latestGrazingSessions.map((session) => (
                        <tr key={session.id ?? session._id}>
                          <td>{session.pastureName ?? "-"}</td>
                          <td className="text-end">{session.herdSize ?? "-"}</td>
                          <td>{formatDate(session.startDate ?? session.createdAt)}</td>
                          <td>{formatDate(session.endDate)}</td>
                        </tr>
                      ))}
                    </tbody>
                  </table>
                </div>
              )}
            </div>
          </div>
        </div>
      </div>
    </div>
  );
}
