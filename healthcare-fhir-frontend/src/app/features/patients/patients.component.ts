import { Component, DestroyRef, OnInit, inject, signal } from '@angular/core';
import { takeUntilDestroyed } from '@angular/core/rxjs-interop';
import { FormControl, ReactiveFormsModule } from '@angular/forms';
import { RouterLink } from '@angular/router';
import { Subject } from 'rxjs';
import { MatFormFieldModule } from '@angular/material/form-field';
import { MatInputModule } from '@angular/material/input';
import { MatTableModule } from '@angular/material/table';
import { MatButtonModule } from '@angular/material/button';
import { ApiService } from '../../core/api.service';
import { PatientDto } from '../../core/models';
import { patientSearchPipeline } from './patient-search';

@Component({
  selector: 'app-patients',
  imports: [ReactiveFormsModule, RouterLink, MatFormFieldModule, MatInputModule, MatTableModule, MatButtonModule],
  template: `
    <div class="head">
      <h1>Patients</h1>
      <a mat-flat-button color="primary" routerLink="/patients/new">Register patient</a>
    </div>
    <mat-form-field appearance="outline" class="search">
      <mat-label>Family name</mat-label>
      <input matInput [formControl]="family" />
    </mat-form-field>
    <div class="table-wrap">
    <table mat-table [dataSource]="rows()">
      <ng-container matColumnDef="mrn"><th mat-header-cell *matHeaderCellDef>MRN</th><td mat-cell *matCellDef="let row">{{ row.mrn }}</td></ng-container>
      <ng-container matColumnDef="name"><th mat-header-cell *matHeaderCellDef>Name</th><td mat-cell *matCellDef="let row">{{ row.familyName }}, {{ row.givenName }}</td></ng-container>
      <ng-container matColumnDef="birthDate"><th mat-header-cell *matHeaderCellDef>Birth date</th><td mat-cell *matCellDef="let row">{{ row.birthDate }}</td></ng-container>
      <ng-container matColumnDef="gender"><th mat-header-cell *matHeaderCellDef>Gender</th><td mat-cell *matCellDef="let row">{{ row.gender }}</td></ng-container>
      <ng-container matColumnDef="open"><th mat-header-cell *matHeaderCellDef></th><td mat-cell *matCellDef="let row"><a [routerLink]="['/patients', row.id]">Chart</a></td></ng-container>
      <tr mat-header-row *matHeaderRowDef="columns"></tr>
      <tr mat-row *matRowDef="let row; columns: columns"></tr>
    </table>
    </div>
    <p>Total {{ total() }}</p>
  `,
  styles: [`.head { display: flex; flex-wrap: wrap; justify-content: space-between; align-items: center; gap: 0.75rem; } .head h1 { margin: 0; } .search { width: min(360px, 100%); } .table-wrap { overflow-x: auto; } table { width: 100%; min-width: 640px; }`]
})
export class PatientsComponent implements OnInit {
  readonly family = new FormControl('', { nonNullable: true });
  readonly rows = signal<PatientDto[]>([]);
  readonly total = signal(0);
  readonly columns = ['mrn', 'name', 'birthDate', 'gender', 'open'];
  private readonly query$ = new Subject<string>();
  private readonly destroyRef = inject(DestroyRef);

  constructor(private readonly api: ApiService) {}

  ngOnInit(): void {
    patientSearchPipeline(this.query$, (family) => this.api.searchPatients({ family, page: 0, size: 20, sort: 'family,asc' }))
      .pipe(takeUntilDestroyed(this.destroyRef))
      .subscribe((page) => {
        this.rows.set(page.data ?? []);
        this.total.set(page.meta?.totalElements ?? 0);
      });
    this.family.valueChanges.pipe(takeUntilDestroyed(this.destroyRef)).subscribe((value) => this.query$.next(value));
    this.query$.next('');
  }
}
