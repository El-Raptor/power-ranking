export type Position = 'GOALKEEPER' | 'DEFENDER' | 'MIDFIELDER' | 'FORWARD';

export interface Page<T> {
  items: T[];
  page: number;
  size: number;
  totalItems: number;
  totalPages: number;
}

export interface Team {
  id: number;
  name: string;
  country: string | null;
  logoUrl: string | null;
}

export interface Player {
  id: number;
  name: string;
  position: Position | null;
  birthDate: string | null;
  heightCm: number | null;
  country: string | null;
  photoUrl: string | null;
}
