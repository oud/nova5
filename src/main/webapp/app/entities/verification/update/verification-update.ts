import { HttpResponse } from '@angular/common/http';
import { Component, OnInit, inject } from '@angular/core';
import { ReactiveFormsModule } from '@angular/forms';
import { ActivatedRoute } from '@angular/router';

import { Observable } from 'rxjs';
import { finalize } from 'rxjs/operators';

import { MotifVerif } from 'app/entities/enumerations/motif-verif.model';
import SharedModule from 'app/shared/shared.module';
import { VerificationService } from '../service/verification.service';
import { IVerification } from '../verification.model';

import { VerificationFormGroup, VerificationFormService } from './verification-form.service';

@Component({
  selector: 'jhi-verification-update',
  templateUrl: './verification-update.html',
  imports: [SharedModule, ReactiveFormsModule],
})
export class VerificationUpdate implements OnInit {
  isSaving = false;
  verification: IVerification | null = null;
  motifVerifValues = Object.keys(MotifVerif);

  protected verificationService = inject(VerificationService);
  protected verificationFormService = inject(VerificationFormService);
  protected activatedRoute = inject(ActivatedRoute);

  // eslint-disable-next-line @typescript-eslint/member-ordering
  editForm: VerificationFormGroup = this.verificationFormService.createVerificationFormGroup();

  ngOnInit(): void {
    this.activatedRoute.data.subscribe(({ verification }) => {
      this.verification = verification;
      if (verification) {
        this.updateForm(verification);
      }
    });
  }

  previousState(): void {
    globalThis.history.back();
  }

  save(): void {
    this.isSaving = true;
    const verification = this.verificationFormService.getVerification(this.editForm);
    if (verification.id === null) {
      this.subscribeToSaveResponse(this.verificationService.create(verification));
    } else {
      this.subscribeToSaveResponse(this.verificationService.update(verification));
    }
  }

  protected subscribeToSaveResponse(result: Observable<HttpResponse<IVerification>>): void {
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

  protected updateForm(verification: IVerification): void {
    this.verification = verification;
    this.verificationFormService.resetForm(this.editForm, verification);
  }
}
