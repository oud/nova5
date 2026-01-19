import { Injectable } from '@angular/core';
import { FormControl, FormGroup, Validators } from '@angular/forms';

import { IStatutProcedure, NewStatutProcedure } from '../statut-procedure.model';

/**
 * A partial Type with required key is used as form input.
 */
type PartialWithRequiredKeyOf<T extends { id: unknown }> = Partial<Omit<T, 'id'>> & { id: T['id'] };

/**
 * Type for createFormGroup and resetForm argument.
 * It accepts IStatutProcedure for edit and NewStatutProcedureFormGroupInput for create.
 */
type StatutProcedureFormGroupInput = IStatutProcedure | PartialWithRequiredKeyOf<NewStatutProcedure>;

type StatutProcedureFormDefaults = Pick<NewStatutProcedure, 'id' | 'flagIfEnCours' | 'flagEnvoiCourrier'>;

type StatutProcedureFormGroupContent = {
  id: FormControl<IStatutProcedure['id'] | NewStatutProcedure['id']>;
  statut: FormControl<IStatutProcedure['statut']>;
  motif: FormControl<IStatutProcedure['motif']>;
  dateDebut: FormControl<IStatutProcedure['dateDebut']>;
  dateFin: FormControl<IStatutProcedure['dateFin']>;
  commentaire: FormControl<IStatutProcedure['commentaire']>;
  motifDetailCloPro: FormControl<IStatutProcedure['motifDetailCloPro']>;
  flagIfEnCours: FormControl<IStatutProcedure['flagIfEnCours']>;
  flagEnvoiCourrier: FormControl<IStatutProcedure['flagEnvoiCourrier']>;
  cdAgent: FormControl<IStatutProcedure['cdAgent']>;
  userCreation: FormControl<IStatutProcedure['userCreation']>;
  timeCreation: FormControl<IStatutProcedure['timeCreation']>;
  userMaj: FormControl<IStatutProcedure['userMaj']>;
  timeMaj: FormControl<IStatutProcedure['timeMaj']>;
  numMaj: FormControl<IStatutProcedure['numMaj']>;
  procedure: FormControl<IStatutProcedure['procedure']>;
};

export type StatutProcedureFormGroup = FormGroup<StatutProcedureFormGroupContent>;

@Injectable({ providedIn: 'root' })
export class StatutProcedureFormService {
  createStatutProcedureFormGroup(statutProcedure?: StatutProcedureFormGroupInput): StatutProcedureFormGroup {
    const statutProcedureRawValue = {
      ...this.getFormDefaults(),
      ...(statutProcedure ?? { id: null }),
    };
    return new FormGroup<StatutProcedureFormGroupContent>({
      id: new FormControl(
        { value: statutProcedureRawValue.id, disabled: true },
        {
          nonNullable: true,
          validators: [Validators.required],
        },
      ),
      statut: new FormControl(statutProcedureRawValue.statut),
      motif: new FormControl(statutProcedureRawValue.motif),
      dateDebut: new FormControl(statutProcedureRawValue.dateDebut),
      dateFin: new FormControl(statutProcedureRawValue.dateFin),
      commentaire: new FormControl(statutProcedureRawValue.commentaire),
      motifDetailCloPro: new FormControl(statutProcedureRawValue.motifDetailCloPro),
      flagIfEnCours: new FormControl(statutProcedureRawValue.flagIfEnCours),
      flagEnvoiCourrier: new FormControl(statutProcedureRawValue.flagEnvoiCourrier),
      cdAgent: new FormControl(statutProcedureRawValue.cdAgent),
      userCreation: new FormControl(statutProcedureRawValue.userCreation),
      timeCreation: new FormControl(statutProcedureRawValue.timeCreation),
      userMaj: new FormControl(statutProcedureRawValue.userMaj),
      timeMaj: new FormControl(statutProcedureRawValue.timeMaj),
      numMaj: new FormControl(statutProcedureRawValue.numMaj),
      procedure: new FormControl(statutProcedureRawValue.procedure),
    });
  }

  getStatutProcedure(form: StatutProcedureFormGroup): IStatutProcedure | NewStatutProcedure {
    return form.getRawValue() as IStatutProcedure | NewStatutProcedure;
  }

  resetForm(form: StatutProcedureFormGroup, statutProcedure: StatutProcedureFormGroupInput): void {
    const statutProcedureRawValue = { ...this.getFormDefaults(), ...statutProcedure };
    form.reset({
      ...statutProcedureRawValue,
      id: { value: statutProcedureRawValue.id, disabled: true },
    });
  }

  private getFormDefaults(): StatutProcedureFormDefaults {
    return {
      id: null,
      flagIfEnCours: false,
      flagEnvoiCourrier: false,
    };
  }
}
