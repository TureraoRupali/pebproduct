import { Component, DestroyRef, OnInit, inject, signal } from '@angular/core';
import { takeUntilDestroyed } from '@angular/core/rxjs-interop';
import { ActivatedRoute } from '@angular/router';
import { FormControl, ReactiveFormsModule } from '@angular/forms';
import { MatFormFieldModule } from '@angular/material/form-field';
import { MatInputModule } from '@angular/material/input';
import { MatTableModule } from '@angular/material/table';
import { MatButtonModule } from '@angular/material/button';
import { RouterLink } from '@angular/router';
import { ApiService } from '../../core/api.service';
import { PagerComponent } from '../../shared/pager.component';

@Component({
  selector: 'app-clinical-list',
  imports: [ReactiveFormsModule, MatFormFieldModule, MatInputModule, MatTableModule, MatButtonModule, RouterLink, PagerComponent],
  template: `
    <div class="head">
      <h1>{{ title() }}</h1>
      @if (title() === 'Encounters') {
        <a mat-flat-button color="primary" routerLink="/encounters/new">Open encounter</a>
      }
    </div>
    <mat-form-field appearance="outline">
      <mat-label>Patient id</mat-label>
      <input matInput [formControl]="patient" (keyup.enter)="filter()" />
    </mat-form-field>
    <button type="button" (click)="filter()">Filter</button>
    @if (error()) { <p class="error" role="alert">{{ error() }}</p> }
    <table mat-table [dataSource]="rows()">
      @for (column of columns(); track column) {
        <ng-container [matColumnDef]="column">
          <th mat-header-cell *matHeaderCellDef>{{ column }}</th>
          <td mat-cell *matCellDef="let row">{{ display(row, column) }}</td>
        </ng-container>
      }
      <tr mat-header-row *matHeaderRowDef="columns()"></tr>
      <tr mat-row *matRowDef="let row; columns: columns()"></tr>
    </table>
    <app-pager [page]="page()" [totalPages]="totalPages()" [total]="total()" (pageChange)="goTo($event)" />
  `,
  styles: [`.head { display: flex; justify-content: space-between; align-items: center; } table { width: 100%; margin-top: 1rem; } .error { color: #b3261e; }`]
})
export class ClinicalListComponent implements OnInit {
  readonly patient = new FormControl('', { nonNullable: true });
  readonly title = signal('');
  readonly columns = signal<string[]>([]);
  readonly rows = signal<Record<string, unknown>[]>([]);
  readonly total = signal(0);
  readonly totalPages = signal(0);
  readonly page = signal(0);
  readonly error = signal('');
  private path = '';
  private readonly destroyRef = inject(DestroyRef);

  constructor(private readonly route: ActivatedRoute, private readonly api: ApiService) {}

  ngOnInit(): void {
    this.route.data.pipe(takeUntilDestroyed(this.destroyRef)).subscribe((data) => {
      this.path = data['path'];
      this.title.set(data['title']);
      this.columns.set(data['columns']);
      this.page.set(0);
      this.load();
    });
  }

  filter(): void {
    this.page.set(0);
    this.load();
  }

  goTo(page: number): void {
    this.page.set(page);
    this.load();
  }

  load(): void {
    this.api.search<Record<string, unknown>>(this.path, { patient: this.patient.value, page: this.page(), size: 20 }).subscribe({
      next: (page) => {
        this.rows.set(page.data ?? []);
        this.total.set(page.meta?.totalElements ?? 0);
        this.totalPages.set(page.meta?.totalPages ?? 0);
        this.error.set('');
      },
      error: () => this.error.set(this.title() + ' could not be loaded.')
    });
  }

  display(row: Record<string, unknown>, column: string): string {
    const value = row[column];
    return value == null ? '' : String(value);
  }
}
