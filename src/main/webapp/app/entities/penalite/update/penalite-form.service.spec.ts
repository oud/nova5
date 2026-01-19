import { TestBed } from '@angular/core/testing';

import { sampleWithNewData, sampleWithRequiredData } from '../penalite.test-samples';

import { PenaliteFormService } from './penalite-form.service';

describe('Penalite Form Service', () => {
  let service: PenaliteFormService;

  beforeEach(() => {
    service = TestBed.inject(PenaliteFormService);
  });

  describe('Service methods', () => {
    describe('createPenaliteFormGroup', () => {
      it('should create a new form with FormControl', () => {
        const formGroup = service.createPenaliteFormGroup();

        expect(formGroup.controls).toEqual(
          expect.objectContaining({
            id: expect.any(Object),
            mtImplante: expect.any(Object),
            mtRemise: expect.any(Object),
            solde: expect.any(Object),
            dtPenalite: expect.any(Object),
            dtLimite: expect.any(Object),
            dtRecours: expect.any(Object),
            motifRemise: expect.any(Object),
            commentaireRemise: expect.any(Object),
            dtDecisionRemise: expect.any(Object),
            accordRemise: expect.any(Object),
            dtAnnulation: expect.any(Object),
            motifAnnulation: expect.any(Object),
            commentaireAnnulation: expect.any(Object),
            dtAnnulationRemise: expect.any(Object),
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

      it('passing IPenalite should create a new form with FormGroup', () => {
        const formGroup = service.createPenaliteFormGroup(sampleWithRequiredData);

        expect(formGroup.controls).toEqual(
          expect.objectContaining({
            id: expect.any(Object),
            mtImplante: expect.any(Object),
            mtRemise: expect.any(Object),
            solde: expect.any(Object),
            dtPenalite: expect.any(Object),
            dtLimite: expect.any(Object),
            dtRecours: expect.any(Object),
            motifRemise: expect.any(Object),
            commentaireRemise: expect.any(Object),
            dtDecisionRemise: expect.any(Object),
            accordRemise: expect.any(Object),
            dtAnnulation: expect.any(Object),
            motifAnnulation: expect.any(Object),
            commentaireAnnulation: expect.any(Object),
            dtAnnulationRemise: expect.any(Object),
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

    describe('getPenalite', () => {
      it('should return NewPenalite for default Penalite initial value', () => {
        const formGroup = service.createPenaliteFormGroup(sampleWithNewData);

        const penalite = service.getPenalite(formGroup);

        expect(penalite).toMatchObject(sampleWithNewData);
      });

      it('should return NewPenalite for empty Penalite initial value', () => {
        const formGroup = service.createPenaliteFormGroup();

        const penalite = service.getPenalite(formGroup);

        expect(penalite).toMatchObject({});
      });

      it('should return IPenalite', () => {
        const formGroup = service.createPenaliteFormGroup(sampleWithRequiredData);

        const penalite = service.getPenalite(formGroup);

        expect(penalite).toMatchObject(sampleWithRequiredData);
      });
    });

    describe('resetForm', () => {
      it('passing IPenalite should not enable id FormControl', () => {
        const formGroup = service.createPenaliteFormGroup();
        expect(formGroup.controls.id.disabled).toBe(true);

        service.resetForm(formGroup, sampleWithRequiredData);

        expect(formGroup.controls.id.disabled).toBe(true);
      });

      it('passing NewPenalite should disable id FormControl', () => {
        const formGroup = service.createPenaliteFormGroup(sampleWithRequiredData);
        expect(formGroup.controls.id.disabled).toBe(true);

        service.resetForm(formGroup, { id: null });

        expect(formGroup.controls.id.disabled).toBe(true);
      });
    });
  });
});
