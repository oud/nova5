import { Routes } from '@angular/router';

const routes: Routes = [
  {
    path: 'authority',
    data: { pageTitle: 'nova5App.adminAuthority.home.title' },
    loadChildren: () => import('./admin/authority/authority.routes'),
  },
  {
    path: 'dossier',
    data: { pageTitle: 'nova5App.dossier.home.title' },
    loadChildren: () => import('./dossier/dossier.routes'),
  },
  {
    path: 'echeancier',
    data: { pageTitle: 'nova5App.echeancier.home.title' },
    loadChildren: () => import('./echeancier/echeancier.routes'),
  },
  {
    path: 'echeancier-mois',
    data: { pageTitle: 'nova5App.echeancierMois.home.title' },
    loadChildren: () => import('./echeancier-mois/echeancier-mois.routes'),
  },
  {
    path: 'echeancier-mois-creance',
    data: { pageTitle: 'nova5App.echeancierMoisCreance.home.title' },
    loadChildren: () => import('./echeancier-mois-creance/echeancier-mois-creance.routes'),
  },
  {
    path: 'echeancier-mois-statut-histo',
    data: { pageTitle: 'nova5App.echeancierMoisStatutHisto.home.title' },
    loadChildren: () => import('./echeancier-mois-statut-histo/echeancier-mois-statut-histo.routes'),
  },
  {
    path: 'etat-dette-creance',
    data: { pageTitle: 'nova5App.etatDetteCreance.home.title' },
    loadChildren: () => import('./etat-dette-creance/etat-dette-creance.routes'),
  },
  {
    path: 'etat-dette-mois',
    data: { pageTitle: 'nova5App.etatDetteMois.home.title' },
    loadChildren: () => import('./etat-dette-mois/etat-dette-mois.routes'),
  },
  {
    path: 'personne',
    data: { pageTitle: 'nova5App.personne.home.title' },
    loadChildren: () => import('./personne/personne.routes'),
  },
  {
    path: 'beneficiaire',
    data: { pageTitle: 'nova5App.beneficiaire.home.title' },
    loadChildren: () => import('./beneficiaire/beneficiaire.routes'),
  },
  {
    path: 'historique-action',
    data: { pageTitle: 'nova5App.historiqueAction.home.title' },
    loadChildren: () => import('./historique-action/historique-action.routes'),
  },
  {
    path: 'mode-paiement',
    data: { pageTitle: 'nova5App.modePaiement.home.title' },
    loadChildren: () => import('./mode-paiement/mode-paiement.routes'),
  },
  {
    path: 'procedure',
    data: { pageTitle: 'nova5App.procedure.home.title' },
    loadChildren: () => import('./procedure/procedure.routes'),
  },
  {
    path: 'penalite',
    data: { pageTitle: 'nova5App.penalite.home.title' },
    loadChildren: () => import('./penalite/penalite.routes'),
  },
  {
    path: 'titre-executoire',
    data: { pageTitle: 'nova5App.titreExecutoire.home.title' },
    loadChildren: () => import('./titre-executoire/titre-executoire.routes'),
  },
  {
    path: 'verification',
    data: { pageTitle: 'nova5App.verification.home.title' },
    loadChildren: () => import('./verification/verification.routes'),
  },
  {
    path: 'statut-dossier',
    data: { pageTitle: 'nova5App.statutDossier.home.title' },
    loadChildren: () => import('./statut-dossier/statut-dossier.routes'),
  },
  {
    path: 'statut-procedure',
    data: { pageTitle: 'nova5App.statutProcedure.home.title' },
    loadChildren: () => import('./statut-procedure/statut-procedure.routes'),
  },
  {
    path: 'demarche',
    data: { pageTitle: 'nova5App.demarche.home.title' },
    loadChildren: () => import('./demarche/demarche.routes'),
  },
  {
    path: 'situation-pro',
    data: { pageTitle: 'nova5App.situationPro.home.title' },
    loadChildren: () => import('./situation-pro/situation-pro.routes'),
  },
  {
    path: 'etude-solvabilite',
    data: { pageTitle: 'nova5App.etudeSolvabilite.home.title' },
    loadChildren: () => import('./etude-solvabilite/etude-solvabilite.routes'),
  },
  {
    path: 'mois-solvabilite',
    data: { pageTitle: 'nova5App.moisSolvabilite.home.title' },
    loadChildren: () => import('./mois-solvabilite/mois-solvabilite.routes'),
  },
  {
    path: 'infos-bancaires-histo',
    data: { pageTitle: 'nova5App.infosBancairesHisto.home.title' },
    loadChildren: () => import('./infos-bancaires-histo/infos-bancaires-histo.routes'),
  },
  {
    path: 'cible-dossier-jour',
    data: { pageTitle: 'nova5App.cibleDossierJour.home.title' },
    loadChildren: () => import('./cible-dossier-jour/cible-dossier-jour.routes'),
  },
  /* jhipster-needle-add-entity-route - JHipster will add entity modules routes here */
];

export default routes;
