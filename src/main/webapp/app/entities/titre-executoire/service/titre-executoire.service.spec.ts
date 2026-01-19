import { provideHttpClient } from '@angular/common/http';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { TestBed } from '@angular/core/testing';

import { ITitreExecutoire } from '../titre-executoire.model';
import { sampleWithFullData, sampleWithNewData, sampleWithPartialData, sampleWithRequiredData } from '../titre-executoire.test-samples';

import { TitreExecutoireService } from './titre-executoire.service';

const requireRestSample: ITitreExecutoire = {
  ...sampleWithRequiredData,
};

describe('TitreExecutoire Service', () => {
  let service: TitreExecutoireService;
  let httpMock: HttpTestingController;
  let expectedResult: ITitreExecutoire | ITitreExecutoire[] | boolean | null;

  beforeEach(() => {
    TestBed.configureTestingModule({
      providers: [provideHttpClient(), provideHttpClientTesting()],
    });
    expectedResult = null;
    service = TestBed.inject(TitreExecutoireService);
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

    it('should create a TitreExecutoire', () => {
      const titreExecutoire = { ...sampleWithNewData };
      const returnedFromService = { ...requireRestSample };
      const expected = { ...sampleWithRequiredData };

      service.create(titreExecutoire).subscribe(resp => (expectedResult = resp.body));

      const req = httpMock.expectOne({ method: 'POST' });
      req.flush(returnedFromService);
      expect(expectedResult).toMatchObject(expected);
    });

    it('should update a TitreExecutoire', () => {
      const titreExecutoire = { ...sampleWithRequiredData };
      const returnedFromService = { ...requireRestSample };
      const expected = { ...sampleWithRequiredData };

      service.update(titreExecutoire).subscribe(resp => (expectedResult = resp.body));

      const req = httpMock.expectOne({ method: 'PUT' });
      req.flush(returnedFromService);
      expect(expectedResult).toMatchObject(expected);
    });

    it('should partial update a TitreExecutoire', () => {
      const patchObject = { ...sampleWithPartialData };
      const returnedFromService = { ...requireRestSample };
      const expected = { ...sampleWithRequiredData };

      service.partialUpdate(patchObject).subscribe(resp => (expectedResult = resp.body));

      const req = httpMock.expectOne({ method: 'PATCH' });
      req.flush(returnedFromService);
      expect(expectedResult).toMatchObject(expected);
    });

    it('should return a list of TitreExecutoire', () => {
      const returnedFromService = { ...requireRestSample };

      const expected = { ...sampleWithRequiredData };

      service.query().subscribe(resp => (expectedResult = resp.body));

      const req = httpMock.expectOne({ method: 'GET' });
      req.flush([returnedFromService]);
      httpMock.verify();
      expect(expectedResult).toMatchObject([expected]);
    });

    it('should delete a TitreExecutoire', () => {
      const expected = true;

      service.delete(123).subscribe(resp => (expectedResult = resp.ok));

      const req = httpMock.expectOne({ method: 'DELETE' });
      req.flush({ status: 200 });
      expect(expectedResult).toBe(expected);
    });

    it('should handle exceptions for searching a TitreExecutoire', () => {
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

    describe('addTitreExecutoireToCollectionIfMissing', () => {
      it('should add a TitreExecutoire to an empty array', () => {
        const titreExecutoire: ITitreExecutoire = sampleWithRequiredData;
        expectedResult = service.addTitreExecutoireToCollectionIfMissing([], titreExecutoire);
        expect(expectedResult).toEqual([titreExecutoire]);
      });

      it('should not add a TitreExecutoire to an array that contains it', () => {
        const titreExecutoire: ITitreExecutoire = sampleWithRequiredData;
        const titreExecutoireCollection: ITitreExecutoire[] = [
          {
            ...titreExecutoire,
          },
          sampleWithPartialData,
        ];
        expectedResult = service.addTitreExecutoireToCollectionIfMissing(titreExecutoireCollection, titreExecutoire);
        expect(expectedResult).toHaveLength(2);
      });

      it("should add a TitreExecutoire to an array that doesn't contain it", () => {
        const titreExecutoire: ITitreExecutoire = sampleWithRequiredData;
        const titreExecutoireCollection: ITitreExecutoire[] = [sampleWithPartialData];
        expectedResult = service.addTitreExecutoireToCollectionIfMissing(titreExecutoireCollection, titreExecutoire);
        expect(expectedResult).toHaveLength(2);
        expect(expectedResult).toContain(titreExecutoire);
      });

      it('should add only unique TitreExecutoire to an array', () => {
        const titreExecutoireArray: ITitreExecutoire[] = [sampleWithRequiredData, sampleWithPartialData, sampleWithFullData];
        const titreExecutoireCollection: ITitreExecutoire[] = [sampleWithRequiredData];
        expectedResult = service.addTitreExecutoireToCollectionIfMissing(titreExecutoireCollection, ...titreExecutoireArray);
        expect(expectedResult).toHaveLength(3);
      });

      it('should accept varargs', () => {
        const titreExecutoire: ITitreExecutoire = sampleWithRequiredData;
        const titreExecutoire2: ITitreExecutoire = sampleWithPartialData;
        expectedResult = service.addTitreExecutoireToCollectionIfMissing([], titreExecutoire, titreExecutoire2);
        expect(expectedResult).toEqual([titreExecutoire, titreExecutoire2]);
      });

      it('should accept null and undefined values', () => {
        const titreExecutoire: ITitreExecutoire = sampleWithRequiredData;
        expectedResult = service.addTitreExecutoireToCollectionIfMissing([], null, titreExecutoire, undefined);
        expect(expectedResult).toEqual([titreExecutoire]);
      });

      it('should return initial array if no TitreExecutoire is added', () => {
        const titreExecutoireCollection: ITitreExecutoire[] = [sampleWithRequiredData];
        expectedResult = service.addTitreExecutoireToCollectionIfMissing(titreExecutoireCollection, undefined, null);
        expect(expectedResult).toEqual(titreExecutoireCollection);
      });
    });

    describe('compareTitreExecutoire', () => {
      it('should return true if both entities are null', () => {
        const entity1 = null;
        const entity2 = null;

        const compareResult = service.compareTitreExecutoire(entity1, entity2);

        expect(compareResult).toEqual(true);
      });

      it('should return false if one entity is null', () => {
        const entity1 = { id: 4404 };
        const entity2 = null;

        const compareResult1 = service.compareTitreExecutoire(entity1, entity2);
        const compareResult2 = service.compareTitreExecutoire(entity2, entity1);

        expect(compareResult1).toEqual(false);
        expect(compareResult2).toEqual(false);
      });

      it('should return false if primaryKey differs', () => {
        const entity1 = { id: 4404 };
        const entity2 = { id: 20057 };

        const compareResult1 = service.compareTitreExecutoire(entity1, entity2);
        const compareResult2 = service.compareTitreExecutoire(entity2, entity1);

        expect(compareResult1).toEqual(false);
        expect(compareResult2).toEqual(false);
      });

      it('should return false if primaryKey matches', () => {
        const entity1 = { id: 4404 };
        const entity2 = { id: 4404 };

        const compareResult1 = service.compareTitreExecutoire(entity1, entity2);
        const compareResult2 = service.compareTitreExecutoire(entity2, entity1);

        expect(compareResult1).toEqual(true);
        expect(compareResult2).toEqual(true);
      });
    });
  });

  afterEach(() => {
    httpMock.verify();
  });
});
