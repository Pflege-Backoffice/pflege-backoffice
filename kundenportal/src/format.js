// Verantwortlich: @irinalozovskaya
// Hauptautor: KI-generiert (Claude, Anthropic)

// Anzeige von Datum und Status.
const datum = new Intl.DateTimeFormat('de-DE', { dateStyle: 'medium' });
const datumZeit = new Intl.DateTimeFormat('de-DE', { dateStyle: 'medium', timeStyle: 'short' });

export const datumText = (iso) => (iso ? datum.format(new Date(iso)) : '–');
export const datumZeitText = (iso) => (iso ? datumZeit.format(new Date(iso)) : '–');

/** Farbe des Status-Etiketts: warnung (Kunde ist dran), erfolg, fehler oder neutral. */
export function zustandTon(zustand) {
  if (zustand === 'WARTET_AUF_KUNDE') return 'warnung';
  if (zustand === 'ERFOLGREICH_ABGESCHLOSSEN') return 'erfolg';
  if (zustand === 'ERFOLGLOS_ABGESCHLOSSEN' || zustand === 'ABGEBROCHEN') return 'fehler';
  return 'neutral';
}

const euro = new Intl.NumberFormat('de-DE', { style: 'currency', currency: 'EUR' });

/** Betrag in Cent als Euro-Text, z. B. 12450 -> 124,50 EUR. */
export const eurText = (cent) => (cent == null ? '–' : euro.format(Number(cent) / 100));
