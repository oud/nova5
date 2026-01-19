import { Injectable } from '@angular/core';
import { FormControl, FormGroup, Validators } from '@angular/forms';

import { ITitreExecutoire, NewTitreExecutoire } from '../titre-executoire.model';

/**
 * A partial Type with required key is used as form input.
 */
type PartialWithRequiredKeyOf<T extends { id: unknown }> = Partial<Omit<T, 'id'>> & { id: T['id'] };

/**
 * Type for createFormGroup and resetForm argument.
 * It accepts ITitreExecutoire for edit and NewTitreExecutoireFormGroupInput for create.
 */
type TitreExecutoireFormGroupInput = ITitreExecutoire | PartialWithRequiredKeyOf<NewTitreExecutoire>;

type TitreExecutoireFormDefaults = Pick<NewTitreExecutoire, 'id'>;

type TitreExecutoireFormGroupContent = {
  id: FormControl<ITitreExecutoire['id'] | NewTitreExecutoire['id']>;
  userMaj: FormControl<ITitreExecutoire['userMaj']>;
  timeMaj: FormControl<ITitreExecutoire['timeMaj']>;
  numMaj: FormControl<ITitreExecutoire['numMaj']>;
  dossier: FormControl<ITitreExecutoire['dossier']>;
};

export type TitreExecutoireFormGroup = FormGroup<TitreExecutoireFormGroupContent>;

@Injectable({ providedIn: 'root' })
export class TitreExecutoireFormService {
  createTitreExecutoireFormGroup(titreExecutoire?: TitreExecutoireFormGroupInput): TitreExecutoireFormGroup {
    const titreExecutoireRawValue = {
      ...this.getFormDefaults(),
      ...(titreExecutoire ?? { id: null }),
    };
    return new FormGroup<TitreExecutoireFormGroupContent>({
      id: new FormControl(
        { value: titreExecutoireRawValue.id, disabled: true },
        {
          nonNullable: true,
          validators: [Validators.required],
        },
      ),
      userMaj: new FormControl(titreExecutoireRawValue.userMaj),
      timeMaj: new FormControl(titreExecutoireRawValue.timeMaj),
      numMaj: new FormControl(titreExecutoireRawValue.numMaj),
      dossier: new FormControl(titreExecutoireRawValue.dossier),
    });
  }

  getTitreExecutoire(form: TitreExecutoireFormGroup): ITitreExecutoire | NewTitreExecutoire {
    return form.getRawValue() as ITitreExecutoire | NewTitreExecutoire;
  }

  resetForm(form: TitreExecutoireFormGroup, titreExecutoire: TitreExecutoireFormGroupInput): void {
    const titreExecutoireRawValue = { ...this.getFormDefaults(), ...titreExecutoire };
    form.reset({
      ...titreExecutoireRawValue,
      id: { value: titreExecutoireRawValue.id, disabled: true },
    });
  }

  private getFormDefaults(): TitreExecutoireFormDefaults {
    return {
      id: null,
    };
  }
}
