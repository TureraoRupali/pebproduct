import { Component, OnInit } from '@angular/core';
import { AbstractControl, AsyncValidatorFn, FormArray, FormBuilder, ReactiveFormsModule, ValidationErrors, Validators } from '@angular/forms';
import { Router } from '@angular/router';
import { catchError, map, of } from 'rxjs';
import { MatFormFieldModule } from '@angular/material/form-field';
import { MatInputModule } from '@angular/material/input';
import { MatSelectModule } from '@angular/material/select';
import { MatButtonModule } from '@angular/material/button';
import { ApiService } from '../../core/api.service';

@Component({
  selector: 'app-patient-form',
  imports: [ReactiveFormsModule, MatFormFieldModule, MatInputModule, MatSelectModule, MatButtonModule],
  template: `
    <h1>Register patient</h1>
    <p class="note">Reactive form: nested address, identifier FormArray, contact cross-field check, and async MRN check.</p>
    <form [formGroup]="form" (ngSubmit)="save()">
      <div formArrayName="identifiers">
        @for (group of identifiers.controls; track $index; let i = $index) {
          <div [formGroupName]="i" class="row">
            <mat-form-field appearance="outline"><mat-label>Identifier system</mat-label><input matInput formControlName="system" /></mat-form-field>
            <mat-form-field appearance="outline"><mat-label>MRN</mat-label><input matInput formControlName="value" /></mat-form-field>
          </div>
        }
      </div>
      <div class="row">
        <mat-form-field appearance="outline"><mat-label>Family name</mat-label><input matInput formControlName="familyName" /></mat-form-field>
        <mat-form-field appearance="outline"><mat-label>Given name</mat-label><input matInput formControlName="givenName" /></mat-form-field>
        <mat-form-field appearance="outline"><mat-label>Birth date</mat-label><input matInput type="date" formControlName="birthDate" /></mat-form-field>
        <mat-form-field appearance="outline">
          <mat-label>Gender</mat-label>
          <mat-select formControlName="gender">
            <mat-option value="male">male</mat-option>
            <mat-option value="female">female</mat-option>
            <mat-option value="other">other</mat-option>
            <mat-option value="unknown">unknown</mat-option>
          </mat-select>
        </mat-form-field>
      </div>
      <div class="row">
        <mat-form-field appearance="outline"><mat-label>Phone</mat-label><input matInput formControlName="phone" /></mat-form-field>
        <mat-form-field appearance="outline"><mat-label>Email</mat-label><input matInput formControlName="email" /></mat-form-field>
      </div>
      @if (form.hasError('contactRequired')) { <p class="error">Enter a phone number or email.</p> }
      <div formGroupName="address" class="row">
        <mat-form-field appearance="outline"><mat-label>Street</mat-label><input matInput formControlName="line" /></mat-form-field>
        <mat-form-field appearance="outline"><mat-label>City</mat-label><input matInput formControlName="city" /></mat-form-field>
        <mat-form-field appearance="outline"><mat-label>State</mat-label><input matInput formControlName="state" /></mat-form-field>
        <mat-form-field appearance="outline"><mat-label>Postal code</mat-label><input matInput formControlName="postalCode" /></mat-form-field>
        <mat-form-field appearance="outline"><mat-label>Country</mat-label><input matInput formControlName="country" /></mat-form-field>
      </div>
      @if (error) { <p class="error">{{ error }}</p> }
      <button mat-flat-button color="primary" type="submit" [disabled]="form.invalid || form.pending">Save</button>
    </form>
  `,
  styles: [`.row { display: flex; flex-wrap: wrap; gap: 0.75rem; } .error { color: #b3261e; } .note { color: #444; }`]
})
export class PatientFormComponent implements OnInit {
  error = '';
  readonly form;

  constructor(
    private readonly fb: FormBuilder,
    private readonly api: ApiService,
    private readonly router: Router
  ) {
    this.form = this.fb.nonNullable.group({
      identifiers: this.fb.array([this.identifierGroup()]),
      familyName: ['', Validators.required],
      givenName: ['', Validators.required],
      birthDate: ['', Validators.required],
      gender: ['', Validators.required],
      phone: [''],
      email: ['', Validators.email],
      address: this.fb.nonNullable.group({
        line: ['', Validators.required],
        city: ['', Validators.required],
        state: ['', Validators.required],
        postalCode: ['', Validators.required],
        country: ['US', Validators.required]
      })
    }, { validators: [contactRequired] });
  }

  get identifiers(): FormArray {
    return this.form.controls.identifiers;
  }

  ngOnInit(): void {
    this.identifiers.at(0).get('value')?.addAsyncValidators(this.mrnAvailable());
  }

  save(): void {
    if (this.form.invalid) {
      return;
    }
    const value = this.form.getRawValue();
    const mrn = value.identifiers[0]?.value ?? '';
    this.api.createPatient({
      mrn,
      familyName: value.familyName,
      givenName: value.givenName,
      birthDate: value.birthDate,
      gender: value.gender,
      phone: value.phone || undefined,
      email: value.email || undefined,
      address: {
        line: [value.address.line],
        city: value.address.city,
        state: value.address.state,
        postalCode: value.address.postalCode,
        country: value.address.country
      }
    }).subscribe({
      next: (response) => this.router.navigate(['/patients', response.data.id]),
      error: (err) => this.error = err.error?.detail ?? 'Patient could not be saved.'
    });
  }

  private identifierGroup() {
    return this.fb.nonNullable.group({
      system: ['https://fhir.harborline.example/identifier/mrn', Validators.required],
      value: ['', Validators.required]
    });
  }

  private mrnAvailable(): AsyncValidatorFn {
    return (control: AbstractControl) => {
      const mrn = String(control.value ?? '').trim();
      if (!mrn) {
        return of(null);
      }
      return this.api.searchPatients({ identifier: mrn, page: 0, size: 1 }).pipe(
        map((page) => ((page.data ?? []).length > 0 ? { mrnTaken: true } : null) as ValidationErrors | null),
        catchError(() => of(null))
      );
    };
  }
}

export function contactRequired(group: AbstractControl): ValidationErrors | null {
  const phone = String(group.get('phone')?.value ?? '').trim();
  const email = String(group.get('email')?.value ?? '').trim();
  return phone || email ? null : { contactRequired: true };
}
