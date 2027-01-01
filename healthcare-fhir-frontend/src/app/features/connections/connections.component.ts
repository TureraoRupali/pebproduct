import { Component, OnInit, signal } from '@angular/core';
import { FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { MatFormFieldModule } from '@angular/material/form-field';
import { MatInputModule } from '@angular/material/input';
import { MatSelectModule } from '@angular/material/select';
import { MatButtonModule } from '@angular/material/button';
import { MatTableModule } from '@angular/material/table';
import { ApiService } from '../../core/api.service';
import { ConnectionResponse } from '../../core/models';

@Component({
  selector: 'app-connections',
  imports: [ReactiveFormsModule, MatFormFieldModule, MatInputModule, MatSelectModule, MatButtonModule, MatTableModule],
  template: `
    <h1>SMART connections</h1>
    <p>Register an Epic or Oracle Health FHIR server, then start a standalone launch.</p>
    <form [formGroup]="form" (ngSubmit)="save()" class="row">
      <mat-form-field appearance="outline">
        <mat-label>Vendor</mat-label>
        <mat-select formControlName="vendor">
          <mat-option value="epic">epic</mat-option>
          <mat-option value="oracle-health">oracle-health</mat-option>
        </mat-select>
      </mat-form-field>
      <mat-form-field appearance="outline"><mat-label>Display name</mat-label><input matInput formControlName="displayName" /></mat-form-field>
      <mat-form-field appearance="outline"><mat-label>Issuer</mat-label><input matInput formControlName="issuer" /></mat-form-field>
      <mat-form-field appearance="outline"><mat-label>FHIR base</mat-label><input matInput formControlName="fhirBaseUrl" /></mat-form-field>
      <mat-form-field appearance="outline"><mat-label>Client id</mat-label><input matInput formControlName="clientId" /></mat-form-field>
      <button mat-flat-button color="primary" type="submit" [disabled]="form.invalid">Register</button>
    </form>
    <table mat-table [dataSource]="rows()">
      <ng-container matColumnDef="displayName"><th mat-header-cell *matHeaderCellDef>Name</th><td mat-cell *matCellDef="let row">{{ row.displayName }}</td></ng-container>
      <ng-container matColumnDef="vendor"><th mat-header-cell *matHeaderCellDef>Vendor</th><td mat-cell *matCellDef="let row">{{ row.vendor }}</td></ng-container>
      <ng-container matColumnDef="status"><th mat-header-cell *matHeaderCellDef>Status</th><td mat-cell *matCellDef="let row">{{ row.status }}</td></ng-container>
      <ng-container matColumnDef="launch"><th mat-header-cell *matHeaderCellDef></th><td mat-cell *matCellDef="let row"><button mat-button type="button" (click)="launch(row)">Launch</button></td></ng-container>
      <tr mat-header-row *matHeaderRowDef="columns"></tr>
      <tr mat-row *matRowDef="let row; columns: columns"></tr>
    </table>
    @if (message()) { <p>{{ message() }}</p> }
  `,
  styles: [`.row { display: flex; flex-wrap: wrap; gap: 0.75rem; align-items: center; } table { width: 100%; margin-top: 1rem; }`]
})
export class ConnectionsComponent implements OnInit {
  readonly rows = signal<ConnectionResponse[]>([]);
  readonly message = signal('');
  readonly columns = ['displayName', 'vendor', 'status', 'launch'];
  readonly form;

  constructor(fb: FormBuilder, private readonly api: ApiService) {
    this.form = fb.nonNullable.group({
      vendor: ['epic', Validators.required],
      displayName: ['', Validators.required],
      issuer: ['', Validators.required],
      fhirBaseUrl: ['', Validators.required],
      clientId: ['', Validators.required]
    });
  }

  ngOnInit(): void {
    this.reload();
  }

  save(): void {
    this.api.createConnection(this.form.getRawValue()).subscribe({
      next: () => { this.form.reset({ vendor: 'epic', displayName: '', issuer: '', fhirBaseUrl: '', clientId: '' }); this.reload(); },
      error: (err) => this.message.set(err.error?.detail ?? 'Connection could not be saved.')
    });
  }

  launch(row: ConnectionResponse): void {
    this.api.startLaunch({ connectionId: row.id, launchStyle: 'standalone' }).subscribe({
      next: (response) => { window.location.href = response.data.authorizationUrl; },
      error: (err) => this.message.set(err.error?.detail ?? 'Launch could not start. The EHR must be reachable.')
    });
  }

  private reload(): void {
    this.api.listConnections().subscribe({
      next: (response) => this.rows.set(response.data ?? []),
      error: () => this.message.set('Connections could not be loaded.')
    });
  }
}
