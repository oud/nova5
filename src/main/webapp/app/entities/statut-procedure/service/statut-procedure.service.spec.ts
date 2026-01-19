import { provideHttpClient } from '@angular/common/http';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { TestBed } from '@angular/core/testing';

import { DATE_FORMAT } from 'app/config/input.constants';
import { IStatutProcedure } from '../statut-procedure.model';
import { sampleWithFullData, sampleWithNewData, sampleWithPartialData, sampleWithRequiredData } from '../statut-procedure.test-samples';

import { RestStatutProcedure, StatutProcedureService } from './statut-procedure.service';

const requireRestSample: RestStatutProcedure = {
  ...sampleWithRequiredData,
  dateDebut: sampleWithRequiredData.dateDebut?.format(DATE_FORMAT),
  dateFin: sampleWithRequiredData.dateFin?.format(DATE_FORMAT),
};

describe('StatutProcedure Service', () => {
  let service: StatutProcedureService;
  let httpMock: HttpTestingController;
  let expectedResult: IStatutProcedure | IStatutProcedure[] | boolean | null;

  beforeEach(() => {
    TestBed.configureTestingModule({
      providers: [provideHttpClient(), provideHttpClientTesting()],
    });
    expectedResult = null;
    service = TestBed.inject(StatutProcedureService);
    httpMock = TestBed.inject(HttpTestingController);
  });

  describe('Service methods', () => {
    it('should find an element', () => {
      const returnedFromService = { ...requireRestSample };
      const expected = { ...sampleWithRequiredData };

      service.find(123).subscribe(resp => (expectedResult = resp.body));

      const req = httpMock.expectOne({ method: 'GET' });
      req.flush(returnedFromService);
      expect(expectedResult).toMatchObject(expected);
    });

    it('should create a StatutProcedure', () => {
      const statutProcedure = { ...sampleWithNewData };
      const returnedFromService = { ...requireRestSample };
      const expected = { ...sampleWithRequiredData };

      service.create(statutProcedure).subscribe(resp => (expectedResult = resp.body));

      const req = httpMock.expectOne({ method: 'POST' });
      req.flush(returnedFromService);
      expect(expectedResult).toMatchObject(expected);
    });

    it('should update a StatutProcedure', () => {
      const statutProcedure = { ...sampleWithRequiredData };
      const returnedFromService = { ...requireRestSample };
      const expected = { ...sampleWithRequiredData };

      service.update(statutProcedure).subscribe(resp => (expectedResult = resp.body));

      const req = httpMock.expectOne({ method: 'PUT' });
      req.flush(returnedFromService);
      expect(expectedResult).toMatchObject(expected);
    });

    it('should partial update a StatutProcedure', () => {
      const patchObject = { ...sampleWithPartialData };
      const returnedFromService = { ...requireRestSample };
      const expected = { ...sampleWithRequiredData };

      service.partialUpdate(patchObject).subscribe(resp => (expectedResult = resp.body));

      const req = httpMock.expectOne({ method: 'PATCH' });
      req.flush(returnedFromService);
      expect(expectedResult).toMatchObject(expected);
    });

    it('should return a list of StatutProcedure', () => {
      const returnedFromService = { ...requireRestSample };

      const expected = { ...sampleWithRequiredData };

      service.query().subscribe(resp => (expectedResult = resp.body));

      const req = httpMock.expectOne({ method: 'GET' });
      req.flush([returnedFromService]);
      httpMock.verify();
      expect(expectedResult).toMatchObject([expected]);
    });

    it('should delete a StatutProcedure', () => {
      const expected = true;

      service.delete(123).subscribe(resp => (expectedResult = resp.ok));

      const req = httpMock.expectOne({ method: 'DELETE' });
      req.flush({ status: 200 });
      expect(expectedResult).toBe(expected);
    });

    it('should handle exceptions for searching a StatutProcedure', () => {
      const queryObject: any = {
        page: 0,
        size: 20,
        query: '',
        sort: [],
      };
      service.search(queryObject).subscribe(() => expectedResult);

      const req = httpMock.expectOne({ method: 'GET' });
      req.flush(null, { status: 500, statusText: 'Internal Server Error' });
      expect(expectedResult).toBe(null);
    });

    describe('addStatutProcedureToCollectionIfMissing', () => {
      it('should add a StatutProcedure to an empty array', () => {
        const statutProcedure: IStatutProcedure = sampleWithRequiredData;
        expectedResult = service.addStatutProcedureToCollectionIfMissing([], statutProcedure);
        expect(expectedResult).toEqual([statutProcedure]);
      });

      it('should not add a StatutProcedure to an array that contains it', () => {
        const statutProcedure: IStatutProcedure = sampleWithRequiredData;
        const statutProcedureCollection: IStatutProcedure[] = [
          {
            ...statutProcedure,
          },
          sampleWithPartialData,
        ];
        expectedResult = service.addStatutProcedureToCollectionIfMissing(statutProcedureCollection, statutProcedure);
        expect(expectedResult).toHaveLength(2);
      });

      it("should add a StatutProcedure to an array that doesn't contain it", () => {
        const statutProcedure: IStatutProcedure = sampleWithRequiredData;
        const statutProcedureCollection: IStatutProcedure[] = [sampleWithPartialData];
        expectedResult = service.addStatutProcedureToCollectionIfMissing(statutProcedureCollection, statutProcedure);
        expect(expectedResult).toHaveLength(2);
        expect(expectedResult).toContain(statutProcedure);
      });

      it('should add only unique StatutProcedure to an array', () => {
        const statutProcedureArray: IStatutProcedure[] = [sampleWithRequiredData, sampleWithPartialData, sampleWithFullData];
        const statutProcedureCollection: IStatutProcedure[] = [sampleWithRequiredData];
        expectedResult = service.addStatutProcedureToCollectionIfMissing(statutProcedureCollection, ...statutProcedureArray);
        expect(expectedResult).toHaveLength(3);
      });

      it('should accept varargs', () => {
        const statutProcedure: IStatutProcedure = sampleWithRequiredData;
        const statutProcedure2: IStatutProcedure = sampleWithPartialData;
        expectedResult = service.addStatutProcedureToCollectionIfMissing([], statutProcedure, statutProcedure2);
        expect(expectedResult).toEqual([statutProcedure, statutProcedure2]);
      });

      it('should accept null and undefined values', () => {
        const statutProcedure: IStatutProcedure = sampleWithRequiredData;
        expectedResult = service.addStatutProcedureToCollectionIfMissing([], null, statutProcedure, undefined);
        expect(expectedResult).toEqual([statutProcedure]);
      });

      it('should return initial array if no StatutProcedure is added', () => {
        const statutProcedureCollection: IStatutProcedure[] = [sampleWithRequiredData];
        expectedResult = service.addStatutProcedureToCollectionIfMissing(statutProcedureCollection, undefined, null);
        expect(expectedResult).toEqual(statutProcedureCollection);
      });
    });

    describe('compareStatutProcedure', () => {
      it('should return true if both entities are null', () => {
        const entity1 = null;
        const entity2 = null;

        const compareResult = service.compareStatutProcedure(entity1, entity2);

        expect(compareResult).toEqual(true);
      });

      it('should return false if one entity is null', () => {
        const entity1 = { id: 1459 };
        const entity2 = null;

        const compareResult1 = service.compareStatutProcedure(entity1, entity2);
        const compareResult2 = service.compareStatutProcedure(entity2, entity1);

        expect(compareResult1).toEqual(false);
        expect(compareResult2).toEqual(false);
      });

      it('should return false if primaryKey differs', () => {
        const entity1 = { id: 1459 };
        const entity2 = { id: 5057 };

        const compareResult1 = service.compareStatutProcedure(entity1, entity2);
        const compareResult2 = service.compareStatutProcedure(entity2, entity1);

        expect(compareResult1).toEqual(false);
        expect(compareResult2).toEqual(false);
      });

      it('should return false if primaryKey matches', () => {
        const entity1 = { id: 1459 };
        const entity2 = { id: 1459 };

        const compareResult1 = service.compareStatutProcedure(entity1, entity2);
        const compareResult2 = service.compareStatutProcedure(entity2, entity1);

        expect(compareResult1).toEqual(true);
        expect(compareResult2).toEqual(true);
      });
    });
  });

  afterEach(() => {
    httpMock.verify();
  });
});
