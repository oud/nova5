import { Component, input } from '@angular/core';
import { RouterLink } from '@angular/router';

import { FormatMediumDatePipe } from 'app/shared/date';
import SharedModule from 'app/shared/shared.module';
import { IProcedure } from '../procedure.model';

@Component({
  selector: 'jhi-procedure-detail',
  templateUrl: './procedure-detail.html',
  imports: [SharedModule, RouterLink, FormatMediumDatePipe],
})
export class ProcedureDetail {
  procedure = input<IProcedure | null>(null);

  previousState(): void {
    globalThis.history.back();
  }
}
