import { useSeason } from './SeasonContext';
import styles from './SeasonPicker.module.css';

export function SeasonPicker() {
  const { competitions, competition, seasons, season, selectCompetition, selectSeason } =
    useSeason();
  return (
    <div className={styles.picker}>
      <select
        aria-label="Competição"
        value={competition.id}
        onChange={(event) => selectCompetition(Number(event.target.value))}
      >
        {competitions.map(({ id, name, country, source }) => (
          <option key={id} value={id}>
            {name}
            {country && source !== 'DEMO' ? ` (${country})` : ''}
          </option>
        ))}
      </select>
      <select
        aria-label="Temporada"
        value={season.id}
        onChange={(event) => selectSeason(Number(event.target.value))}
      >
        {seasons.map(({ id, name }) => (
          <option key={id} value={id}>
            {name}
          </option>
        ))}
      </select>
    </div>
  );
}
