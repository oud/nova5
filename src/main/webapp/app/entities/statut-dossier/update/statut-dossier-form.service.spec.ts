import { TestBed } from '@angular/core/testing';

import { sampleWithNewData, sampleWithRequiredData } from '../statut-dossier.test-samples';

import { StatutDossierFormService } from './statut-dossier-form.service';

describe('StatutDossier Form Service', () => {
  let service: StatutDossierFormService;

  beforeEach(() => {
    service = TestBed.inject(StatutDossierFormService);
  });

  describe('Service methods', () => {
    describe('createStatutDossierFormGroup', () => {
      it('should create a new form with FormControl', () => {
        const formGroup = service.createStatutDossierFormGroup();

        expect(formGroup.controls).toEqual(
          expect.objectContaining({
            id: expect.any(Object),
            dateDebut: expect.any(Object),
            dateFin: expect.any(Object),
            codeStatut: expect.any(Object),
            motif: expect.any(Object),
            cdAgent: expect.any(Object),
            userCreation: expect.any(Object),
            timeCreation: expect.any(Object),
            userMaj: expect.any(Object),
            timeMaj: expect.any(Object),
            numMaj: expect.any(Object),
            dossier: expect.any(Object),
          }),
        );
      });

      it('passing IStatutDossier should create a new form with FormGroup', () => {
        const formGroup = service.createStatutDossierFormGroup(sampleWithRequiredData);

        expect(formGroup.controls).toEqual(
          expect.objectContaining({
            id: expect.any(Object),
            dateDebut: expect.any(Object),
            dateFin: expect.any(Object),
            codeStatut: expect.any(Object),
            motif: expect.any(Object),
            cdAgent: expect.any(Object),
            userCreation: expect.any(Object),
            timeCreation: expect.any(Object),
            userMaj: expect.any(Object),
            timeMaj: expect.any(Object),
            numMaj: expect.any(Object),
            dossier: expect.any(Object),
          }),
        );
      });
    });

    describe('getStatutDossier', () => {
      it('should return NewStatutDossier for default StatutDossier initial value', () => {
        const formGroup = service.createStatutDossierFormGroup(sampleWithNewData);

        const statutDossier = service.getStatutDossier(formGroup);

        expect(statutDossier).toMatchObject(sampleWithNewData);
      });

      it('should return NewStatutDossier for empty StatutDossier initial value', () => {
        const formGroup = service.createStatutDossierFormGroup();

        const statutDossier = service.getStatutDossier(formGroup);

        expect(statutDossier).toMatchObject({});
      });

      it('should return IStatutDossier', () => {
        const formGroup = service.createStatutDossierFormGroup(sampleWithRequiredData);

        const statutDossier = service.getStatutDossier(formGroup);

        expect(statutDossier).toMatchObject(sampleWithRequiredData);
      });
    });

    describe('resetForm', () => {
      it('passing IStatutDossier should not enable id FormControl', () => {
        const formGroup = service.createStatutDossierFormGroup();
        expect(formGroup.controls.id.disabled).toBe(true);

        service.resetForm(formGroup, sampleWithRequiredData);

        expect(formGroup.controls.id.disabled).toBe(true);
      });

      it('passing NewStatutDossier should disable id FormControl', () => {
        const formGroup = service.createStatutDossierFormGroup(sampleWithRequiredData);
        expect(formGroup.controls.id.disabled).toBe(true);

        service.resetForm(formGroup, { id: null });

        expect(formGroup.controls.id.disabled).toBe(true);
      });
    });
  });
});
