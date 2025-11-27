# MPIV — Pasture Monitoring by Vegetation Indices

Repositório do projeto **MPIV (Pasture Monitoring by Vegetation Indices)**. Ele concentra o front end e duas APIs complementares que apoiam o monitoramento de pastagens via índices de vegetação:

- **api-spring**: serviço principal em Java + Spring Boot responsável por modelar produtores, pastagens, imagens de satélite e índices calculados.
- **api-node**: serviço auxiliar em Node.js utilizado para registrar sessões de pastejo observadas em campo e enriquecer as informações coletadas pela API principal.
- **front end**: para consumo e visualização dos dados das apis.

Além dos códigos-fonte, o repositório inclui automações via Jenkins e artefatos de containerização para facilitar o desenvolvimento local.

## 🗂 Estrutura do repositório

```
.
├── api-spring/     # API principal em Spring Boot
├── api-node/       # API complementar em Node.js/Express + MongoDB
├── frontend/       # FrontEnd para consumo dos dados
└── Jenkinsfile
```

Cada pasta de serviço possui um `README.md` com mais detalhes funcionais e instruções específicas de configuração.

## 💻 Execução manual dos serviços

### API Spring (Java + Maven)

```bash
cd api-spring
./mvnw spring-boot:run
```

A documentação interativa (Swagger UI) ficará acessível em `http://localhost:8080/swagger-ui.html`.

### API Node (Node.js + Express)

1. Instale as dependências: `npm install`
2. Configure o arquivo `.env` (use o existente como base ou crie um novo).
3. Execute em modo desenvolvimento com recarregamento automático:

```bash
npm run dev
```

Para executar em produção utilize `npm start`.

## 🧪 Testes e verificações

- API Spring: `./mvnw test`
- API Node: `npm run lint`

Consulte os READMEs individuais para detalhes adicionais sobre endpoints, modelo de dados e scripts auxiliares.
