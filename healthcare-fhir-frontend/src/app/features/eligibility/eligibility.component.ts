import { Component, OnInit, signal } from '@angular/core';
import { FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { MatFormFieldModule } from '@angular/material/form-field';
import { MatInputModule } from '@angular/material/input';
import { MatButtonModule } from '@angular/material/button';
import { MatTableModule } from '@angular/material/table';
import { ApiService } from '../../core/api.service';
import { PagerComponent } from '../../shared/pager.component';

interface CoverageRow {
  id: string;
  patientId: string;
  payerName: string;
  memberId: string;
  planName: string;
  status: string;
}

interface EligibilityRow {
  responseId: string;
  patientId: string;
  inforce: boolean;
  disposition: string;
}

@Component({
  selector: 'app-eligibility',
  imports: [ReactiveFormsModule, MatFormFieldModule, MatInputModule, MatButtonModule, MatTableModule, PagerComponent],
  template: `
    <h1>Eligibility and benefits</h1>
    <p>Local payer simulation for US coverage checks. This is not a live clearinghouse connection.</p>
    <form [formGroup]="coverageForm" (ngSubmit)="saveCoverage()" class="row">
      <mat-form-field appearance="outline"><mat-label>Patient id</mat-label><input matInput formControlName="patientId" /></mat-form-field>
      <mat-form-field appearance="outline"><mat-label>Payer</mat-label><input matInput formControlName="payerName" /></mat-form-field>
      <mat-form-field appearance="outline"><mat-label>Member id</mat-label><input matInput formControlName="memberId" /></mat-form-field>
      <mat-form-field appearance="outline"><mat-label>Plan</mat-label><input matInput formControlName="planName" /></mat-form-field>
      <button mat-flat-button color="primary" type="submit" [disabled]="coverageForm.invalid">Add coverage</button>
    </form>
    <form [formGroup]="checkForm" (ngSubmit)="check()" class="row">
      <mat-form-field appearance="outline"><mat-label>Patient id</mat-label><input matInput formControlName="patientId" /></mat-form-field>
      <button mat-stroked-button type="submit" [disabled]="checkForm.invalid">Check eligibility</button>
    </form>
    @if (message()) { <p>{{ message() }}</p> }
    <h2>Coverage</h2>
    <table mat-table [dataSource]="coverages()">
      <ng-container matColumnDef="patientId"><th mat-header-cell *matHeaderCellDef>Patient</th><td mat-cell *matCellDef="let row">{{ row.patientId }}</td></ng-container>
      <ng-container matColumnDef="payerName"><th mat-header-cell *matHeaderCellDef>Payer</th><td mat-cell *matCellDef="let row">{{ row.payerName }}</td></ng-container>
      <ng-container matColumnDef="memberId"><th mat-header-cell *matHeaderCellDef>Member</th><td mat-cell *matCellDef="let row">{{ row.memberId }}</td></ng-container>
      <ng-container matColumnDef="planName"><th mat-header-cell *matHeaderCellDef>Plan</th><td mat-cell *matCellDef="let row">{{ row.planName }}</td></ng-container>
      <ng-container matColumnDef="status"><th mat-header-cell *matHeaderCellDef>Status</th><td mat-cell *matCellDef="let row">{{ row.status }}</td></ng-container>
      <tr mat-header-row *matHeaderRowDef="coverageColumns"></tr>
      <tr mat-row *matRowDef="let row; columns: coverageColumns"></tr>
    </table>
    <app-pager [page]="coveragePage()" [totalPages]="coveragePages()" [total]="coverageTotal()" (pageChange)="goCoverage($event)" />
    <h2>Recent checks</h2>
    <table mat-table [dataSource]="checks()">
      <ng-container matColumnDef="patientId"><th mat-header-cell *matHeaderCellDef>Patient</th><td mat-cell *matCellDef="let row">{{ row.patientId }}</td></ng-container>
      <ng-container matColumnDef="inforce"><th mat-header-cell *matHeaderCellDef>Active</th><td mat-cell *matCellDef="let row">{{ row.inforce }}</td></ng-container>
      <ng-container matColumnDef="disposition"><th mat-header-cell *matHeaderCellDef>Result</th><td mat-cell *matCellDef="let row">{{ row.disposition }}</td></ng-container>
      <tr mat-header-row *matHeaderRowDef="checkColumns"></tr>
      <tr mat-row *matRowDef="let row; columns: checkColumns"></tr>
    </table>
    <app-pager [page]="checkPage()" [totalPages]="checkPages()" [total]="checkTotal()" (pageChange)="goChecks($event)" />
  `,
  styles: [`.row { display: flex; flex-wrap: wrap; gap: 0.75rem; align-items: center; margin-bottom: 1rem; } table { width: 100%; margin-bottom: 1rem; }`]
})
export class EligibilityComponent implements OnInit {
  readonly coverages = signal<CoverageRow[]>([]);
  readonly checks = signal<EligibilityRow[]>([]);
  readonly message = signal('');
  readonly coverageColumns = ['patientId', 'payerName', 'memberId', 'planName', 'status'];
  readonly checkColumns = ['patientId', 'inforce', 'disposition'];
  readonly coveragePage = signal(0);
  readonly coveragePages = signal(0);
  readonly coverageTotal = signal(0);
  readonly checkPage = signal(0);
  readonly checkPages = signal(0);
  readonly checkTotal = signal(0);
  readonly coverageForm;
  readonly checkForm;

  constructor(fb: FormBuilder, private readonly api: ApiService) {
    this.coverageForm = fb.nonNullable.group({
      patientId: ['', Validators.required],
      payerName: ['Harborline Local Payer', Validators.required],
      memberId: ['', Validators.required],
      planName: ['Harborline Local PPO', Validators.required]
    });
    this.checkForm = fb.nonNullable.group({ patientId: ['', Validators.required] });
  }

  ngOnInit(): void {
    this.load();
  }

  load(): void {
    this.api.search<CoverageRow>('/api/coverages', { page: this.coveragePage(), size: 20 }).subscribe({
      next: (page) => {
        this.coverages.set(page.data ?? []);
        this.coverageTotal.set(page.meta?.totalElements ?? 0);
        this.coveragePages.set(page.meta?.totalPages ?? 0);
      },
      error: () => this.message.set('Coverage could not be loaded.')
    });
    this.api.search<EligibilityRow>('/api/eligibility-checks', { page: this.checkPage(), size: 20 }).subscribe({
      next: (page) => {
        this.checks.set(page.data ?? []);
        this.checkTotal.set(page.meta?.totalElements ?? 0);
        this.checkPages.set(page.meta?.totalPages ?? 0);
      },
      error: () => this.message.set('Eligibility checks could not be loaded.')
    });
  }

  goCoverage(page: number): void {
    this.coveragePage.set(page);
    this.load();
  }

  goChecks(page: number): void {
    this.checkPage.set(page);
    this.load();
  }

  saveCoverage(): void {
    const value = this.coverageForm.getRawValue();
    this.api.post('/api/coverages', { ...value, status: 'active', periodStart: new Date().toISOString().slice(0, 10) }).subscribe({
      next: () => { this.message.set('Coverage saved.'); this.load(); },
      error: (err) => this.message.set(err.error?.detail ?? 'Coverage could not be saved.')
    });
  }

  check(): void {
    this.api.post<{ disposition: string; inforce: boolean }>('/api/eligibility-checks', this.checkForm.getRawValue()).subscribe({
      next: (response) => { this.message.set(response.data.disposition); this.load(); },
      error: (err) => this.message.set(err.error?.detail ?? 'Eligibility check failed.')
    });
  }
}
