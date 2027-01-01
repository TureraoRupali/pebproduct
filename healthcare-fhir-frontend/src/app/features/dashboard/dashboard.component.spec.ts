import { TestBed } from '@angular/core/testing';
import { signal } from '@angular/core';
import { of } from 'rxjs';
import { DashboardStore } from '../../application/dashboard.store';
import { DashboardApiService } from '../../infra/dashboard-api.service';
import { RealtimeService } from '../../core/realtime.service';

describe('DashboardStore', () => {
  it('maps backend totals and keeps an unavailable total distinct from zero', () => {
    TestBed.configureTestingModule({ providers: [
      DashboardStore,
      { provide: DashboardApiService, useValue: { load: () => of({
        patientsTotal: 4, appointmentsTotal: 0, eligibilityTotal: null, priorAuthTotal: 2,
        todaysAppointments: [], eligibility: [], priorAuth: [], connections: []
      }) } },
      { provide: RealtimeService, useValue: { lastEvent: signal(null), events: signal([]), connected: signal(false) } }
    ] });
    const store = TestBed.inject(DashboardStore);
    store.start();
    expect(store.vm().metrics.map((metric) => metric.value)).toEqual([4, 0, null, 2]);
    expect(store.vm().loading).toBeFalse();
    store.stop();
  });
});
