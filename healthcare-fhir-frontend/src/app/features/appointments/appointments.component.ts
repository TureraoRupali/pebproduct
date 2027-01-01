import { Component, OnInit } from '@angular/core';
import { FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { MatFormFieldModule } from '@angular/material/form-field';
import { MatInputModule } from '@angular/material/input';
import { MatButtonModule } from '@angular/material/button';
import { MatTableModule } from '@angular/material/table';
import { AppointmentsStore } from '../../application/appointments.store';
import { Appointment } from '../../domain/appointment.models';
import { PagerComponent } from '../../shared/pager.component';

@Component({
  selector: 'app-appointments',
  imports: [ReactiveFormsModule, MatFormFieldModule, MatInputModule, MatButtonModule, MatTableModule, PagerComponent],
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
    <div class="row">
      <mat-form-field appearance="outline"><mat-label>Date</mat-label><input matInput type="date" [value]="store.date()" (change)="filterDate($event)" /></mat-form-field>
      <button mat-stroked-button type="button" (click)="store.setDate('')">All dates</button>
    </div>
    @if (store.message()) { <p>{{ store.message() }}</p> }
    @if (store.error()) { <p class="error" role="alert">{{ store.error() }}</p> }
    <table mat-table [dataSource]="store.rows()">
      <ng-container matColumnDef="id"><th mat-header-cell *matHeaderCellDef>Id</th><td mat-cell *matCellDef="let row">{{ row.id }}</td></ng-container>
      <ng-container matColumnDef="patientId"><th mat-header-cell *matHeaderCellDef>Patient</th><td mat-cell *matCellDef="let row">{{ row.patientId }}</td></ng-container>
      <ng-container matColumnDef="practitionerId"><th mat-header-cell *matHeaderCellDef>Practitioner</th><td mat-cell *matCellDef="let row">{{ row.practitionerId }}</td></ng-container>
      <ng-container matColumnDef="status"><th mat-header-cell *matHeaderCellDef>Status</th><td mat-cell *matCellDef="let row">{{ row.status }}</td></ng-container>
      <ng-container matColumnDef="start"><th mat-header-cell *matHeaderCellDef>Start</th><td mat-cell *matCellDef="let row">{{ row.start }}</td></ng-container>
      <ng-container matColumnDef="checkin"><th mat-header-cell *matHeaderCellDef></th><td mat-cell *matCellDef="let row"><button mat-button type="button" (click)="checkIn(row)">Check in</button></td></ng-container>
      <tr mat-header-row *matHeaderRowDef="columns"></tr>
      <tr mat-row *matRowDef="let row; columns: columns"></tr>
    </table>
    <app-pager [page]="store.page()" [totalPages]="store.totalPages()" [total]="store.total()" (pageChange)="store.setPage($event)" />
  `,
  styles: [`.row { display: flex; flex-wrap: wrap; gap: 0.75rem; align-items: center; } table { width: 100%; margin-top: 1rem; } .error { color: #b3261e; }`]
})
export class AppointmentsComponent implements OnInit {
  readonly columns = ['id', 'patientId', 'practitionerId', 'status', 'start', 'checkin'];
  readonly form;

  constructor(fb: FormBuilder, readonly store: AppointmentsStore) {
    this.form = fb.nonNullable.group({
      patientId: ['', Validators.required],
      practitionerId: ['', Validators.required],
      start: ['', Validators.required],
      end: ['', Validators.required],
      description: ['Follow-up visit']
    });
  }

  ngOnInit(): void {
    this.store.load();
  }

  schedule(): void {
    this.store.schedule(this.form.getRawValue());
  }

  checkIn(row: Appointment): void {
    this.store.checkIn(row.id);
  }

  filterDate(event: Event): void {
    this.store.setDate((event.target as HTMLInputElement).value);
  }
}
