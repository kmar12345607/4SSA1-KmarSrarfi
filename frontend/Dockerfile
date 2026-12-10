# Étape 1 : construire l'application Angular
FROM node:24-alpine AS build
WORKDIR /app
COPY package*.json ./
RUN npm ci
COPY . .
# Les services appellent http://localhost:8080 : on passe par /api (proxy nginx vers le backend)
RUN sed -i "s#http://localhost:8080#/api#g" src/app/services/*.ts
RUN npm run build

# Étape 2 : servir les fichiers avec nginx
FROM nginx:alpine
COPY nginx.conf /etc/nginx/conf.d/default.conf
COPY --from=build /app/dist/frontend/browser /usr/share/nginx/html
EXPOSE 80