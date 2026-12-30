import { NavLink, Outlet, ScrollRestoration } from 'react-router';
import { SeasonPicker } from '@/features/season/SeasonPicker';
import { SeasonProvider } from '@/features/season/SeasonProvider';
import { useSeason } from '@/features/season/SeasonContext';
import styles from './Layout.module.css';

const NAVIGATION = [
  { to: '/', label: 'Painel' },
  { to: '/jogadores', label: 'Jogadores' },
  { to: '/times', label: 'Times' },
  { to: '/comparar', label: 'Comparar' },
  { to: '/formula', label: 'Fórmula' },
];

export function Layout() {
  return (
    <SeasonProvider>
      <a className={styles.skip} href="#conteudo">
        Ir para o conteúdo
      </a>
      <header className={styles.header}>
        <div className={styles.bar}>
          <NavLink to="/" className={styles.brand}>
            Power Ranking
          </NavLink>
          <nav className={styles.navigation} aria-label="Principal">
            {NAVIGATION.map(({ to, label }) => (
              <NavLink key={to} to={to} end={to === '/'}>
                {label}
              </NavLink>
            ))}
          </nav>
          <SeasonPicker />
        </div>
      </header>
      <DemoNotice />
      <main id="conteudo" className={styles.main}>
        <Outlet />
      </main>
      <ScrollRestoration />
    </SeasonProvider>
  );
}

function DemoNotice() {
  const { competition } = useSeason();
  return competition.source === 'DEMO' ? (
    <p className={styles.notice}>
      Você está vendo dados de demonstração. Jogadores, times e números são fictícios.
    </p>
  ) : null;
}
