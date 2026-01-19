import { IHistoriqueAction, NewHistoriqueAction } from './historique-action.model';

export const sampleWithRequiredData: IHistoriqueAction = {
  id: 829,
};

export const sampleWithPartialData: IHistoriqueAction = {
  id: 25980,
  codeOrga: 'huff beside',
  libelle: 'off hmph absent',
  detail: 'yuck ha',
  valeurAv: 'daintily elementary loyally',
  valeurAp: 'spice redress naturally',
  userCreation: 'unnaturally but',
  timeCreation: '08:15:00',
};

export const sampleWithFullData: IHistoriqueAction = {
  id: 1268,
  codeOrga: 'inconsequential',
  libelle: 'unimportant',
  detail: 'pish outrun intellect',
  valeurAv: 'onto',
  valeurAp: 'drat',
  date: '21:04:00',
  origine: 'IF',
  cdAgent: 'as',
  userCreation: 'inwardly keel',
  timeCreation: '14:38:00',
  userMaj: 'wherever speedy',
  timeMaj: '02:35:00',
  numMaj: 17646,
};

export const sampleWithNewData: NewHistoriqueAction = {
  id: null,
};

Object.freeze(sampleWithNewData);
Object.freeze(sampleWithRequiredData);
Object.freeze(sampleWithPartialData);
Object.freeze(sampleWithFullData);
