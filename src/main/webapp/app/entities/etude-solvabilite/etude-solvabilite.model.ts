import { IDossier } from 'app/entities/dossier/dossier.model';

export interface IEtudeSolvabilite {
  id: number;
  userCreation?: string | null;
  timeCreation?: string | null;
  dossier?: Pick<IDossier, 'id'> | null;
}

export type NewEtudeSolvabilite = Omit<IEtudeSolvabilite, 'id'> & { id: null };
