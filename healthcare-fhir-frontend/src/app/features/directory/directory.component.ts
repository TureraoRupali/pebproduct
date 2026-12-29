import { Component, OnInit, signal } from '@angular/core';
import { ActivatedRoute } from '@angular/router';
import { FormControl, ReactiveFormsModule } from '@angular/forms';
import { MatFormFieldModule } from '@angular/material/form-field';
import { MatInputModule } from '@angular/material/input';
import { MatTableModule } from '@angular/material/table';
import { ApiService } from '../../core/api.service';

@Component({
  selector: 'app-directory',
  imports: [ReactiveFormsModule, MatFormFieldModule, MatInputModule, MatTableModule],
  template: `
    <h1>{{ title() }}</h1>
    <mat-form-field appearance="outline">
      <mat-label>Name</mat-label>
      <input matInput [formControl]="name" (keyup.enter)="load()" />
    </mat-form-field>
    <button type="button" (click)="load()">Search</button>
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
  `,
  styles: [`table { width: 100%; margin-top: 1rem; }`]
})
export class DirectoryComponent implements OnInit {
  readonly name = new FormControl('', { nonNullable: true });
  readonly title = signal('Directory');
  readonly columns = signal<string[]>([]);
  readonly rows = signal<Record<string, string>[]>([]);
  private kind = 'practitioners';

  constructor(private readonly route: ActivatedRoute, private readonly api: ApiService) {}

  ngOnInit(): void {
    this.kind = this.route.snapshot.data['kind'];
    this.title.set(this.kind === 'organizations' ? 'Organizations' : 'Practitioners');
    this.columns.set(this.kind === 'organizations' ? ['name', 'npi', 'phone'] : ['familyName', 'givenName', 'npi', 'phone']);
    this.load();
  }

  load(): void {
    const query = { name: this.name.value, page: 0, size: 20 };
    if (this.kind === 'organizations') {
      this.api.searchOrganizations(query).subscribe((page) => {
        this.rows.set((page.data ?? []) as unknown as Record<string, string>[]);
      });
      return;
    }
    this.api.searchPractitioners(query).subscribe((page) => {
      this.rows.set((page.data ?? []) as unknown as Record<string, string>[]);
    });
  }
}
