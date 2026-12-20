# Kundenportal

Verantwortlich: @irinalozovskaya

React + Vite. Funktionen: Dokument (PDF) hochladen, Vorgaenge ansehen, Nachweis nachreichen oder melden, dass er nicht vorhanden ist.

## Starten

Voraussetzung: Node.js 18 oder neuer, das Backend laeuft auf `http://localhost:8095`.

```
cd kundenportal
npm install
npm run dev
```

Dann `http://localhost:5173` oeffnen. Vite leitet `/api` an `http://localhost:8095` weiter (siehe `vite.config.js`).

## Aufbau

- `src/config.js`: Pflegehaushalt des Kunden (fest `PH-0001`), Dateigroesse
- `src/api/dokumente.js`: Aufruf `POST /api/v1/team1/dokumente/upload`
- `src/api/vorgaenge.js`: `GET /portal/vorgaenge`, `GET /portal/vorgaenge/{id}`, `POST /unterlagen-nicht-vorhanden`
- `src/api/http.js`: gemeinsame Fehlerbehandlung
- `src/views/VorgaengeView.jsx`: Uebersicht "Meine Vorgaenge" (`/`)
- `src/views/VorgangView.jsx`: ein Vorgang mit Dokumenten und Nachweis-Bitte (`/vorgaenge/:id`)
- `src/views/UploadView.jsx`: Bildschirm "Dokument hochladen" (`/upload`, mit `?vorgang=VG-T1-0001` fuer einen Nachweis)
- `src/components/UploadFeld.jsx`: Ablagefeld (Drag and Drop, Dateiauswahl)
- `src/i18n/de.js`: alle Texte

## Mit Docker

Aus dem Hauptordner des Projekts (dort liegt `docker-compose.yml`):

```
docker compose --profile portal up -d --build
```

Dann `http://localhost:8092` oeffnen. Das Backend (Quarkus) muss auf dem Rechner auf Port 8095 laufen;
nginx im Container leitet `/api` dorthin weiter (`nginx.conf`).
Stoppen: `docker compose --profile portal down`.
