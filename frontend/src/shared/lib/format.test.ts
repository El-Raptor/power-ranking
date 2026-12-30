import { describe, expect, it } from 'vitest';
import { ageFrom, formatPercent, formatRating } from './format';

describe('format', () => {
  it('usa a convenção numérica brasileira', () => {
    expect(formatRating(71.25)).toBe('71,3');
    expect(formatPercent(0.4)).toBe('40%');
  });

  it('só soma um ano à idade depois do aniversário', () => {
    expect(ageFrom('2000-06-15', new Date(2024, 5, 14))).toBe(23);
    expect(ageFrom('2000-06-15', new Date(2024, 5, 15))).toBe(24);
  });
});
