FROM node:20-alpine AS base

WORKDIR /app

RUN apk add --no-cache ca-certificates && update-ca-certificates

COPY package*.json ./
RUN npm ci --only=production

COPY src ./src

ENV NODE_ENV=production \
    PORT=4000

EXPOSE 4000

CMD ["node", "src/server.js"]
