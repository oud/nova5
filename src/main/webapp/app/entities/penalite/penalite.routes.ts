import { Routes } from '@angular/router';

import { ASC } from 'app/config/navigation.constants';
import { UserRouteAccessService } from 'app/core/auth/user-route-access.service';

import PenaliteResolve from './route/penalite-routing-resolve.service';

const penaliteRoute: Routes = [
  {
    path: '',
    loadComponent: () => import('./list/penalite').then(m => m.Penalite),
    data: {
      defaultSort: `id,${ASC}`,
    },
    canActivate: [UserRouteAccessService],
  },
  {
    path: ':id/view',
    loadComponent: () => import('./detail/penalite-detail').then(m => m.PenaliteDetail),
    resolve: {
      penalite: PenaliteResolve,
    },
    canActivate: [UserRouteAccessService],
  },
  {
    path: 'new',
    loadComponent: () => import('./update/penalite-update').then(m => m.PenaliteUpdate),
    resolve: {
      penalite: PenaliteResolve,
    },
    canActivate: [UserRouteAccessService],
  },
  {
    path: ':id/edit',
    loadComponent: () => import('./update/penalite-update').then(m => m.PenaliteUpdate),
    resolve: {
      penalite: PenaliteResolve,
    },
    canActivate: [UserRouteAccessService],
  },
];

export default penaliteRoute;
