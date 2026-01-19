import { HttpResponse } from '@angular/common/http';
import { inject } from '@angular/core';
import { ActivatedRouteSnapshot, Router } from '@angular/router';

import { EMPTY, Observable, of } from 'rxjs';
import { mergeMap } from 'rxjs/operators';

import { IEcheancier } from '../echeancier.model';
import { EcheancierService } from '../service/echeancier.service';

const echeancierResolve = (route: ActivatedRouteSnapshot): Observable<null | IEcheancier> => {
  const id = route.params.id;
  if (id) {
    return inject(EcheancierService)
      .find(id)
      .pipe(
        mergeMap((echeancier: HttpResponse<IEcheancier>) => {
          if (echeancier.body) {
            return of(echeancier.body);
          }
          inject(Router).navigate(['404']);
          return EMPTY;
        }),
      );
  }
  return of(null);
};

export default echeancierResolve;
