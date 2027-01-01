import { Component, OnInit, signal } from '@angular/core';
import { FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { MatFormFieldModule } from '@angular/material/form-field';
import { MatInputModule } from '@angular/material/input';
import { MatSelectModule } from '@angular/material/select';
import { MatButtonModule } from '@angular/material/button';
import { MatTableModule } from '@angular/material/table';
import { ApiService } from '../../core/api.service';
import { PagerComponent } from '../../shared/pager.component';

interface PriorAuthRow {
  claimId: string;
  patientId: string;
  serviceDisplay: string;
  outcome: string;
  disposition: string;
}

@Component({
  selector: 'app-prior-auth',
  imports: [ReactiveFormsModule, MatFormFieldModule, MatInputModule, MatSelectModule, MatButtonModule, MatTableModule, PagerComponent],
  template: `
    <h1>Prior authorization</h1>
    <p>Submits a FHIR Claim with use preauthorization and stores the local payer ClaimResponse.</p>
    <form [formGroup]="form" (ngSubmit)="submit()" class="row">
      <mat-form-field appearance="outline"><mat-label>Patient id</mat-label><input matInput formControlName="patientId" /></mat-form-field>
      <mat-form-field appearance="outline"><mat-label>Encounter id</mat-label><input matInput formControlName="encounterId" /></mat-form-field>
      <mat-form-field appearance="outline">
        <mat-label>Service</mat-label>
        <mat-select formControlName="serviceCode">
          <mat-option value="99213">99213 Office visit</mat-option>
          <mat-option value="70551">70551 MRI brain</mat-option>
          <mat-option value="27447">27447 Knee arthroplasty</mat-option>
        </mat-select>
      </mat-form-field>
      <button mat-flat-button color="primary" type="submit" [disabled]="form.invalid">Submit prior auth</button>
    </form>
    @if (message()) { <p>{{ message() }}</p> }
    <table mat-table [dataSource]="rows()">
      <ng-container matColumnDef="claimId"><th mat-header-cell *matHeaderCellDef>Claim</th><td mat-cell *matCellDef="let row">{{ row.claimId }}</td></ng-container>
      <ng-container matColumnDef="patientId"><th mat-header-cell *matHeaderCellDef>Patient</th><td mat-cell *matCellDef="let row">{{ row.patientId }}</td></ng-container>
      <ng-container matColumnDef="outcome"><th mat-header-cell *matHeaderCellDef>Outcome</th><td mat-cell *matCellDef="let row">{{ row.outcome }}</td></ng-container>
      <ng-container matColumnDef="disposition"><th mat-header-cell *matHeaderCellDef>Disposition</th><td mat-cell *matCellDef="let row">{{ row.disposition }}</td></ng-container>
      <tr mat-header-row *matHeaderRowDef="columns"></tr>
      <tr mat-row *matRowDef="let row; columns: columns"></tr>
    </table>
    <app-pager [page]="page()" [totalPages]="totalPages()" [total]="total()" (pageChange)="goTo($event)" />
  `,
  styles: [`.row { display: flex; flex-wrap: wrap; gap: 0.75rem; align-items: center; } table { width: 100%; margin-top: 1rem; }`]
})
export class PriorAuthComponent implements OnInit {
  readonly rows = signal<PriorAuthRow[]>([]);
  readonly message = signal('');
  readonly page = signal(0);
  readonly total = signal(0);
  readonly totalPages = signal(0);
  readonly columns = ['claimId', 'patientId', 'outcome', 'disposition'];
  readonly form;
  private readonly labels: Record<string, string> = {
    '99213': 'Office visit',
    '70551': 'MRI brain',
    '27447': 'Knee arthroplasty'
  };

  constructor(fb: FormBuilder, private readonly api: ApiService) {
    this.form = fb.nonNullable.group({
      patientId: ['', Validators.required],
      encounterId: [''],
      serviceCode: ['70551', Validators.required]
    });
  }

  ngOnInit(): void {
    this.load();
  }

  load(): void {
    this.api.search<PriorAuthRow>('/api/prior-authorizations', { page: this.page(), size: 20 }).subscribe({
      next: (page) => {
        this.rows.set(page.data ?? []);
        this.total.set(page.meta?.totalElements ?? 0);
        this.totalPages.set(page.meta?.totalPages ?? 0);
      },
      error: () => this.message.set('Prior authorization requests could not be loaded.')
    });
  }

  goTo(page: number): void {
    this.page.set(page);
    this.load();
  }

  submit(): void {
    const value = this.form.getRawValue();
    this.api.post<{ disposition: string }>('/api/prior-authorizations', {
      patientId: value.patientId,
      encounterId: value.encounterId || undefined,
      serviceCode: value.serviceCode,
      serviceDisplay: this.labels[value.serviceCode]
    }).subscribe({
      next: (response) => { this.message.set(response.data.disposition); this.load(); },
      error: (err) => this.message.set(err.error?.detail ?? 'Prior authorization failed.')
    });
  }
}
