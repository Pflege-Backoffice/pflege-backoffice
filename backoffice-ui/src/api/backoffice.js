// Verantwortlich: @irinalozovskaya
// Hauptautor: KI-generiert (Claude, Anthropic)
import { aufrufen } from './http.js';

// Aufrufe des Backoffice-Teils des Backends (Team 1).
const BASIS = '/api/v1/team1/backoffice';
const JSON_KOPF = { 'Content-Type': 'application/json' };

export const aufgabenLaden = async () => (await aufrufen(`${BASIS}/aufgaben`)).json();

export const aufgabeLaden = async (id) => (await aufrufen(`${BASIS}/aufgaben/${encodeURIComponent(id)}`)).json();

export async function aufgabeUebernehmen(id, bearbeiter) {
  await aufrufen(`${BASIS}/aufgaben/${encodeURIComponent(id)}/uebernahme`, {
    method: 'POST',
    headers: JSON_KOPF,
    body: JSON.stringify({ bearbeiter }),
  });
}

export async function aufgabeFreigeben(id) {
  await aufrufen(`${BASIS}/aufgaben/${encodeURIComponent(id)}/freigabe`, { method: 'POST' });
}

export async function aufgabeAbschliessen(id, werte) {
  await aufrufen(`${BASIS}/aufgaben/${encodeURIComponent(id)}/abschluss`, {
    method: 'POST',
    headers: JSON_KOPF,
    body: JSON.stringify({ werte }),
  });
}

export const vorgaengeLaden = async () => (await aufrufen(`${BASIS}/vorgaenge`)).json();

export const vorgangLaden = async (id) => (await aufrufen(`${BASIS}/vorgaenge/${encodeURIComponent(id)}`)).json();

/** Adresse der PDF-Datei eines Dokuments (fuer die Anzeige im Browser). */
export const dokumentDateiUrl = (id) => `${BASIS}/dokumente/${encodeURIComponent(id)}/datei`;
