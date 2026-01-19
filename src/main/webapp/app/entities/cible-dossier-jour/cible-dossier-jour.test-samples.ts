import { ICibleDossierJour, NewCibleDossierJour } from './cible-dossier-jour.model';

export const sampleWithRequiredData: ICibleDossierJour = {
  id: 19424,
};

export const sampleWithPartialData: ICibleDossierJour = {
  id: 22157,
  majDate: '06:01:00',
  numMaj: 13851,
};

export const sampleWithFullData: ICibleDossierJour = {
  id: 25574,
  code: 'CORREC_VENTIL',
  userMaj: 'underachieve orient',
  majDate: '06:53:00',
  numMaj: 31896,
};

export const sampleWithNewData: NewCibleDossierJour = {
  id: null,
};

Object.freeze(sampleWithNewData);
Object.freeze(sampleWithRequiredData);
Object.freeze(sampleWithPartialData);
Object.freeze(sampleWithFullData);
