import { Component, OnInit, signal } from '@angular/core';
import { FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { MatFormFieldModule } from '@angular/material/form-field';
import { MatInputModule } from '@angular/material/input';
import { MatButtonModule } from '@angular/material/button';
import { MatTableModule } from '@angular/material/table';
import { ApiService } from '../../core/api.service';

interface AppointmentRow {
  id: string;
  patientId: string;
  practitionerId: string;
  status: string;
  start: string;
  end: string;
}

@Component({
  selector: 'app-appointments',
  imports: [ReactiveFormsModule, MatFormFieldModule, MatInputModule, MatButtonModule, MatTableModule],
  template: `
    <h1>Appointments</h1>
    <form [formGroup]="form" (ngSubmit)="schedule()" class="row">
      <mat-form-field appearance="outline"><mat-label>Patient id</mat-label><input matInput formControlName="patientId" /></mat-form-field>
      <mat-form-field appearance="outline"><mat-label>Practitioner id</mat-label><input matInput formControlName="practitionerId" /></mat-form-field>
      <mat-form-field appearance="outline"><mat-label>Start</mat-label><input matInput type="datetime-local" formControlName="start" /></mat-form-field>
      <mat-form-field appearance="outline"><mat-label>End</mat-label><input matInput type="datetime-local" formControlName="end" /></mat-form-field>
      <mat-form-field appearance="outline"><mat-label>Reason</mat-label><input matInput formControlName="description" /></mat-form-field>
      <button mat-flat-button color="primary" type="submit" [disabled]="form.invalid">Schedule</button>
    </form>
    @if (message()) { <p>{{ message() }}</p> }
    <table mat-table [dataSource]="rows()">
      <ng-container matColumnDef="id"><th mat-header-cell *matHeaderCellDef>Id</th><td mat-cell *matCellDef="let row">{{ row.id }}</td></ng-container>
      <ng-container matColumnDef="patientId"><th mat-header-cell *matHeaderCellDef>Patient</th><td mat-cell *matCellDef="let row">{{ row.patientId }}</td></ng-container>
      <ng-container matColumnDef="practitionerId"><th mat-header-cell *matHeaderCellDef>Practitioner</th><td mat-cell *matCellDef="let row">{{ row.practitionerId }}</td></ng-container>
      <ng-container matColumnDef="status"><th mat-header-cell *matHeaderCellDef>Status</th><td mat-cell *matCellDef="let row">{{ row.status }}</td></ng-container>
      <ng-container matColumnDef="start"><th mat-header-cell *matHeaderCellDef>Start</th><td mat-cell *matCellDef="let row">{{ row.start }}</td></ng-container>
      <ng-container matColumnDef="checkin"><th mat-header-cell *matHeaderCellDef></th><td mat-cell *matCellDef="let row"><button mat-button type="button" (click)="checkIn(row)">Check in</button></td></ng-container>
      <tr mat-header-row *matHeaderRowDef="columns"></tr>
      <tr mat-row *matRowDef="let row; columns: columns"></tr>
    </table>
  `,
  styles: [`.row { display: flex; flex-wrap: wrap; gap: 0.75rem; align-items: center; } table { width: 100%; margin-top: 1rem; }`]
})
export class AppointmentsComponent implements OnInit {
  readonly rows = signal<AppointmentRow[]>([]);
  readonly message = signal('');
  readonly columns = ['id', 'patientId', 'practitionerId', 'status', 'start', 'checkin'];
  readonly form;

  constructor(fb: FormBuilder, private readonly api: ApiService) {
    this.form = fb.nonNullable.group({
      patientId: ['', Validators.required],
      practitionerId: ['', Validators.required],
      start: ['', Validators.required],
      end: ['', Validators.required],
      description: ['Follow-up visit']
    });
  }

  ngOnInit(): void {
    this.load();
  }

  load(): void {
    this.api.search<AppointmentRow>('/api/appointments', { page: 0, size: 20 }).subscribe((page) => this.rows.set(page.data ?? []));
  }

  schedule(): void {
    const value = this.form.getRawValue();
    this.api.post('/api/appointments', {
      status: 'booked',
      patientId: value.patientId,
      practitionerId: value.practitionerId,
      start: new Date(value.start).toISOString(),
      end: new Date(value.end).toISOString(),
      description: value.description
    }).subscribe({
      next: () => { this.message.set('Appointment booked.'); this.load(); },
      error: (err) => this.message.set(err.error?.detail ?? 'Appointment could not be scheduled.')
    });
  }

  checkIn(row: AppointmentRow): void {
    this.api.post(`/api/appointments/${row.id}/check-in`, {}).subscribe({
      next: () => { this.message.set('Patient checked in and encounter opened.'); this.load(); },
      error: (err) => this.message.set(err.error?.detail ?? 'Check-in failed.')
    });
  }
}
