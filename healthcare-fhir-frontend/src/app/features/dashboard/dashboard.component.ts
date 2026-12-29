import { Component, OnInit, effect, signal } from '@angular/core';
import { forkJoin } from 'rxjs';
import { MatCardModule } from '@angular/material/card';
import { ApiService } from '../../core/api.service';
import { RealtimeService } from '../../core/realtime.service';

@Component({
  selector: 'app-dashboard',
  imports: [MatCardModule],
  template: `
    <h1>Dashboard</h1>
    <div class="cards">
      @for (card of cards(); track card.label) {
        <mat-card>
          <mat-card-header><mat-card-title>{{ card.label }}</mat-card-title></mat-card-header>
          <mat-card-content><p class="count">{{ card.value }}</p></mat-card-content>
        </mat-card>
      }
    </div>
    <h2>Live FHIR changes</h2>
    @if (realtime.events().length === 0) {
      <p>Waiting for patient, encounter, appointment, eligibility, or prior-auth updates.</p>
    } @else {
      <ul>
        @for (event of realtime.events(); track event.occurredAt + event.resourceType + event.id) {
          <li>{{ event.occurredAt }} · {{ event.action }} {{ event.resourceType }} {{ event.id }}</li>
        }
      </ul>
    }
  `,
  styles: [`.cards { display: grid; grid-template-columns: repeat(auto-fit, minmax(180px, 1fr)); gap: 1rem; } .count { font-size: 2rem; margin: 0; }`]
})
export class DashboardComponent implements OnInit {
  readonly cards = signal<{ label: string; value: number }[]>([]);

  constructor(private readonly api: ApiService, readonly realtime: RealtimeService) {
    effect(() => {
      if (this.realtime.lastEvent()) {
        this.refresh();
      }
    });
  }

  ngOnInit(): void {
    this.refresh();
  }

  private refresh(): void {
    forkJoin({
      patients: this.api.searchPatients({ page: 0, size: 1 }),
      encounters: this.api.search('/api/encounters', { page: 0, size: 1 }),
      observations: this.api.search('/api/observations', { page: 0, size: 1 }),
      appointments: this.api.search('/api/appointments', { page: 0, size: 1 })
    }).subscribe({
      next: (result) => {
        this.cards.set([
          { label: 'Patients', value: result.patients.meta?.totalElements ?? 0 },
          { label: 'Encounters', value: result.encounters.meta?.totalElements ?? 0 },
          { label: 'Observations', value: result.observations.meta?.totalElements ?? 0 },
          { label: 'Appointments', value: result.appointments.meta?.totalElements ?? 0 }
        ]);
      },
      error: () => this.cards.set([])
    });
  }
}
