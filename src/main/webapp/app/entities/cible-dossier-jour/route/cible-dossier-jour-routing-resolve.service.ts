import { HttpResponse } from '@angular/common/http';
import { inject } from '@angular/core';
import { ActivatedRouteSnapshot, Router } from '@angular/router';

import { EMPTY, Observable, of } from 'rxjs';
import { mergeMap } from 'rxjs/operators';

import { ICibleDossierJour } from '../cible-dossier-jour.model';
import { CibleDossierJourService } from '../service/cible-dossier-jour.service';

const cibleDossierJourResolve = (route: ActivatedRouteSnapshot): Observable<null | ICibleDossierJour> => {
  const id = route.params.id;
  if (id) {
    return inject(CibleDossierJourService)
      .find(id)
      .pipe(
        mergeMap((cibleDossierJour: HttpResponse<ICibleDossierJour>) => {
          if (cibleDossierJour.body) {
            return of(cibleDossierJour.body);
          }
          inject(Router).navigate(['404']);
          return EMPTY;
        }),
      );
  }
  return of(null);
};

export default cibleDossierJourResolve;
