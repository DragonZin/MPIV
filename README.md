# 🌱 Pasture Monitoring by Vegetation Indices

Projeto acadêmico desenvolvido em **Java + Spring Boot + Spring Data JPA**, com foco em **monitoramento de pastagens** a partir de **índices vegetativos** (ex.: NDVI, EVI, SAVI).  
A aplicação modela produtores, pastagens, imagens de satélite e índices calculados, permitindo organizar os dados e facilitar futuras análises.

---

## 📑 Sumário
- [Objetivo](#-objetivo)
- [Modelo de Domínio](#-modelo-de-domínio)
- [Tecnologias Utilizadas](#-tecnologias-utilizadas)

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

1. Inicie a aplicação (por exemplo com `./mvnw spring-boot:run`).
2. Abra o navegador e acesse [http://localhost:8080/swagger-ui.html](http://localhost:8080/swagger-ui.html).

### Exemplos de uso

- **Autenticação:** utilize o endpoint `POST /auth/login` para obter um token JWT. O corpo deve conter `email` e `password` conforme especificado na documentação.
- **Produtores:** operações CRUD disponíveis em `/api/farmer`. Ex.: `GET /api/farmer` retorna a listagem paginada.
- **Pastagens e análises:** endpoints `/api/pasture`, `/api/satellite-image` e `/api/vegetation-index` permitem cadastrar e consultar os dados monitorados.

A interface interativa descreve os modelos de requisição e resposta, incluindo exemplos e códigos de retorno para cada operação.
