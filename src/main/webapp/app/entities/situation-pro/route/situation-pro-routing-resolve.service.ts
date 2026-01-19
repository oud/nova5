import { HttpResponse } from '@angular/common/http';
import { inject } from '@angular/core';
import { ActivatedRouteSnapshot, Router } from '@angular/router';

import { EMPTY, Observable, of } from 'rxjs';
import { mergeMap } from 'rxjs/operators';

import { SituationProService } from '../service/situation-pro.service';
import { ISituationPro } from '../situation-pro.model';

const situationProResolve = (route: ActivatedRouteSnapshot): Observable<null | ISituationPro> => {
  const id = route.params.id;
  if (id) {
    return inject(SituationProService)
      .find(id)
      .pipe(
        mergeMap((situationPro: HttpResponse<ISituationPro>) => {
          if (situationPro.body) {
            return of(situationPro.body);
          }
          inject(Router).navigate(['404']);
          return EMPTY;
        }),
      );
  }
  return of(null);
};

export default situationProResolve;
