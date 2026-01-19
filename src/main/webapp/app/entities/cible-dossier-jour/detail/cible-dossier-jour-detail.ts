import { Component, input } from '@angular/core';
import { RouterLink } from '@angular/router';

import SharedModule from 'app/shared/shared.module';
import { ICibleDossierJour } from '../cible-dossier-jour.model';

@Component({
  selector: 'jhi-cible-dossier-jour-detail',
  templateUrl: './cible-dossier-jour-detail.html',
  imports: [SharedModule, RouterLink],
})
export class CibleDossierJourDetail {
  cibleDossierJour = input<ICibleDossierJour | null>(null);

  previousState(): void {
    globalThis.history.back();
  }
}
