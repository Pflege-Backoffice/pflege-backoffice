// Verantwortlich: @irinalozovskaya
// Hauptautor: KI-generiert (Claude, Anthropic)
import { de } from '../i18n/de.js';
import { zustandTon } from '../format.js';

/** Kleines farbiges Etikett mit dem Zustand eines Vorgangs. */
export default function StatusEtikett({ zustand }) {
  return (
    <span className={'etikett etikett--' + zustandTon(zustand)}>{de.zustand[zustand] ?? zustand}</span>
  );
}
