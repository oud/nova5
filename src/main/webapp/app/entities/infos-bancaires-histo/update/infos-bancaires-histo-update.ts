import { HttpResponse } from '@angular/common/http';
import { Component, OnInit, inject, signal } from '@angular/core';
import { ReactiveFormsModule } from '@angular/forms';
import { ActivatedRoute } from '@angular/router';

import { Observable } from 'rxjs';
import { finalize, map } from 'rxjs/operators';

import { IDossier } from 'app/entities/dossier/dossier.model';
import { DossierService } from 'app/entities/dossier/service/dossier.service';
import { IPersonne } from 'app/entities/personne/personne.model';
import { PersonneService } from 'app/entities/personne/service/personne.service';
import SharedModule from 'app/shared/shared.module';
import { IInfosBancairesHisto } from '../infos-bancaires-histo.model';
import { InfosBancairesHistoService } from '../service/infos-bancaires-histo.service';

import { InfosBancairesHistoFormGroup, InfosBancairesHistoFormService } from './infos-bancaires-histo-form.service';

@Component({
  selector: 'jhi-infos-bancaires-histo-update',
  templateUrl: './infos-bancaires-histo-update.html',
  imports: [SharedModule, ReactiveFormsModule],
})
export class InfosBancairesHistoUpdate implements OnInit {
  isSaving = false;
  infosBancairesHisto: IInfosBancairesHisto | null = null;

  dossiersSharedCollection = signal<IDossier[]>([]);
  personnesSharedCollection = signal<IPersonne[]>([]);

  protected infosBancairesHistoService = inject(InfosBancairesHistoService);
  protected infosBancairesHistoFormService = inject(InfosBancairesHistoFormService);
  protected dossierService = inject(DossierService);
  protected personneService = inject(PersonneService);
  protected activatedRoute = inject(ActivatedRoute);

  // eslint-disable-next-line @typescript-eslint/member-ordering
  editForm: InfosBancairesHistoFormGroup = this.infosBancairesHistoFormService.createInfosBancairesHistoFormGroup();

  compareDossier = (o1: IDossier | null, o2: IDossier | null): boolean => this.dossierService.compareDossier(o1, o2);

  comparePersonne = (o1: IPersonne | null, o2: IPersonne | null): boolean => this.personneService.comparePersonne(o1, o2);

  ngOnInit(): void {
    this.activatedRoute.data.subscribe(({ infosBancairesHisto }) => {
      this.infosBancairesHisto = infosBancairesHisto;
      if (infosBancairesHisto) {
        this.updateForm(infosBancairesHisto);
      }

      this.loadRelationshipsOptions();
    });
  }

  previousState(): void {
    globalThis.history.back();
  }

  save(): void {
    this.isSaving = true;
    const infosBancairesHisto = this.infosBancairesHistoFormService.getInfosBancairesHisto(this.editForm);
    if (infosBancairesHisto.id === null) {
      this.subscribeToSaveResponse(this.infosBancairesHistoService.create(infosBancairesHisto));
    } else {
      this.subscribeToSaveResponse(this.infosBancairesHistoService.update(infosBancairesHisto));
    }
  }

  protected subscribeToSaveResponse(result: Observable<HttpResponse<IInfosBancairesHisto>>): void {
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

  protected updateForm(infosBancairesHisto: IInfosBancairesHisto): void {
    this.infosBancairesHisto = infosBancairesHisto;
    this.infosBancairesHistoFormService.resetForm(this.editForm, infosBancairesHisto);

    this.dossiersSharedCollection.set(
      this.dossierService.addDossierToCollectionIfMissing<IDossier>(this.dossiersSharedCollection(), infosBancairesHisto.dossier),
    );
    this.personnesSharedCollection.set(
      this.personneService.addPersonneToCollectionIfMissing<IPersonne>(this.personnesSharedCollection(), infosBancairesHisto.personne),
    );
  }

  protected loadRelationshipsOptions(): void {
    this.dossierService
      .query()
      .pipe(map((res: HttpResponse<IDossier[]>) => res.body ?? []))
      .pipe(
        map((dossiers: IDossier[]) =>
          this.dossierService.addDossierToCollectionIfMissing<IDossier>(dossiers, this.infosBancairesHisto?.dossier),
        ),
      )
      .subscribe((dossiers: IDossier[]) => this.dossiersSharedCollection.set(dossiers));

    this.personneService
      .query()
      .pipe(map((res: HttpResponse<IPersonne[]>) => res.body ?? []))
      .pipe(
        map((personnes: IPersonne[]) =>
          this.personneService.addPersonneToCollectionIfMissing<IPersonne>(personnes, this.infosBancairesHisto?.personne),
        ),
      )
      .subscribe((personnes: IPersonne[]) => this.personnesSharedCollection.set(personnes));
  }
}
