# Build stage for the Next.js frontend
FROM node:20-alpine AS builder
WORKDIR /app

# Install dependencies
COPY app/package*.json ./
RUN npm install

# Copy source and build
COPY app .
ENV NEXT_TELEMETRY_DISABLED=1
RUN npm run build && npx next export

# Runtime stage serving static assets with Nginx
FROM nginx:1.27-alpine
COPY nginx.conf /etc/nginx/conf.d/default.conf
COPY --from=builder /app/out /usr/share/nginx/html
EXPOSE 80
