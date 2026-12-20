// Verantwortlich: @irinalozovskaya
// Hauptautor: KI-generiert (Claude, Anthropic)

// Anzeige von Datum, Betrag und Status.
const datum = new Intl.DateTimeFormat('de-DE', { dateStyle: 'medium' });
const datumZeit = new Intl.DateTimeFormat('de-DE', { dateStyle: 'medium', timeStyle: 'short' });
const euro = new Intl.NumberFormat('de-DE', { style: 'currency', currency: 'EUR' });

export const datumText = (iso) => (iso ? datum.format(new Date(iso)) : '–');
export const datumZeitText = (iso) => (iso ? datumZeit.format(new Date(iso)) : '–');
export const eurText = (cent) => (cent == null || cent === '' ? '–' : euro.format(Number(cent) / 100));

/** Farbe des Status-Etiketts: warnung (wartet), erfolg, fehler oder neutral. */
export function zustandTon(zustand) {
  if (zustand === 'WARTET_AUF_KUNDE' || zustand === 'WARTET_AUF_GEGENSTELLE') return 'warnung';
  if (zustand === 'KLAERUNG_ERFORDERLICH') return 'fehler';
  if (zustand === 'ERFOLGREICH_ABGESCHLOSSEN') return 'erfolg';
  if (zustand === 'ERFOLGLOS_ABGESCHLOSSEN' || zustand === 'ABGEBROCHEN') return 'fehler';
  return 'neutral';
}
