import { TestBed } from '@angular/core/testing';
import { provideRouter } from '@angular/router';
import { of } from 'rxjs';
import { PatientFormComponent, contactRequired } from './patient-form.component';
import { ApiService } from '../../core/api.service';
import { FormControl, FormGroup } from '@angular/forms';
import { provideNoopAnimations } from '@angular/platform-browser/animations';

describe('PatientFormComponent', () => {
  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [PatientFormComponent],
      providers: [
        provideRouter([]),
        provideNoopAnimations(),
        { provide: ApiService, useValue: { searchPatients: () => of({ data: [] }), createPatient: () => of({ data: { id: '1' } }) } }
      ]
    }).compileComponents();
  });

  it('requires family name, given name, birth date, gender, and an identifier', () => {
    const fixture = TestBed.createComponent(PatientFormComponent);
    const form = fixture.componentInstance.form;
    expect(form.invalid).toBeTrue();
    form.patchValue({
      familyName: 'Okonkwo',
      givenName: 'James',
      birthDate: '1958-04-02',
      gender: 'male',
      phone: '617-555-0148',
      address: { line: '18 Harbor Street', city: 'Boston', state: 'MA', postalCode: '02115', country: 'US' }
    });
    form.controls.identifiers.at(0).patchValue({ value: 'HL-100245' });
    expect(form.controls.familyName.valid).toBeTrue();
    expect(form.hasError('contactRequired')).toBeFalse();
  });

  it('requires a phone number or email', () => {
    const group = new FormGroup({
      phone: new FormControl(''),
      email: new FormControl('')
    });
    expect(contactRequired(group)).toEqual({ contactRequired: true });
    group.patchValue({ email: 'james.okonkwo@example.com' });
    expect(contactRequired(group)).toBeNull();
  });
});
