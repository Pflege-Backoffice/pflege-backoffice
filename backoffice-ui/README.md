## Voraussetzungen

- Backend (Quarkus) läuft und ist erreichbar. Port und Adresse stehen in `vite.config.js`
  (lokale Entwicklung, `server.proxy`) und in `nginx.conf` (Docker, `proxy_pass`).
- Für lokale Entwicklung: Node.js 20 oder neuer
- Für Docker: Docker Desktop

## Lokal starten

```
cd backoffice-ui
npm install
npm run dev
```

Vite gibt die Adresse der Oberfläche in der Konsole aus. Aufrufe an `/api` leitet Vite an das Backend
weiter (Ziel in `vite.config.js`), CORS ist nicht nötig.

## Mit Docker starten

Im Projektstamm (dort, wo `docker-compose.yml` liegt):

```
docker compose --profile backoffice up -d --build
```

Der Port der Oberfläche steht in `.env` (`BACKOFFICE_UI_PORT`; ohne Eintrag gilt der Standard aus
`docker-compose.yml`). nginx liefert die Anwendung aus und leitet `/api` an das Backend auf dem Rechner
(`host.docker.internal`, Port siehe `nginx.conf`) weiter. Nach Änderungen am Code den Befehl mit `--build`
wiederholen. Beenden: `docker compose --profile backoffice down`.

## Fehlersuche

- **502 Bad Gateway im Docker-Betrieb**: Backend läuft nicht oder lauscht nur auf localhost.
  Dann in `application.properties` `%dev.quarkus.http.host=0.0.0.0` setzen.
- **Leere Liste, Meldung „Server nicht erreichbar“**: Backend starten und prüfen, dass der Port in
  `vite.config.js` bzw. `nginx.conf` zum Backend passt.
- **Fehler bei `npm install` wegen esbuild**: `npm install-scripts approve esbuild`.