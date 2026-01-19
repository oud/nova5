import { Component, input } from '@angular/core';
import { RouterLink } from '@angular/router';

import SharedModule from 'app/shared/shared.module';
import { IStatutDossier } from '../statut-dossier.model';

@Component({
  selector: 'jhi-statut-dossier-detail',
  templateUrl: './statut-dossier-detail.html',
  imports: [SharedModule, RouterLink],
})
export class StatutDossierDetail {
  statutDossier = input<IStatutDossier | null>(null);

  previousState(): void {
    globalThis.history.back();
  }
}
