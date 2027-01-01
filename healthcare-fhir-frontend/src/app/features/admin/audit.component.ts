import { Component, OnInit, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { MatTableModule } from '@angular/material/table';
import { ApiService } from '../../core/api.service';
import { AuditEventDto } from '../../core/models';
import { PagerComponent } from '../../shared/pager.component';

@Component({
  selector: 'app-audit',
  imports: [FormsModule, MatTableModule, PagerComponent],
  template: `
    <h1>Audit</h1>
    <p class="note">Template-driven filter: a single independent action, not a FHIR resource form.</p>
    <form (ngSubmit)="load()" class="row">
      <label>Resource type <input name="resourceType" [(ngModel)]="resourceType" /></label>
      <label>From <input name="from" type="datetime-local" [(ngModel)]="from" /></label>
      <button type="submit">Search</button>
    </form>
    <table mat-table [dataSource]="rows()">
      <ng-container matColumnDef="occurredAt"><th mat-header-cell *matHeaderCellDef>When</th><td mat-cell *matCellDef="let row">{{ row.occurredAt }}</td></ng-container>
      <ng-container matColumnDef="action"><th mat-header-cell *matHeaderCellDef>Action</th><td mat-cell *matCellDef="let row">{{ row.action }}</td></ng-container>
      <ng-container matColumnDef="resourceType"><th mat-header-cell *matHeaderCellDef>Type</th><td mat-cell *matCellDef="let row">{{ row.resourceType }}</td></ng-container>
      <ng-container matColumnDef="resourceId"><th mat-header-cell *matHeaderCellDef>Id</th><td mat-cell *matCellDef="let row">{{ row.resourceId }}</td></ng-container>
      <ng-container matColumnDef="outcome"><th mat-header-cell *matHeaderCellDef>Outcome</th><td mat-cell *matCellDef="let row">{{ row.outcome }}</td></ng-container>
      <tr mat-header-row *matHeaderRowDef="columns"></tr>
      <tr mat-row *matRowDef="let row; columns: columns"></tr>
    </table>
    <app-pager [page]="page()" [totalPages]="totalPages()" [total]="total()" (pageChange)="goTo($event)" />
    @if (error()) { <p>{{ error() }}</p> }
  `,
  styles: [`.row { display: flex; gap: 1rem; align-items: end; margin-bottom: 1rem; } .note { color: #444; } table { width: 100%; }`]
})
export class AuditComponent implements OnInit {
  resourceType = '';
  from = '';
  readonly rows = signal<AuditEventDto[]>([]);
  readonly error = signal('');
  readonly columns = ['occurredAt', 'action', 'resourceType', 'resourceId', 'outcome'];
  readonly page = signal(0);
  readonly total = signal(0);
  readonly totalPages = signal(0);

  constructor(private readonly api: ApiService) {}

  ngOnInit(): void {
    this.load();
  }

  load(): void {
    const from = this.from ? new Date(this.from).toISOString() : undefined;
    this.api.searchAudit({ resourceType: this.resourceType, from, page: this.page(), size: 20 }).subscribe({
      next: (page) => {
        this.rows.set(page.data ?? []);
        this.total.set(page.meta?.totalElements ?? 0);
        this.totalPages.set(page.meta?.totalPages ?? 0);
        this.error.set('');
      },
      error: (err) => this.error.set(err.status === 403 ? 'Audit is limited to AUDITOR and ADMIN.' : 'Audit search failed.')
    });
  }

  goTo(page: number): void {
    this.page.set(page);
    this.load();
  }
}
