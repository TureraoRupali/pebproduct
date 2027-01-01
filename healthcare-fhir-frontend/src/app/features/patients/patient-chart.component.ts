import { Component, OnInit, signal } from '@angular/core';
import { ActivatedRoute } from '@angular/router';
import { forkJoin } from 'rxjs';
import { MatCardModule } from '@angular/material/card';
import { ApiService } from '../../core/api.service';
import { PatientDto } from '../../core/models';

@Component({
  selector: 'app-patient-chart',
  imports: [MatCardModule],
  template: `
    @if (error()) { <p class="error" role="alert">{{ error() }}</p> }
    @if (patient(); as p) {
      <h1>{{ p.familyName }}, {{ p.givenName }}</h1>
      <p>MRN {{ p.mrn }} · {{ p.birthDate }} · {{ p.gender }}</p>
      <div class="grid">
        @for (panel of panels(); track panel.title) {
          <mat-card>
            <mat-card-header><mat-card-title>{{ panel.title }} ({{ panel.count }})</mat-card-title></mat-card-header>
            <mat-card-content>
              @for (row of panel.rows; track row) { <p>{{ row }}</p> }
            </mat-card-content>
          </mat-card>
        }
      </div>
    }
  `,
  styles: [`.grid { display: grid; grid-template-columns: repeat(auto-fit, minmax(240px, 1fr)); gap: 1rem; } .error { color: #b3261e; }`]
})
export class PatientChartComponent implements OnInit {
  readonly patient = signal<PatientDto | null>(null);
  readonly panels = signal<{ title: string; count: number; rows: string[] }[]>([]);
  readonly error = signal('');

  constructor(private readonly route: ActivatedRoute, private readonly api: ApiService) {}

  ngOnInit(): void {
    const id = this.route.snapshot.paramMap.get('id') ?? '';
    this.api.getPatient(id).subscribe({
      next: (response) => this.patient.set(response.data),
      error: () => this.error.set('Patient chart could not be loaded.')
    });
    forkJoin({
      encounters: this.api.search<Record<string, string>>('/api/encounters', { patient: id, page: 0, size: 5 }),
      observations: this.api.search<Record<string, string>>('/api/observations', { patient: id, page: 0, size: 5 }),
      conditions: this.api.search<Record<string, string>>('/api/conditions', { patient: id, page: 0, size: 5 }),
      medications: this.api.search<Record<string, string>>('/api/medication-requests', { patient: id, page: 0, size: 5 })
    }).subscribe({
      next: (result) => {
        this.panels.set([
          this.panel('Encounters', result.encounters, (row) => `${row['status']} ${row['classCode'] ?? ''}`),
          this.panel('Observations', result.observations, (row) => `${row['status']} ${row['category'] ?? ''}`),
          this.panel('Conditions', result.conditions, (row) => `${row['clinicalStatus']}`),
          this.panel('Medications', result.medications, (row) => `${row['status']} ${row['intent'] ?? ''}`)
        ]);
      },
      error: () => this.error.set('Clinical history could not be loaded.')
    });
  }

  private panel(
    title: string,
    page: { data?: Record<string, string>[]; meta?: { totalElements: number } },
    label: (row: Record<string, string>) => string
  ) {
    const rows = page.data ?? [];
    return { title, count: page.meta?.totalElements ?? rows.length, rows: rows.map(label) };
  }
}
