import dayjs from 'dayjs/esm';

import { ISituationPro, NewSituationPro } from './situation-pro.model';

export const sampleWithRequiredData: ISituationPro = {
  id: 26861,
};

export const sampleWithPartialData: ISituationPro = {
  id: 1485,
  dateDebut: dayjs('2026-01-18'),
  dateFin: dayjs('2026-01-18'),
  code: 'table how',
  commentaire: 'incidentally',
  idDebiteur: 23021,
  userCreation: 'eulogise questioningly scuffle',
  userMaj: 'bah to',
  numMaj: 16552,
};

export const sampleWithFullData: ISituationPro = {
  id: 23629,
  dateDebut: dayjs('2026-01-18'),
  dateFin: dayjs('2026-01-19'),
  code: 'ultimately unfreeze sparkling',
  commentaire: 'kinase',
  idDebiteur: 16616,
  cdAgent: 'extent duh now',
  userCreation: 'canter untrue waver',
  timeCreation: '18:54:00',
  userMaj: 'consequently',
  timeMaj: '20:00:00',
  numMaj: 9076,
};

export const sampleWithNewData: NewSituationPro = {
  id: null,
};

Object.freeze(sampleWithNewData);
Object.freeze(sampleWithRequiredData);
Object.freeze(sampleWithPartialData);
Object.freeze(sampleWithFullData);
