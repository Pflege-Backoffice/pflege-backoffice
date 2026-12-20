// Verantwortlich: @irinalozovskaya
// Hauptautor: KI-generiert (Claude, Anthropic)
import { aufrufen } from './http.js';

const BASIS = '/api/v1/team1';

/** GET /portal/vorgaenge: alle Vorgaenge des Haushalts, neueste zuerst. */
export async function vorgaengeLaden(pflegehaushaltId) {
  const antwort = await aufrufen(
    `${BASIS}/portal/vorgaenge?pflegehaushaltId=${encodeURIComponent(pflegehaushaltId)}`
  );
  return antwort.json();
}

/** GET /portal/vorgaenge/{id}: ein Vorgang mit Dokumenten und offenem Nachweis. */
export async function vorgangLaden(pflegehaushaltId, vorgangId) {
  const antwort = await aufrufen(
    `${BASIS}/portal/vorgaenge/${encodeURIComponent(vorgangId)}?pflegehaushaltId=${encodeURIComponent(pflegehaushaltId)}`
  );
  return antwort.json();
}

/**
 * POST /unterlagen-nicht-vorhanden: der Kunde meldet, dass er die angeforderten Unterlagen nicht hat.
 * Das Backend legt das Ereignis in die Queue (202); der Vorgang aendert sich erst kurz danach.
 */
export async function unterlagenNichtVorhanden(pflegehaushaltId, vorgangId, grund) {
  const ereignis = {
    ereignisId: 'ER-' + crypto.randomUUID(),
    ereignistyp: 'UNTERLAGEN_NICHT_VORHANDEN',
    zeitpunkt: new Date().toISOString(),
    quelle: 'kundenportal',
    pflegehaushaltId,
    schemaVersion: '1.0',
    nutzdaten: { bezugVorgangId: vorgangId, grund: grund || null },
  };
  await aufrufen(`${BASIS}/unterlagen-nicht-vorhanden`, {
    method: 'POST',
    headers: { 'Content-Type': 'application/json' },
    body: JSON.stringify(ereignis),
  });
}
