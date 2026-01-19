import { Injectable } from '@angular/core';
import { FormControl, FormGroup, Validators } from '@angular/forms';

import { IMoisSolvabilite, NewMoisSolvabilite } from '../mois-solvabilite.model';

/**
 * A partial Type with required key is used as form input.
 */
type PartialWithRequiredKeyOf<T extends { id: unknown }> = Partial<Omit<T, 'id'>> & { id: T['id'] };

/**
 * Type for createFormGroup and resetForm argument.
 * It accepts IMoisSolvabilite for edit and NewMoisSolvabiliteFormGroupInput for create.
 */
type MoisSolvabiliteFormGroupInput = IMoisSolvabilite | PartialWithRequiredKeyOf<NewMoisSolvabilite>;

type MoisSolvabiliteFormDefaults = Pick<NewMoisSolvabilite, 'id'>;

type MoisSolvabiliteFormGroupContent = {
  id: FormControl<IMoisSolvabilite['id'] | NewMoisSolvabilite['id']>;
  mois: FormControl<IMoisSolvabilite['mois']>;
  codeEtat: FormControl<IMoisSolvabilite['codeEtat']>;
  cdAgent: FormControl<IMoisSolvabilite['cdAgent']>;
  userCreation: FormControl<IMoisSolvabilite['userCreation']>;
  timeCreation: FormControl<IMoisSolvabilite['timeCreation']>;
  userMaj: FormControl<IMoisSolvabilite['userMaj']>;
  timeMaj: FormControl<IMoisSolvabilite['timeMaj']>;
  numMaj: FormControl<IMoisSolvabilite['numMaj']>;
  etudeSolvabilite: FormControl<IMoisSolvabilite['etudeSolvabilite']>;
};

export type MoisSolvabiliteFormGroup = FormGroup<MoisSolvabiliteFormGroupContent>;

@Injectable({ providedIn: 'root' })
export class MoisSolvabiliteFormService {
  createMoisSolvabiliteFormGroup(moisSolvabilite?: MoisSolvabiliteFormGroupInput): MoisSolvabiliteFormGroup {
    const moisSolvabiliteRawValue = {
      ...this.getFormDefaults(),
      ...(moisSolvabilite ?? { id: null }),
    };
    return new FormGroup<MoisSolvabiliteFormGroupContent>({
      id: new FormControl(
        { value: moisSolvabiliteRawValue.id, disabled: true },
        {
          nonNullable: true,
          validators: [Validators.required],
        },
      ),
      mois: new FormControl(moisSolvabiliteRawValue.mois),
      codeEtat: new FormControl(moisSolvabiliteRawValue.codeEtat),
      cdAgent: new FormControl(moisSolvabiliteRawValue.cdAgent),
      userCreation: new FormControl(moisSolvabiliteRawValue.userCreation),
      timeCreation: new FormControl(moisSolvabiliteRawValue.timeCreation),
      userMaj: new FormControl(moisSolvabiliteRawValue.userMaj),
      timeMaj: new FormControl(moisSolvabiliteRawValue.timeMaj),
      numMaj: new FormControl(moisSolvabiliteRawValue.numMaj),
      etudeSolvabilite: new FormControl(moisSolvabiliteRawValue.etudeSolvabilite),
    });
  }

  getMoisSolvabilite(form: MoisSolvabiliteFormGroup): IMoisSolvabilite | NewMoisSolvabilite {
    return form.getRawValue() as IMoisSolvabilite | NewMoisSolvabilite;
  }

  resetForm(form: MoisSolvabiliteFormGroup, moisSolvabilite: MoisSolvabiliteFormGroupInput): void {
    const moisSolvabiliteRawValue = { ...this.getFormDefaults(), ...moisSolvabilite };
    form.reset({
      ...moisSolvabiliteRawValue,
      id: { value: moisSolvabiliteRawValue.id, disabled: true },
    });
  }

  private getFormDefaults(): MoisSolvabiliteFormDefaults {
    return {
      id: null,
    };
  }
}
