import dayjs from 'dayjs/esm';

import { IEcheancier } from 'app/entities/echeancier/echeancier.model';
import { StatutEcheancierMois } from 'app/entities/enumerations/statut-echeancier-mois.model';

export interface IEcheancierMois {
  id: number;
  mois?: dayjs.Dayjs | null;
  creancesVisiblesRecouvrees?: boolean | null;
  cdStatutActuel?: keyof typeof StatutEcheancierMois | null;
  userMaj?: string | null;
  timeMaj?: string | null;
  numMaj?: number | null;
  echeancier?: Pick<IEcheancier, 'id'> | null;
}

export type NewEcheancierMois = Omit<IEcheancierMois, 'id'> & { id: null };
