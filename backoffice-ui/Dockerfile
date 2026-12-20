# Verantwortlich: @irinalozovskaya
# Hauptautor: KI-generiert (Claude, Anthropic)
#
# Backoffice-UI: Stufe 1 baut die React-Anwendung, Stufe 2 liefert sie mit nginx aus.

FROM node:20-alpine AS bau
WORKDIR /app
COPY package.json package-lock.json* ./
RUN npm install
COPY . .
RUN npm run build

FROM nginx:1.27-alpine
COPY nginx.conf /etc/nginx/conf.d/default.conf
COPY --from=bau /app/dist /usr/share/nginx/html
