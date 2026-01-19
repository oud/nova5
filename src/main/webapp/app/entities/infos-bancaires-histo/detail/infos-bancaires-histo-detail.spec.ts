import { ComponentFixture, TestBed } from '@angular/core/testing';
import { provideRouter, withComponentInputBinding } from '@angular/router';
import { RouterTestingHarness } from '@angular/router/testing';

import { FaIconLibrary } from '@fortawesome/angular-fontawesome';
import { faArrowLeft, faPencilAlt } from '@fortawesome/free-solid-svg-icons';
import { TranslateModule } from '@ngx-translate/core';
import { of } from 'rxjs';

import { InfosBancairesHistoDetail } from './infos-bancaires-histo-detail';

describe('InfosBancairesHisto Management Detail Component', () => {
  let comp: InfosBancairesHistoDetail;
  let fixture: ComponentFixture<InfosBancairesHistoDetail>;

  beforeEach(() => {
    TestBed.configureTestingModule({
      imports: [TranslateModule.forRoot()],
      providers: [
        provideRouter(
          [
            {
              path: '**',
              loadComponent: () => import('./infos-bancaires-histo-detail').then(m => m.InfosBancairesHistoDetail),
              resolve: { infosBancairesHisto: () => of({ id: 28516 }) },
            },
          ],
          withComponentInputBinding(),
        ),
      ],
    });
    const library = TestBed.inject(FaIconLibrary);
    library.addIcons(faArrowLeft);
    library.addIcons(faPencilAlt);
  });

  beforeEach(() => {
    fixture = TestBed.createComponent(InfosBancairesHistoDetail);
    comp = fixture.componentInstance;
  });

  describe('OnInit', () => {
    it('should load infosBancairesHisto on init', async () => {
      const harness = await RouterTestingHarness.create();
      const instance = await harness.navigateByUrl('/', InfosBancairesHistoDetail);

      // THEN
      expect(instance.infosBancairesHisto()).toEqual(expect.objectContaining({ id: 28516 }));
    });
  });

  describe('PreviousState', () => {
    it('should navigate to previous state', () => {
      jest.spyOn(window.history, 'back');
      comp.previousState();
      expect(globalThis.history.back).toHaveBeenCalled();
    });
  });
});
