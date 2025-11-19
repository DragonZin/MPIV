# MPIV Node API

API complementar ao projeto **Monitoramento de Pastagem por Indices Vegetativos**, construida com **Node.js**, **Express** e **MongoDB**. Ela expande os dados coletados pela API Spring principal com o CRUD de sessoes de pastejo e agora inclui um produtor de mensagens RabbitMQ para o fluxo de alertas ambientais.

## Funcionalidades

- CRUD completo da entidade `GrazingSession`.
- Modelagem de dados e validacoes com **mongoose**.
- Middleware centralizado para tratamento de erros e rota de health-check.
- Produtor de mensagens que publica alertas de temperatura/umidade/NDVI no RabbitMQ.

## Instalacao

```bash
cd api-node
npm install
```

## Configuracao

1. Duplique o arquivo `.env` fornecido ou crie um novo arquivo com as variaveis abaixo.
2. Ajuste as credenciais do MongoDB e, opcionalmente, a conexao do RabbitMQ.

```
PORT=4000
MONGODB_URI=mongodb+srv://usuario:senha@cluster/mpiv
RABBITMQ_URI=amqp://guest:guest@localhost:5672
RABBITMQ_ALERT_QUEUE=mpiv.alerts
ALERT_MAX_TEMPERATURE=34
ALERT_MIN_HUMIDITY=30
ALERT_MIN_VEGETATION_INDEX=0.35
```

## Execucao

```bash
npm run dev   # modo desenvolvimento com nodemon
npm start     # modo producao
```

A API fica disponivel em `http://localhost:4000` por padrao.

## Endpoints principais

| Metodo | Rota                          | Descricao                                     |
|--------|------------------------------|-----------------------------------------------|
| GET    | `/health`                    | Verifica o status da API.                     |
| GET    | `/api/grazing-sessions`      | Lista todas as sessoes de pastejo.            |
| GET    | `/api/grazing-sessions/:id`  | Busca uma sessao especifica.                  |
| POST   | `/api/grazing-sessions`      | Cria uma nova sessao.                         |
| PUT    | `/api/grazing-sessions/:id`  | Atualiza uma sessao existente.                |
| DELETE | `/api/grazing-sessions/:id`  | Remove uma sessao.                            |
| POST   | `/api/monitoring/iot-readings` | Registra uma leitura IoT e publica alertas. |

### Corpo de requisicao (sessao de pastejo)

```json
{
  "pastureName": "Fazenda Santa Rita - Talhao 3",
  "herdSize": 120,
  "startDate": "2024-05-01",
  "endDate": "2024-05-05",
  "averageVegetationIndex": 0.78,
  "notes": "Pastejo rotacionado com boa cobertura vegetativa."
}
```

## Mensageria com RabbitMQ

O endpoint `/api/monitoring/iot-readings` recebe leituras de dispositivos IoT (temperatura, umidade, indice vegetativo) e publica um alerta na fila `mpiv.alerts` do RabbitMQ sempre que os limiares configurados forem excedidos.

### Exemplo de leitura

```http
POST http://localhost:4000/api/monitoring/iot-readings
Content-Type: application/json

{
  "pastureName": "Talhao 5",
  "deviceId": "sensor-talhao-5",
  "location": { "lat": -23.421, "lng": -50.123 },
  "temperature": 36.5,
  "humidity": 22,
  "vegetationIndex": 0.28,
  "notes": "Sensor fixo no centro da area"
}
```

Se qualquer limite (`ALERT_MAX_TEMPERATURE`, `ALERT_MIN_HUMIDITY`, `ALERT_MIN_VEGETATION_INDEX`) for violado, uma mensagem semelhante sera enviada ao broker:

```json
{
  "event": "PASTURE_ENVIRONMENT_ALERT",
  "pastureName": "Talhao 5",
  "deviceId": "sensor-talhao-5",
  "triggers": [
    { "type": "HIGH_TEMPERATURE", "threshold": 34, "value": 36.5 },
    { "type": "LOW_HUMIDITY", "threshold": 30, "value": 22 },
    { "type": "LOW_VEGETATION_INDEX", "threshold": 0.35, "value": 0.28 }
  ],
  "reading": {
    "temperature": 36.5,
    "humidity": 22,
    "vegetationIndex": 0.28,
    "collectedAt": "2025-11-20T19:35:00.000Z"
  }
}
```

### Subindo o RabbitMQ localmente

```bash
docker run -d --name mpiv-rabbit \
  -p 5672:5672 -p 15672:15672 \
  -e RABBITMQ_DEFAULT_USER=guest \
  -e RABBITMQ_DEFAULT_PASS=guest \
  rabbitmq:3.13-management
```

Configure `RABBITMQ_URI` e `RABBITMQ_ALERT_QUEUE` no `.env` para apontar para essa instancia (ou outra de sua preferencia).

### Consumidor de exemplo

O script `consumers/alert-consumer.js` simula um servico como envio de email/SMS. Ele consome a fila `mpiv.alerts` e imprime os alertas recebidos:

```bash
cd api-node
node consumers/alert-consumer.js
```

Saida esperada:

```
[AlertConsumer] Aguardando mensagens em mpiv.alerts. Pressione CTRL+C para sair.

================ ALERTA RECEBIDO ================
Evento: PASTURE_ENVIRONMENT_ALERT
Pastagem: Talhao 5
Dispositivo: sensor-talhao-5
Gatilhos:
 - HIGH_TEMPERATURE: valor 36.5 | limite 34
 - LOW_HUMIDITY: valor 22 | limite 30
 - LOW_VEGETATION_INDEX: valor 0.28 | limite 0.35
Leitura recebida: {...}
=================================================
```

## Scripts disponiveis

- `npm run dev` – inicia o servidor com nodemon.
- `npm start` – inicia o servidor em producao.
- `npm run lint` – executa o ESLint usando o padrao Standard.

## Tratamento de erros

- **400**: erros de validacao provenientes do mongoose ou payloads invalidos.
- **404**: sessao nao encontrada.
- **500**: erro interno inesperado.

## Modelo de dados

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
