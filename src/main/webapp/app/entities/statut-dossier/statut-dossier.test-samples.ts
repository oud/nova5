import { IStatutDossier, NewStatutDossier } from './statut-dossier.model';

export const sampleWithRequiredData: IStatutDossier = {
  id: 18965,
};

export const sampleWithPartialData: IStatutDossier = {
  id: 14761,
  codeStatut: 'SOMMEIL',
  motif: 'FDS_INSAISIS',
  cdAgent: 'yowza',
  userCreation: 'consequently yowza',
};

export const sampleWithFullData: IStatutDossier = {
  id: 21210,
  dateDebut: '04:51:00',
  dateFin: '16:00:00',
  codeStatut: 'CLO',
  motif: 'DETTE_SOLDEE',
  cdAgent: 'casement another',
  userCreation: 'violently limply deserted',
  timeCreation: '09:53:00',
  userMaj: 'coil',
  timeMaj: '16:42:00',
  numMaj: 2067,
};

export const sampleWithNewData: NewStatutDossier = {
  id: null,
};

Object.freeze(sampleWithNewData);
Object.freeze(sampleWithRequiredData);
Object.freeze(sampleWithPartialData);
Object.freeze(sampleWithFullData);
