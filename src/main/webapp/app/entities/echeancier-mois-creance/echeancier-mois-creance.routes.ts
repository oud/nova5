import { Routes } from '@angular/router';

import { ASC } from 'app/config/navigation.constants';
import { UserRouteAccessService } from 'app/core/auth/user-route-access.service';

import EcheancierMoisCreanceResolve from './route/echeancier-mois-creance-routing-resolve.service';

const echeancierMoisCreanceRoute: Routes = [
  {
    path: '',
    loadComponent: () => import('./list/echeancier-mois-creance').then(m => m.EcheancierMoisCreance),
    data: {
      defaultSort: `id,${ASC}`,
    },
    canActivate: [UserRouteAccessService],
  },
  {
    path: ':id/view',
    loadComponent: () => import('./detail/echeancier-mois-creance-detail').then(m => m.EcheancierMoisCreanceDetail),
    resolve: {
      echeancierMoisCreance: EcheancierMoisCreanceResolve,
    },
    canActivate: [UserRouteAccessService],
  },
  {
    path: 'new',
    loadComponent: () => import('./update/echeancier-mois-creance-update').then(m => m.EcheancierMoisCreanceUpdate),
    resolve: {
      echeancierMoisCreance: EcheancierMoisCreanceResolve,
    },
    canActivate: [UserRouteAccessService],
  },
  {
    path: ':id/edit',
    loadComponent: () => import('./update/echeancier-mois-creance-update').then(m => m.EcheancierMoisCreanceUpdate),
    resolve: {
      echeancierMoisCreance: EcheancierMoisCreanceResolve,
    },
    canActivate: [UserRouteAccessService],
  },
];

export default echeancierMoisCreanceRoute;
