# MPIV Node API

API complementar ao projeto **Pasture Monitoring by Vegetation Indices**, construída com **Node.js**, **Express** e **MongoDB**. Ela gerencia sessões de pastejo monitoradas em campo para enriquecer os dados capturados pela API principal escrita em Spring Boot.

## 🚀 Funcionalidades

- CRUD completo da entidade `GrazingSession` (sessão de pastejo).
- Modelagem de dados com **mongoose**.
- Exposição dos recursos por meio de endpoints **REST**.
- Middleware de tratamento de erros e rota de health-check.

## 📦 Instalação

```bash
cd node-api
npm install
```

## ⚙️ Configuração

1. Copie o arquivo `.env.example` para `.env`:
   ```bash
   cp .env.example .env
   ```
2. Ajuste as variáveis de ambiente conforme a sua instância do MongoDB.

## ▶️ Execução

Inicie a API em modo desenvolvimento (com recarregamento automático):

```bash
npm run dev
```

Ou em modo de produção:

```bash
npm start
```

A aplicação ficará disponível em `http://localhost:4000` por padrão.

## 📚 Endpoints Principais

| Método | Rota                              | Descrição                                       |
|--------|-----------------------------------|-------------------------------------------------|
| GET    | `/health`                         | Verifica o status da API.                       |
| GET    | `/api/grazing-sessions`           | Lista todas as sessões de pastejo.              |
| GET    | `/api/grazing-sessions/:id`       | Obtém uma sessão específica por ID.             |
| POST   | `/api/grazing-sessions`           | Cria uma nova sessão de pastejo.                |
| PUT    | `/api/grazing-sessions/:id`       | Atualiza uma sessão existente.                  |
| DELETE | `/api/grazing-sessions/:id`       | Remove uma sessão de pastejo.                   |

## 🧪 Corpo da Requisição

```json
{
  "pastureName": "Fazenda Santa Rita - Talhão 3",
  "herdSize": 120,
  "startDate": "2024-05-01",
  "endDate": "2024-05-05",
  "averageVegetationIndex": 0.78,
  "notes": "Pastejo rotacionado com boa cobertura vegetativa."
}
```

## 📝 Scripts Disponíveis

- `npm run dev`: inicia o servidor com **nodemon**.
- `npm start`: inicia o servidor em modo de produção.
- `npm run lint`: executa o ESLint utilizando a configuração Standard.

## 🛡 Tratamento de Erros

- **400**: erros de validação provenientes do mongoose.
- **404**: sessão não encontrada.
- **500**: erro interno inesperado.

## 🗃 Modelo de Dados

```mermaid
classDiagram
    class GrazingSession {
      +String pastureName
      +Number herdSize
      +Date startDate
      +Date endDate
      +Number averageVegetationIndex
      +String notes
    }
```

## 📄 Licença

Este projeto segue a licença MIT, assim como o repositório principal.
