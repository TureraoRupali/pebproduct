import { Injectable, computed, inject, signal } from '@angular/core';
import { toObservable } from '@angular/core/rxjs-interop';
import { Subject, Subscription, catchError, debounceTime, filter, map, merge, of, startWith, switchMap, timer } from 'rxjs';
import { DashboardApiService } from '../infra/dashboard-api.service';
import { DashboardOverview, DashboardState } from '../domain/dashboard.models';
import { RealtimeService } from '../core/realtime.service';

const initial: DashboardState = {
  loading: true, error: null, metrics: [], appointments: [], eligibility: [],
  priorAuth: [], connections: [], events: [], connected: false, updatedAt: null
};

@Injectable({ providedIn: 'root' })
export class DashboardStore {
  private readonly api = inject(DashboardApiService);
  private readonly realtime = inject(RealtimeService);
  private readonly state = signal<DashboardState>(initial);
  private readonly refreshRequested = new Subject<void>();
  private readonly lastEvent$ = toObservable(this.realtime.lastEvent);
  private session?: Subscription;
  readonly vm = computed(() => ({ ...this.state(), events: this.realtime.events(), connected: this.realtime.connected() }));

  start(): void {
    this.stop();
    this.session = merge(
      this.refreshRequested.pipe(startWith(undefined)),
      timer(30000, 30000),
      this.lastEvent$.pipe(filter((event) => !!event), debounceTime(400))
    ).pipe(
      switchMap(() => {
        this.patch({ loading: true, error: null });
        return this.api.load().pipe(
          map((result) => ({ result, error: null as string | null })),
          catchError(() => of({ result: null, error: 'Dashboard data could not be loaded.' }))
        );
      })
    ).subscribe(({ result, error }) => {
      if (!result) { this.patch({ loading: false, error }); return; }
      this.patch(this.fromOverview(result));
    });
  }

  stop(): void {
    this.session?.unsubscribe();
    this.session = undefined;
  }

  refresh(): void { this.refreshRequested.next(); }

  checkIn(id: string): void {
    this.api.checkIn(id).subscribe({
      next: () => this.refresh(),
      error: () => this.patch({ error: 'Check-in failed. Please try again.' })
    });
  }

  private fromOverview(result: DashboardOverview): Partial<DashboardState> {
    return {
      loading: false, error: null, updatedAt: new Date(),
      metrics: [
        { label: 'Active patients', value: result.patientsTotal ?? null, route: '/patients' },
        { label: 'Appointments', value: result.appointmentsTotal ?? null, route: '/appointments' },
        { label: 'Eligibility checks', value: result.eligibilityTotal ?? null, route: '/eligibility' },
        { label: 'Prior auth requests', value: result.priorAuthTotal ?? null, route: '/prior-auth' }
      ],
      appointments: result.todaysAppointments ?? [],
      eligibility: result.eligibility ?? [],
      priorAuth: result.priorAuth ?? [],
      connections: result.connections ?? []
    };
  }

  private patch(partial: Partial<DashboardState>): void { this.state.update((current) => ({ ...current, ...partial })); }
}
