import { HttpResponse, provideHttpClient } from '@angular/common/http';
import { provideHttpClientTesting } from '@angular/common/http/testing';
import { ComponentFixture, TestBed } from '@angular/core/testing';
import { ActivatedRoute } from '@angular/router';

import { TranslateModule } from '@ngx-translate/core';
import { Subject, from, of } from 'rxjs';

import { IDossier } from 'app/entities/dossier/dossier.model';
import { DossierService } from 'app/entities/dossier/service/dossier.service';
import { ICibleDossierJour } from '../cible-dossier-jour.model';
import { CibleDossierJourService } from '../service/cible-dossier-jour.service';

import { CibleDossierJourFormService } from './cible-dossier-jour-form.service';
import { CibleDossierJourUpdate } from './cible-dossier-jour-update';

describe('CibleDossierJour Management Update Component', () => {
  let comp: CibleDossierJourUpdate;
  let fixture: ComponentFixture<CibleDossierJourUpdate>;
  let activatedRoute: ActivatedRoute;
  let cibleDossierJourFormService: CibleDossierJourFormService;
  let cibleDossierJourService: CibleDossierJourService;
  let dossierService: DossierService;

  beforeEach(() => {
    TestBed.configureTestingModule({
      imports: [TranslateModule.forRoot()],
      providers: [
        provideHttpClient(),
        provideHttpClientTesting(),
        {
          provide: ActivatedRoute,
          useValue: {
            params: from([{}]),
          },
        },
      ],
    });

    fixture = TestBed.createComponent(CibleDossierJourUpdate);
    activatedRoute = TestBed.inject(ActivatedRoute);
    cibleDossierJourFormService = TestBed.inject(CibleDossierJourFormService);
    cibleDossierJourService = TestBed.inject(CibleDossierJourService);
    dossierService = TestBed.inject(DossierService);

    comp = fixture.componentInstance;
  });

  describe('ngOnInit', () => {
    it('should call Dossier query and add missing value', () => {
      const cibleDossierJour: ICibleDossierJour = { id: 1318 };
      const dossier: IDossier = { id: 13043 };
      cibleDossierJour.dossier = dossier;

      const dossierCollection: IDossier[] = [{ id: 13043 }];
      jest.spyOn(dossierService, 'query').mockReturnValue(of(new HttpResponse({ body: dossierCollection })));
      const additionalDossiers = [dossier];
      const expectedCollection: IDossier[] = [...additionalDossiers, ...dossierCollection];
      jest.spyOn(dossierService, 'addDossierToCollectionIfMissing').mockReturnValue(expectedCollection);

      activatedRoute.data = of({ cibleDossierJour });
      comp.ngOnInit();

      expect(dossierService.query).toHaveBeenCalled();
      expect(dossierService.addDossierToCollectionIfMissing).toHaveBeenCalledWith(
        dossierCollection,
        ...additionalDossiers.map(i => expect.objectContaining(i) as typeof i),
      );
      expect(comp.dossiersSharedCollection()).toEqual(expectedCollection);
    });

    it('should update editForm', () => {
      const cibleDossierJour: ICibleDossierJour = { id: 1318 };
      const dossier: IDossier = { id: 13043 };
      cibleDossierJour.dossier = dossier;

      activatedRoute.data = of({ cibleDossierJour });
      comp.ngOnInit();

      expect(comp.dossiersSharedCollection()).toContainEqual(dossier);
      expect(comp.cibleDossierJour).toEqual(cibleDossierJour);
    });
  });

  describe('save', () => {
    it('should call update service on save for existing entity', () => {
      // GIVEN
      const saveSubject = new Subject<HttpResponse<ICibleDossierJour>>();
      const cibleDossierJour = { id: 26180 };
      jest.spyOn(cibleDossierJourFormService, 'getCibleDossierJour').mockReturnValue(cibleDossierJour);
      jest.spyOn(cibleDossierJourService, 'update').mockReturnValue(saveSubject);
      jest.spyOn(comp, 'previousState');
      activatedRoute.data = of({ cibleDossierJour });
      comp.ngOnInit();

      // WHEN
      comp.save();
      expect(comp.isSaving).toEqual(true);
      saveSubject.next(new HttpResponse({ body: cibleDossierJour }));
      saveSubject.complete();

      // THEN
      expect(cibleDossierJourFormService.getCibleDossierJour).toHaveBeenCalled();
      expect(comp.previousState).toHaveBeenCalled();
      expect(cibleDossierJourService.update).toHaveBeenCalledWith(expect.objectContaining(cibleDossierJour));
      expect(comp.isSaving).toEqual(false);
    });

    it('should call create service on save for new entity', () => {
      // GIVEN
      const saveSubject = new Subject<HttpResponse<ICibleDossierJour>>();
      const cibleDossierJour = { id: 26180 };
      jest.spyOn(cibleDossierJourFormService, 'getCibleDossierJour').mockReturnValue({ id: null });
      jest.spyOn(cibleDossierJourService, 'create').mockReturnValue(saveSubject);
      jest.spyOn(comp, 'previousState');
      activatedRoute.data = of({ cibleDossierJour: null });
      comp.ngOnInit();

      // WHEN
      comp.save();
      expect(comp.isSaving).toEqual(true);
      saveSubject.next(new HttpResponse({ body: cibleDossierJour }));
      saveSubject.complete();

      // THEN
      expect(cibleDossierJourFormService.getCibleDossierJour).toHaveBeenCalled();
      expect(cibleDossierJourService.create).toHaveBeenCalled();
      expect(comp.isSaving).toEqual(false);
      expect(comp.previousState).toHaveBeenCalled();
    });

    it('should set isSaving to false on error', () => {
      // GIVEN
      const saveSubject = new Subject<HttpResponse<ICibleDossierJour>>();
      const cibleDossierJour = { id: 26180 };
      jest.spyOn(cibleDossierJourService, 'update').mockReturnValue(saveSubject);
      jest.spyOn(comp, 'previousState');
      activatedRoute.data = of({ cibleDossierJour });
      comp.ngOnInit();

      // WHEN
      comp.save();
      expect(comp.isSaving).toEqual(true);
      saveSubject.error('This is an error!');

      // THEN
      expect(cibleDossierJourService.update).toHaveBeenCalled();
      expect(comp.isSaving).toEqual(false);
      expect(comp.previousState).not.toHaveBeenCalled();
    });
  });

  describe('Compare relationships', () => {
    describe('compareDossier', () => {
      it('should forward to dossierService', () => {
        const entity = { id: 13043 };
        const entity2 = { id: 13501 };
        jest.spyOn(dossierService, 'compareDossier');
        comp.compareDossier(entity, entity2);
        expect(dossierService.compareDossier).toHaveBeenCalledWith(entity, entity2);
      });
    });
  });
});
