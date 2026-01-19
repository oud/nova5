import { HttpResponse } from '@angular/common/http';
import { inject } from '@angular/core';
import { ActivatedRouteSnapshot, Router } from '@angular/router';

import { EMPTY, Observable, of } from 'rxjs';
import { mergeMap } from 'rxjs/operators';

import { StatutDossierService } from '../service/statut-dossier.service';
import { IStatutDossier } from '../statut-dossier.model';

const statutDossierResolve = (route: ActivatedRouteSnapshot): Observable<null | IStatutDossier> => {
  const id = route.params.id;
  if (id) {
    return inject(StatutDossierService)
      .find(id)
      .pipe(
        mergeMap((statutDossier: HttpResponse<IStatutDossier>) => {
          if (statutDossier.body) {
            return of(statutDossier.body);
          }
          inject(Router).navigate(['404']);
          return EMPTY;
        }),
      );
  }
  return of(null);
};

export default statutDossierResolve;
