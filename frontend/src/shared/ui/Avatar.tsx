import { useState } from 'react';
import { cx } from '@/shared/lib/cx';
import { mediaUrl } from '@/shared/lib/mediaUrl';
import styles from './Avatar.module.css';

interface AvatarProps {
  name: string;
  imageUrl: string | null;
  size?: 'inline' | 'small' | 'large';
  /** Escudos aparecem inteiros; fotos preenchem o círculo. */
  shape?: 'photo' | 'crest';
}

function initialsOf(name: string): string {
  const words = name.split(/\s+/).filter(Boolean);
  return (
    (words[0]?.[0] ?? '') + (words.length > 1 ? (words.at(-1)?.[0] ?? '') : '')
  ).toUpperCase();
}

/** Decorativo: o nome sempre aparece ao lado. As iniciais ficam até a imagem carregar, se carregar. */
export function Avatar({ name, imageUrl, size = 'small', shape = 'photo' }: AvatarProps) {
  const source = mediaUrl(imageUrl);
  const [loadedUrl, setLoadedUrl] = useState<string | null>(null);
  const loaded = source !== null && loadedUrl === source;

  return (
    <span
      className={cx(styles.avatar, styles[size], !loaded && styles.initials)}
      aria-hidden="true"
    >
      {!loaded && initialsOf(name)}
      {source && (
        <img
          className={cx(styles.image, styles[shape], !loaded && styles.pending)}
          src={source}
          alt=""
          loading="lazy"
          onLoad={() => setLoadedUrl(source)}
        />
      )}
    </span>
  );
}
