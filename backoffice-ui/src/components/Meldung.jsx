// Verantwortlich: @irinalozovskaya
// Hauptautor: KI-generiert (Claude, Anthropic)

/** Hinweis- oder Fehlerkasten. art: erfolg | fehler */
export default function Meldung({ art, titel, text }) {
  return (
    <div className={'meldung meldung--' + art} role={art === 'fehler' ? 'alert' : 'status'}>
      <strong>{titel}</strong>
      {text && <span>{text}</span>}
    </div>
  );
}
