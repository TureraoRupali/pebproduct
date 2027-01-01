import { TestBed } from '@angular/core/testing';
import { PatientsViewComponent } from './patients-view.component';
import { PatientSearchState } from '../../models/patient.models';

const sampleState: PatientSearchState = {
  family: '',
  page: 0,
  rows: [
    { mrn: 'HL-1002', familyName: 'Okonkwo', givenName: 'James', birthDate: '1958-04-02', gender: 'male' }
  ],
  total: 1,
  totalPages: 1,
  loading: false,
  error: ''
};

describe('PatientsViewComponent', () => {
  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [PatientsViewComponent]
    }).compileComponents();
  });

  it('draws search results from input', () => {
    const fixture = TestBed.createComponent(PatientsViewComponent);
    fixture.componentRef.setInput('state', sampleState);
    fixture.detectChanges();
    expect(fixture.nativeElement.textContent).toContain('Patient search');
    expect(fixture.nativeElement.textContent).toContain('Okonkwo, James');
  });

  it('emits the family name on search', () => {
    const fixture = TestBed.createComponent(PatientsViewComponent);
    fixture.componentRef.setInput('state', sampleState);
    fixture.detectChanges();
    let family = '';
    fixture.componentInstance.searchRequested.subscribe((value) => {
      family = value;
    });
    fixture.componentInstance.family = 'Rao';
    fixture.nativeElement.querySelector('form').dispatchEvent(new Event('submit'));
    expect(family).toBe('Rao');
  });
});
