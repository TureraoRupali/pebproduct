import { TestBed } from '@angular/core/testing';
import { signal } from '@angular/core';
import { PatientsComponent } from './patients.component';
import { PatientFacade } from '../../facades/patient.facade';
import { Patient } from '../../models/patient.models';

describe('PatientsComponent', () => {
  const rows = signal<Patient[]>([
    { mrn: 'HL-1001', familyName: 'Rao', givenName: 'Asha', birthDate: '1992-04-18', gender: 'female' }
  ]);

  const facade = {
    family: signal(''),
    page: signal(0),
    rows,
    total: signal(1),
    totalPages: signal(1),
    loading: signal(false),
    error: signal(''),
    state() {
      return {
        family: this.family(),
        page: this.page(),
        rows: this.rows(),
        total: this.total(),
        totalPages: this.totalPages(),
        loading: this.loading(),
        error: this.error()
      };
    },
    search: jasmine.createSpy('search')
  };

  beforeEach(async () => {
    facade.search.calls.reset();
    await TestBed.configureTestingModule({
      imports: [PatientsComponent],
      providers: [{ provide: PatientFacade, useValue: facade }]
    }).compileComponents();
  });

  it('loads patients on start and renders the view', () => {
    const fixture = TestBed.createComponent(PatientsComponent);
    fixture.detectChanges();
    expect(facade.search).toHaveBeenCalledWith('');
    expect(fixture.nativeElement.textContent).toContain('Rao, Asha');
  });
});
