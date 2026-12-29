import { Component } from '@angular/core';
import { FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { Router } from '@angular/router';
import { MatFormFieldModule } from '@angular/material/form-field';
import { MatInputModule } from '@angular/material/input';
import { MatSelectModule } from '@angular/material/select';
import { MatButtonModule } from '@angular/material/button';
import { ApiService } from '../../core/api.service';

@Component({
  selector: 'app-encounter-form',
  imports: [ReactiveFormsModule, MatFormFieldModule, MatInputModule, MatSelectModule, MatButtonModule],
  template: `
    <h1>Open encounter</h1>
    <form [formGroup]="form" (ngSubmit)="save()" class="row">
      <mat-form-field appearance="outline"><mat-label>Patient id</mat-label><input matInput formControlName="patientId" /></mat-form-field>
      <mat-form-field appearance="outline"><mat-label>Practitioner id</mat-label><input matInput formControlName="practitionerId" /></mat-form-field>
      <mat-form-field appearance="outline">
        <mat-label>Class</mat-label>
        <mat-select formControlName="classCode">
          <mat-option value="AMB">Ambulatory</mat-option>
          <mat-option value="IMP">Inpatient</mat-option>
          <mat-option value="EMER">Emergency</mat-option>
        </mat-select>
      </mat-form-field>
      <mat-form-field appearance="outline">
        <mat-label>Type</mat-label>
        <mat-select formControlName="typeCode">
          <mat-option value="185389009">Follow-up visit</mat-option>
          <mat-option value="308335008">Hospital admission</mat-option>
          <mat-option value="50849002">Emergency encounter</mat-option>
        </mat-select>
      </mat-form-field>
      <mat-form-field appearance="outline"><mat-label>Reason</mat-label><input matInput formControlName="reason" /></mat-form-field>
      <button mat-flat-button color="primary" type="submit" [disabled]="form.invalid">Open encounter</button>
    </form>
    @if (error) { <p>{{ error }}</p> }
  `,
  styles: [`.row { display: flex; flex-wrap: wrap; gap: 0.75rem; }`]
})
export class EncounterFormComponent {
  error = '';
  readonly form;

  constructor(fb: FormBuilder, private readonly api: ApiService, private readonly router: Router) {
    this.form = fb.nonNullable.group({
      patientId: ['', Validators.required],
      practitionerId: [''],
      classCode: ['AMB', Validators.required],
      typeCode: ['185389009', Validators.required],
      reason: ['Hospital or clinic visit', Validators.required]
    });
  }

  save(): void {
    const value = this.form.getRawValue();
    const types: Record<string, { system: string; code: string; display: string }> = {
      '185389009': { system: 'http://snomed.info/sct', code: '185389009', display: 'Follow-up visit' },
      '308335008': { system: 'http://snomed.info/sct', code: '308335008', display: 'Hospital admission' },
      '50849002': { system: 'http://snomed.info/sct', code: '50849002', display: 'Emergency encounter' }
    };
    this.api.post('/api/encounters', {
      patientId: value.patientId,
      practitionerId: value.practitionerId || undefined,
      status: 'in-progress',
      classCode: value.classCode,
      type: types[value.typeCode],
      periodStart: new Date().toISOString(),
      reason: value.reason
    }).subscribe({
      next: () => this.router.navigate(['/encounters']),
      error: (err) => this.error = err.error?.detail ?? 'Encounter could not be opened.'
    });
  }
}
