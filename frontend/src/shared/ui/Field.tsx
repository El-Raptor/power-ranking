import type { ReactNode } from 'react';
import styles from './Field.module.css';

/** Rótulo e controle de formulário. O estilo do controle é aplicado aqui. */
export function Field({ label, children }: { label: string; children: ReactNode }) {
  return (
    <label className={styles.field}>
      <span>{label}</span>
      {children}
    </label>
  );
}
