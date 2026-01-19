import { HttpResponse } from '@angular/common/http';
import { Component, OnInit, inject, signal } from '@angular/core';
import { ReactiveFormsModule } from '@angular/forms';
import { ActivatedRoute } from '@angular/router';

import { Observable } from 'rxjs';
import { finalize, map } from 'rxjs/operators';

import { IDossier } from 'app/entities/dossier/dossier.model';
import { DossierService } from 'app/entities/dossier/service/dossier.service';
import { ModalitePaiement } from 'app/entities/enumerations/modalite-paiement.model';
import { IProcedure } from 'app/entities/procedure/procedure.model';
import { ProcedureService } from 'app/entities/procedure/service/procedure.service';
import SharedModule from 'app/shared/shared.module';
import { IModePaiement } from '../mode-paiement.model';
import { ModePaiementService } from '../service/mode-paiement.service';

import { ModePaiementFormGroup, ModePaiementFormService } from './mode-paiement-form.service';

@Component({
  selector: 'jhi-mode-paiement-update',
  templateUrl: './mode-paiement-update.html',
  imports: [SharedModule, ReactiveFormsModule],
})
export class ModePaiementUpdate implements OnInit {
  isSaving = false;
  modePaiement: IModePaiement | null = null;
  modalitePaiementValues = Object.keys(ModalitePaiement);

  dossiersSharedCollection = signal<IDossier[]>([]);
  proceduresSharedCollection = signal<IProcedure[]>([]);

  protected modePaiementService = inject(ModePaiementService);
  protected modePaiementFormService = inject(ModePaiementFormService);
  protected dossierService = inject(DossierService);
  protected procedureService = inject(ProcedureService);
  protected activatedRoute = inject(ActivatedRoute);

  // eslint-disable-next-line @typescript-eslint/member-ordering
  editForm: ModePaiementFormGroup = this.modePaiementFormService.createModePaiementFormGroup();

  compareDossier = (o1: IDossier | null, o2: IDossier | null): boolean => this.dossierService.compareDossier(o1, o2);

  compareProcedure = (o1: IProcedure | null, o2: IProcedure | null): boolean => this.procedureService.compareProcedure(o1, o2);

  ngOnInit(): void {
    this.activatedRoute.data.subscribe(({ modePaiement }) => {
      this.modePaiement = modePaiement;
      if (modePaiement) {
        this.updateForm(modePaiement);
      }

      this.loadRelationshipsOptions();
    });
  }

  previousState(): void {
    globalThis.history.back();
  }

  save(): void {
    this.isSaving = true;
    const modePaiement = this.modePaiementFormService.getModePaiement(this.editForm);
    if (modePaiement.id === null) {
      this.subscribeToSaveResponse(this.modePaiementService.create(modePaiement));
    } else {
      this.subscribeToSaveResponse(this.modePaiementService.update(modePaiement));
    }
  }

  protected subscribeToSaveResponse(result: Observable<HttpResponse<IModePaiement>>): void {
    result.pipe(finalize(() => this.onSaveFinalize())).subscribe({
      next: () => this.onSaveSuccess(),
      error: () => this.onSaveError(),
    });
  }

  protected onSaveSuccess(): void {
    this.previousState();
  }

  protected onSaveError(): void {
    // Api for inheritance.
  }

  protected onSaveFinalize(): void {
    this.isSaving = false;
  }

  protected updateForm(modePaiement: IModePaiement): void {
    this.modePaiement = modePaiement;
    this.modePaiementFormService.resetForm(this.editForm, modePaiement);

    this.dossiersSharedCollection.set(
      this.dossierService.addDossierToCollectionIfMissing<IDossier>(this.dossiersSharedCollection(), modePaiement.dossier),
    );
    this.proceduresSharedCollection.set(
      this.procedureService.addProcedureToCollectionIfMissing<IProcedure>(this.proceduresSharedCollection(), modePaiement.procedure),
    );
  }

  protected loadRelationshipsOptions(): void {
    this.dossierService
      .query()
      .pipe(map((res: HttpResponse<IDossier[]>) => res.body ?? []))
      .pipe(
        map((dossiers: IDossier[]) => this.dossierService.addDossierToCollectionIfMissing<IDossier>(dossiers, this.modePaiement?.dossier)),
      )
      .subscribe((dossiers: IDossier[]) => this.dossiersSharedCollection.set(dossiers));

    this.procedureService
      .query()
      .pipe(map((res: HttpResponse<IProcedure[]>) => res.body ?? []))
      .pipe(
        map((procedures: IProcedure[]) =>
          this.procedureService.addProcedureToCollectionIfMissing<IProcedure>(procedures, this.modePaiement?.procedure),
        ),
      )
      .subscribe((procedures: IProcedure[]) => this.proceduresSharedCollection.set(procedures));
  }
}
