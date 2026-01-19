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
import { IInfosBancairesHisto, NewInfosBancairesHisto } from '../infos-bancaires-histo.model';

export type PartialUpdateInfosBancairesHisto = Partial<IInfosBancairesHisto> & Pick<IInfosBancairesHisto, 'id'>;

type RestOf<T extends IInfosBancairesHisto | NewInfosBancairesHisto> = Omit<T, 'dtSignatureSepa'> & {
  dtSignatureSepa?: string | null;
};

export type RestInfosBancairesHisto = RestOf<IInfosBancairesHisto>;

export type NewRestInfosBancairesHisto = RestOf<NewInfosBancairesHisto>;

export type PartialUpdateRestInfosBancairesHisto = RestOf<PartialUpdateInfosBancairesHisto>;

export type EntityResponseType = HttpResponse<IInfosBancairesHisto>;
export type EntityArrayResponseType = HttpResponse<IInfosBancairesHisto[]>;

@Injectable({ providedIn: 'root' })
export class InfosBancairesHistoService {
  protected readonly http = inject(HttpClient);
  protected readonly applicationConfigService = inject(ApplicationConfigService);

  protected resourceUrl = this.applicationConfigService.getEndpointFor('api/infos-bancaires-histos');
  protected resourceSearchUrl = this.applicationConfigService.getEndpointFor('api/infos-bancaires-histos/_search');

  create(infosBancairesHisto: NewInfosBancairesHisto): Observable<EntityResponseType> {
    const copy = this.convertDateFromClient(infosBancairesHisto);
    return this.http
      .post<RestInfosBancairesHisto>(this.resourceUrl, copy, { observe: 'response' })
      .pipe(map(res => this.convertResponseFromServer(res)));
  }

  update(infosBancairesHisto: IInfosBancairesHisto): Observable<EntityResponseType> {
    const copy = this.convertDateFromClient(infosBancairesHisto);
    return this.http
      .put<RestInfosBancairesHisto>(
        `${this.resourceUrl}/${encodeURIComponent(this.getInfosBancairesHistoIdentifier(infosBancairesHisto))}`,
        copy,
        { observe: 'response' },
      )
      .pipe(map(res => this.convertResponseFromServer(res)));
  }

  partialUpdate(infosBancairesHisto: PartialUpdateInfosBancairesHisto): Observable<EntityResponseType> {
    const copy = this.convertDateFromClient(infosBancairesHisto);
    return this.http
      .patch<RestInfosBancairesHisto>(
        `${this.resourceUrl}/${encodeURIComponent(this.getInfosBancairesHistoIdentifier(infosBancairesHisto))}`,
        copy,
        { observe: 'response' },
      )
      .pipe(map(res => this.convertResponseFromServer(res)));
  }

  find(id: number): Observable<EntityResponseType> {
    return this.http
      .get<RestInfosBancairesHisto>(`${this.resourceUrl}/${encodeURIComponent(id)}`, { observe: 'response' })
      .pipe(map(res => this.convertResponseFromServer(res)));
  }

  query(req?: any): Observable<EntityArrayResponseType> {
    const options = createRequestOption(req);
    return this.http
      .get<RestInfosBancairesHisto[]>(this.resourceUrl, { params: options, observe: 'response' })
      .pipe(map(res => this.convertResponseArrayFromServer(res)));
  }

  delete(id: number): Observable<HttpResponse<{}>> {
    return this.http.delete(`${this.resourceUrl}/${encodeURIComponent(id)}`, { observe: 'response' });
  }

  search(req: SearchWithPagination): Observable<EntityArrayResponseType> {
    const options = createRequestOption(req);
    return this.http.get<RestInfosBancairesHisto[]>(this.resourceSearchUrl, { params: options, observe: 'response' }).pipe(
      map(res => this.convertResponseArrayFromServer(res)),

      catchError(() => scheduled([new HttpResponse<IInfosBancairesHisto[]>()], asapScheduler)),
    );
  }

  getInfosBancairesHistoIdentifier(infosBancairesHisto: Pick<IInfosBancairesHisto, 'id'>): number {
    return infosBancairesHisto.id;
  }

  compareInfosBancairesHisto(o1: Pick<IInfosBancairesHisto, 'id'> | null, o2: Pick<IInfosBancairesHisto, 'id'> | null): boolean {
    return o1 && o2 ? this.getInfosBancairesHistoIdentifier(o1) === this.getInfosBancairesHistoIdentifier(o2) : o1 === o2;
  }

  addInfosBancairesHistoToCollectionIfMissing<Type extends Pick<IInfosBancairesHisto, 'id'>>(
    infosBancairesHistoCollection: Type[],
    ...infosBancairesHistosToCheck: (Type | null | undefined)[]
  ): Type[] {
    const infosBancairesHistos: Type[] = infosBancairesHistosToCheck.filter(isPresent);
    if (infosBancairesHistos.length > 0) {
      const infosBancairesHistoCollectionIdentifiers = infosBancairesHistoCollection.map(infosBancairesHistoItem =>
        this.getInfosBancairesHistoIdentifier(infosBancairesHistoItem),
      );
      const infosBancairesHistosToAdd = infosBancairesHistos.filter(infosBancairesHistoItem => {
        const infosBancairesHistoIdentifier = this.getInfosBancairesHistoIdentifier(infosBancairesHistoItem);
        if (infosBancairesHistoCollectionIdentifiers.includes(infosBancairesHistoIdentifier)) {
          return false;
        }
        infosBancairesHistoCollectionIdentifiers.push(infosBancairesHistoIdentifier);
        return true;
      });
      return [...infosBancairesHistosToAdd, ...infosBancairesHistoCollection];
    }
    return infosBancairesHistoCollection;
  }

  protected convertDateFromClient<T extends IInfosBancairesHisto | NewInfosBancairesHisto | PartialUpdateInfosBancairesHisto>(
    infosBancairesHisto: T,
  ): RestOf<T> {
    return {
      ...infosBancairesHisto,
      dtSignatureSepa: infosBancairesHisto.dtSignatureSepa?.format(DATE_FORMAT) ?? null,
    };
  }

  protected convertDateFromServer(restInfosBancairesHisto: RestInfosBancairesHisto): IInfosBancairesHisto {
    return {
      ...restInfosBancairesHisto,
      dtSignatureSepa: restInfosBancairesHisto.dtSignatureSepa ? dayjs(restInfosBancairesHisto.dtSignatureSepa) : undefined,
    };
  }

  protected convertResponseFromServer(res: HttpResponse<RestInfosBancairesHisto>): HttpResponse<IInfosBancairesHisto> {
    return res.clone({
      body: res.body ? this.convertDateFromServer(res.body) : null,
    });
  }

  protected convertResponseArrayFromServer(res: HttpResponse<RestInfosBancairesHisto[]>): HttpResponse<IInfosBancairesHisto[]> {
    return res.clone({
      body: res.body ? res.body.map(item => this.convertDateFromServer(item)) : null,
    });
  }
}
