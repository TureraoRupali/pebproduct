FROM node:20-alpine AS build
WORKDIR /app
COPY package.json package-lock.json ./
RUN npm ci
COPY angular.json tsconfig*.json ./
COPY public ./public
COPY src ./src
ARG FRONTEND_URL
ARG KEYCLOAK_URL
RUN test -n "$FRONTEND_URL" && test -n "$KEYCLOAK_URL" \
    && sed -i "s|%%FRONTEND_URL%%|${FRONTEND_URL}|g; s|%%KEYCLOAK_URL%%|${KEYCLOAK_URL}|g" src/environments/environment.production.ts \
    && npm run build

FROM nginx:1.27-alpine
COPY nginx.conf /etc/nginx/conf.d/default.conf
COPY --from=build /app/dist/healthcare-fhir-frontend/browser /usr/share/nginx/html
EXPOSE 80
