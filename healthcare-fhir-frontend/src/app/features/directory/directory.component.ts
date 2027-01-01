import { Component, OnInit, signal } from '@angular/core';
import { ActivatedRoute } from '@angular/router';
import { FormControl, ReactiveFormsModule } from '@angular/forms';
import { MatFormFieldModule } from '@angular/material/form-field';
import { MatInputModule } from '@angular/material/input';
import { MatTableModule } from '@angular/material/table';
import { ApiService } from '../../core/api.service';
import { PagerComponent } from '../../shared/pager.component';

@Component({
  selector: 'app-directory',
  imports: [ReactiveFormsModule, MatFormFieldModule, MatInputModule, MatTableModule, PagerComponent],
  template: `
    <h1>{{ title() }}</h1>
    <mat-form-field appearance="outline">
      <mat-label>Name</mat-label>
      <input matInput [formControl]="name" (keyup.enter)="filter()" />
    </mat-form-field>
    <button type="button" (click)="filter()">Search</button>
    @if (error()) { <p class="error" role="alert">{{ error() }}</p> }
    <table mat-table [dataSource]="rows()">
      @for (column of columns(); track column) {
        <ng-container [matColumnDef]="column">
          <th mat-header-cell *matHeaderCellDef>{{ column }}</th>
          <td mat-cell *matCellDef="let row">{{ row[column] }}</td>
        </ng-container>
      }
      <tr mat-header-row *matHeaderRowDef="columns()"></tr>
      <tr mat-row *matRowDef="let row; columns: columns()"></tr>
    </table>
    <app-pager [page]="page()" [totalPages]="totalPages()" [total]="total()" (pageChange)="goTo($event)" />
  `,
  styles: [`table { width: 100%; margin-top: 1rem; } .error { color: #b3261e; }`]
})
export class DirectoryComponent implements OnInit {
  readonly name = new FormControl('', { nonNullable: true });
  readonly title = signal('Directory');
  readonly columns = signal<string[]>([]);
  readonly rows = signal<Record<string, string>[]>([]);
  readonly page = signal(0);
  readonly total = signal(0);
  readonly totalPages = signal(0);
  readonly error = signal('');
  private kind = 'practitioners';

  constructor(private readonly route: ActivatedRoute, private readonly api: ApiService) {}

  ngOnInit(): void {
    this.kind = this.route.snapshot.data['kind'];
    this.title.set(this.kind === 'organizations' ? 'Organizations' : 'Practitioners');
    this.columns.set(this.kind === 'organizations' ? ['name', 'npi', 'phone'] : ['familyName', 'givenName', 'npi', 'phone']);
    this.load();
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
    const query = { name: this.name.value, page: this.page(), size: 20 };
    const handle = {
      next: (page: { data?: unknown[]; meta?: { totalElements: number; totalPages: number } }) => {
        this.rows.set((page.data ?? []) as Record<string, string>[]);
        this.total.set(page.meta?.totalElements ?? 0);
        this.totalPages.set(page.meta?.totalPages ?? 0);
        this.error.set('');
      },
      error: () => this.error.set(this.title() + ' could not be loaded.')
    };
    if (this.kind === 'organizations') {
      this.api.searchOrganizations(query).subscribe(handle);
      return;
    }
    this.api.searchPractitioners(query).subscribe(handle);
  }
}
