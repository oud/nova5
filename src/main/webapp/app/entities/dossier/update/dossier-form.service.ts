import { Injectable } from '@angular/core';
import { FormControl, FormGroup, Validators } from '@angular/forms';

import { IDossier, NewDossier } from '../dossier.model';

/**
 * A partial Type with required key is used as form input.
 */
type PartialWithRequiredKeyOf<T extends { id: unknown }> = Partial<Omit<T, 'id'>> & { id: T['id'] };

/**
 * Type for createFormGroup and resetForm argument.
 * It accepts IDossier for edit and NewDossierFormGroupInput for create.
 */
type DossierFormGroupInput = IDossier | PartialWithRequiredKeyOf<NewDossier>;

type DossierFormDefaults = Pick<NewDossier, 'id' | 'attentePA' | 'teRetroactif'>;

type DossierFormGroupContent = {
  id: FormControl<IDossier['id'] | NewDossier['id']>;
  numDossierNor: FormControl<IDossier['numDossierNor']>;
  numeroDossierGAIA: FormControl<IDossier['numeroDossierGAIA']>;
  identifiantGAIA: FormControl<IDossier['identifiantGAIA']>;
  dateReceptionNor: FormControl<IDossier['dateReceptionNor']>;
  dateCreation: FormControl<IDossier['dateCreation']>;
  dateTraitement: FormControl<IDossier['dateTraitement']>;
  validationDateNor: FormControl<IDossier['validationDateNor']>;
  codeOrga: FormControl<IDossier['codeOrga']>;
  dosVerrou: FormControl<IDossier['dosVerrou']>;
  dateVerrou: FormControl<IDossier['dateVerrou']>;
  dosEnAttente: FormControl<IDossier['dosEnAttente']>;
  attentePA: FormControl<IDossier['attentePA']>;
  teRetroactif: FormControl<IDossier['teRetroactif']>;
  cdAgent: FormControl<IDossier['cdAgent']>;
  userCreation: FormControl<IDossier['userCreation']>;
  timeCreation: FormControl<IDossier['timeCreation']>;
  userMaj: FormControl<IDossier['userMaj']>;
  timeMaj: FormControl<IDossier['timeMaj']>;
  numMaj: FormControl<IDossier['numMaj']>;
  verification: FormControl<IDossier['verification']>;
  debiteur: FormControl<IDossier['debiteur']>;
  creancier: FormControl<IDossier['creancier']>;
};

export type DossierFormGroup = FormGroup<DossierFormGroupContent>;

@Injectable({ providedIn: 'root' })
export class DossierFormService {
  createDossierFormGroup(dossier?: DossierFormGroupInput): DossierFormGroup {
    const dossierRawValue = {
      ...this.getFormDefaults(),
      ...(dossier ?? { id: null }),
    };
    return new FormGroup<DossierFormGroupContent>({
      id: new FormControl(
        { value: dossierRawValue.id, disabled: true },
        {
          nonNullable: true,
          validators: [Validators.required],
        },
      ),
      numDossierNor: new FormControl(dossierRawValue.numDossierNor),
      numeroDossierGAIA: new FormControl(dossierRawValue.numeroDossierGAIA),
      identifiantGAIA: new FormControl(dossierRawValue.identifiantGAIA),
      dateReceptionNor: new FormControl(dossierRawValue.dateReceptionNor),
      dateCreation: new FormControl(dossierRawValue.dateCreation),
      dateTraitement: new FormControl(dossierRawValue.dateTraitement),
      validationDateNor: new FormControl(dossierRawValue.validationDateNor),
      codeOrga: new FormControl(dossierRawValue.codeOrga),
      dosVerrou: new FormControl(dossierRawValue.dosVerrou),
      dateVerrou: new FormControl(dossierRawValue.dateVerrou),
      dosEnAttente: new FormControl(dossierRawValue.dosEnAttente),
      attentePA: new FormControl(dossierRawValue.attentePA),
      teRetroactif: new FormControl(dossierRawValue.teRetroactif),
      cdAgent: new FormControl(dossierRawValue.cdAgent),
      userCreation: new FormControl(dossierRawValue.userCreation),
      timeCreation: new FormControl(dossierRawValue.timeCreation),
      userMaj: new FormControl(dossierRawValue.userMaj),
      timeMaj: new FormControl(dossierRawValue.timeMaj),
      numMaj: new FormControl(dossierRawValue.numMaj),
      verification: new FormControl(dossierRawValue.verification),
      debiteur: new FormControl(dossierRawValue.debiteur),
      creancier: new FormControl(dossierRawValue.creancier),
    });
  }

  getDossier(form: DossierFormGroup): IDossier | NewDossier {
    return form.getRawValue() as IDossier | NewDossier;
  }

  resetForm(form: DossierFormGroup, dossier: DossierFormGroupInput): void {
    const dossierRawValue = { ...this.getFormDefaults(), ...dossier };
    form.reset({
      ...dossierRawValue,
      id: { value: dossierRawValue.id, disabled: true },
    });
  }

  private getFormDefaults(): DossierFormDefaults {
    return {
      id: null,
      attentePA: false,
      teRetroactif: false,
    };
  }
}
