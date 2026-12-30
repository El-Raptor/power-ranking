import type { ReactNode } from 'react';
import { Button } from './Button';
import styles from './Feedback.module.css';

export function Loading({ label = 'Carregando…' }: { label?: string }) {
  return (
    <p className={styles.message} role="status">
      {label}
    </p>
  );
}

export function EmptyState({ title, children }: { title: string; children?: ReactNode }) {
  return (
    <div className={styles.message}>
      <p className={styles.title}>{title}</p>
      {children}
    </div>
  );
}

export function ErrorState({ error, onRetry }: { error: Error; onRetry?: () => void }) {
  return (
    <div className={styles.message} role="alert">
      <p className={styles.title}>Não foi possível carregar os dados</p>
      <p>{error.message}</p>
      {onRetry && (
        <Button className={styles.retry} onClick={onRetry}>
          Tentar de novo
        </Button>
      )}
    </div>
  );
}
