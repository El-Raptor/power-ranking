import { useCallback, useEffect, useRef } from 'react';

/** Adia a chamada até que o valor pare de mudar por `delay` milissegundos. */
export function useDebouncedCallback<T>(callback: (value: T) => void, delay = 300) {
  const latest = useRef(callback);
  const timer = useRef<ReturnType<typeof setTimeout>>(undefined);

  useEffect(() => {
    latest.current = callback;
  });
  useEffect(() => () => clearTimeout(timer.current), []);

  return useCallback(
    (value: T) => {
      clearTimeout(timer.current);
      timer.current = setTimeout(() => latest.current(value), delay);
    },
    [delay],
  );
}
