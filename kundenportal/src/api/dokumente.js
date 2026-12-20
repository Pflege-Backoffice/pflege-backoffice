// Verantwortlich: @irinalozovskaya
// Hauptautor: KI-generiert (Claude, Anthropic)
import { aufrufen } from './http.js';

const UPLOAD_URL = '/api/v1/team1/dokumente/upload';

/**
 * Schickt ein PDF an das Backend (POST /api/v1/team1/dokumente/upload, multipart/form-data).
 * bezugVorgangId ist optional: gesetzt, wenn das Dokument zu einem Vorgang gehoert (z. B. ein Nachweis).
 * Erfolg: { ereignisId, dokumentId }. Fehler: wirft Error mit einer lesbaren Meldung.
 */
export async function dokumentHochladen(datei, pflegehaushaltId, bezugVorgangId) {
  const formular = new FormData();
  formular.append('datei', datei);
  formular.append('pflegehaushaltId', pflegehaushaltId);
  if (bezugVorgangId) {
    formular.append('bezugVorgangId', bezugVorgangId);
  }
  const antwort = await aufrufen(UPLOAD_URL, { method: 'POST', body: formular });
  return antwort.json();
}
