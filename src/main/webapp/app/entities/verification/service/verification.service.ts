import { HttpClient, HttpResponse } from '@angular/common/http';
import { Injectable, inject } from '@angular/core';

import dayjs from 'dayjs/esm';
import { Observable, asapScheduler, map, scheduled } from 'rxjs';
import { catchError } from 'rxjs/operators';

import { DATE_FORMAT } from 'app/config/input.constants';
import { ApplicationConfigService } from 'app/core/config/application-config.service';
import { createRequestOption } from 'app/core/request/request-util';
import { SearchWithPagination } from 'app/core/request/request.model';
import { isPresent } from 'app/core/util/operators';
import { IVerification, NewVerification } from '../verification.model';

export type PartialUpdateVerification = Partial<IVerification> & Pick<IVerification, 'id'>;

type RestOf<T extends IVerification | NewVerification> = Omit<T, 'dateVerif' | 'dateEligible'> & {
  dateVerif?: string | null;
  dateEligible?: string | null;
};

export type RestVerification = RestOf<IVerification>;

export type NewRestVerification = RestOf<NewVerification>;

export type PartialUpdateRestVerification = RestOf<PartialUpdateVerification>;

export type EntityResponseType = HttpResponse<IVerification>;
export type EntityArrayResponseType = HttpResponse<IVerification[]>;

@Injectable({ providedIn: 'root' })
export class VerificationService {
  protected readonly http = inject(HttpClient);
  protected readonly applicationConfigService = inject(ApplicationConfigService);

  protected resourceUrl = this.applicationConfigService.getEndpointFor('api/verifications');
  protected resourceSearchUrl = this.applicationConfigService.getEndpointFor('api/verifications/_search');

  create(verification: NewVerification): Observable<EntityResponseType> {
    const copy = this.convertDateFromClient(verification);
    return this.http
      .post<RestVerification>(this.resourceUrl, copy, { observe: 'response' })
      .pipe(map(res => this.convertResponseFromServer(res)));
  }

  update(verification: IVerification): Observable<EntityResponseType> {
    const copy = this.convertDateFromClient(verification);
    return this.http
      .put<RestVerification>(`${this.resourceUrl}/${encodeURIComponent(this.getVerificationIdentifier(verification))}`, copy, {
        observe: 'response',
      })
      .pipe(map(res => this.convertResponseFromServer(res)));
  }

  partialUpdate(verification: PartialUpdateVerification): Observable<EntityResponseType> {
    const copy = this.convertDateFromClient(verification);
    return this.http
      .patch<RestVerification>(`${this.resourceUrl}/${encodeURIComponent(this.getVerificationIdentifier(verification))}`, copy, {
        observe: 'response',
      })
      .pipe(map(res => this.convertResponseFromServer(res)));
  }

  find(id: number): Observable<EntityResponseType> {
    return this.http
      .get<RestVerification>(`${this.resourceUrl}/${encodeURIComponent(id)}`, { observe: 'response' })
      .pipe(map(res => this.convertResponseFromServer(res)));
  }

  query(req?: any): Observable<EntityArrayResponseType> {
    const options = createRequestOption(req);
    return this.http
      .get<RestVerification[]>(this.resourceUrl, { params: options, observe: 'response' })
      .pipe(map(res => this.convertResponseArrayFromServer(res)));
  }

  delete(id: number): Observable<HttpResponse<{}>> {
    return this.http.delete(`${this.resourceUrl}/${encodeURIComponent(id)}`, { observe: 'response' });
  }

  search(req: SearchWithPagination): Observable<EntityArrayResponseType> {
    const options = createRequestOption(req);
    return this.http.get<RestVerification[]>(this.resourceSearchUrl, { params: options, observe: 'response' }).pipe(
      map(res => this.convertResponseArrayFromServer(res)),

      catchError(() => scheduled([new HttpResponse<IVerification[]>()], asapScheduler)),
    );
  }

  getVerificationIdentifier(verification: Pick<IVerification, 'id'>): number {
    return verification.id;
  }

  compareVerification(o1: Pick<IVerification, 'id'> | null, o2: Pick<IVerification, 'id'> | null): boolean {
    return o1 && o2 ? this.getVerificationIdentifier(o1) === this.getVerificationIdentifier(o2) : o1 === o2;
  }

  addVerificationToCollectionIfMissing<Type extends Pick<IVerification, 'id'>>(
    verificationCollection: Type[],
    ...verificationsToCheck: (Type | null | undefined)[]
  ): Type[] {
    const verifications: Type[] = verificationsToCheck.filter(isPresent);
    if (verifications.length > 0) {
      const verificationCollectionIdentifiers = verificationCollection.map(verificationItem =>
        this.getVerificationIdentifier(verificationItem),
      );
      const verificationsToAdd = verifications.filter(verificationItem => {
        const verificationIdentifier = this.getVerificationIdentifier(verificationItem);
        if (verificationCollectionIdentifiers.includes(verificationIdentifier)) {
          return false;
        }
        verificationCollectionIdentifiers.push(verificationIdentifier);
        return true;
      });
      return [...verificationsToAdd, ...verificationCollection];
    }
    return verificationCollection;
  }

  protected convertDateFromClient<T extends IVerification | NewVerification | PartialUpdateVerification>(verification: T): RestOf<T> {
    return {
      ...verification,
      dateVerif: verification.dateVerif?.format(DATE_FORMAT) ?? null,
      dateEligible: verification.dateEligible?.format(DATE_FORMAT) ?? null,
    };
  }

  protected convertDateFromServer(restVerification: RestVerification): IVerification {
    return {
      ...restVerification,
      dateVerif: restVerification.dateVerif ? dayjs(restVerification.dateVerif) : undefined,
      dateEligible: restVerification.dateEligible ? dayjs(restVerification.dateEligible) : undefined,
    };
  }

  protected convertResponseFromServer(res: HttpResponse<RestVerification>): HttpResponse<IVerification> {
    return res.clone({
      body: res.body ? this.convertDateFromServer(res.body) : null,
    });
  }

  protected convertResponseArrayFromServer(res: HttpResponse<RestVerification[]>): HttpResponse<IVerification[]> {
    return res.clone({
      body: res.body ? res.body.map(item => this.convertDateFromServer(item)) : null,
    });
  }
}
