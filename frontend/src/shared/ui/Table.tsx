import type { ReactNode } from 'react';
import styles from './Table.module.css';

/**
 * Tabela com rolagem própria, para nunca alargar a página. Células com `data-numeric` alinham à
 * direita, e as com `data-secondary` somem em telas pequenas.
 */
export function Table({ caption, children }: { caption: string; children: ReactNode }) {
  return (
    <div className={styles.scroll}>
      <table className={styles.table}>
        <caption className="visually-hidden">{caption}</caption>
        {children}
      </table>
    </div>
  );
}
