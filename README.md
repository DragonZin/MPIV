# 🌱 Pasture Monitoring by Vegetation Indices

Projeto acadêmico desenvolvido em **Java + Spring Boot + Spring Data JPA**, com foco em **monitoramento de pastagens** a partir de **índices vegetativos** (ex.: NDVI, EVI, SAVI).  
A aplicação modela produtores, pastagens, imagens de satélite e índices calculados, permitindo organizar os dados e facilitar futuras análises.

---

## 📑 Sumário
- [Objetivo](#-objetivo)
- [Modelo de Domínio](#-modelo-de-domínio)
- [Tecnologias Utilizadas](#-tecnologias-utilizadas)
- [Documentação da API](-documentação-da-api)

---

## 🎯 Objetivo
O sistema tem como objetivo:
- Modelar **áreas de pastagem** pertencentes a produtores;
- Relacionar essas áreas com **imagens de satélite**;
- Registrar **índices vegetativos** calculados sobre essas imagens, em diferentes datas;
- Oferecer uma base sólida para aplicações de **geoprocessamento** e **gestão agrícola**.

---

## 🗂 Modelo de Domínio

O projeto é baseado em **4 entidades principais**:

1. **Farmer** → representa o produtor rural.  
2. **Pasture** → representa a pastagem monitorada.  
3. **SatelliteImage** → armazena os metadados das imagens de satélite.  
4. **VegetationIndex** → armazena os índices vegetativos calculados a partir das imagens.

---

## 🛠 Tecnologias Utilizadas
- **Java 24+**
- **Spring Boot 3+**
- **Spring Data JPA**
- **Lombok**
- **Maven**
- **SpringDoc OpenAPI**

---

## 📘 Documentação da API

A aplicação expõe uma documentação interativa gerada automaticamente com o **Swagger UI**. Para acessá-la:

1. Acesse [http://localhost:8080/swagger-ui.html](http://localhost:8080/swagger-ui.html).

---

## 🌐 API complementar em Node.js + MongoDB

Além da API principal em Spring Boot, o projeto agora conta com uma API desenvolvida em **Node.js + Express**, utilizando **MongoDB** para registrar sessões de pastejo em campo:

- Código-fonte disponível em [`node-api/`](node-api/).
- CRUD completo da entidade `GrazingSession`, modelada com `mongoose`.
- Endpoints REST documentados no [README dedicado](node-api/README.md).

### Como executar

```bash
cd node-api
npm install
cp .env.example .env
npm run dev
```

A API estará disponível em `http://localhost:4000` (configurável via `.env`).
