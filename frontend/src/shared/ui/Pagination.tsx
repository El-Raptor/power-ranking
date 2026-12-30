import { formatInteger } from '@/shared/lib/format';
import { Button } from './Button';
import styles from './Pagination.module.css';

interface PaginationProps {
  page: number;
  totalPages: number;
  totalItems: number;
  onChange: (page: number) => void;
}

export function Pagination({ page, totalPages, totalItems, onChange }: PaginationProps) {
  return (
    <nav className={styles.pagination} aria-label="Paginação">
      <span className={styles.summary}>
        Página {page + 1} de {Math.max(totalPages, 1)}, {formatInteger(totalItems)} no total
      </span>
      <Button disabled={page === 0} onClick={() => onChange(page - 1)}>
        Anterior
      </Button>
      <Button disabled={page + 1 >= totalPages} onClick={() => onChange(page + 1)}>
        Próxima
      </Button>
    </nav>
  );
}
