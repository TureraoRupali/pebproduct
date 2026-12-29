import { TestBed } from '@angular/core/testing';
import { of } from 'rxjs';
import { provideNoopAnimations } from '@angular/platform-browser/animations';
import { DashboardComponent } from './dashboard.component';
import { ApiService } from '../../core/api.service';
import { RealtimeService } from '../../core/realtime.service';
import { signal } from '@angular/core';

describe('DashboardComponent', () => {
  it('loads counts with forkJoin', async () => {
    const page = { data: [], meta: { page: 0, size: 1, totalElements: 4, totalPages: 4, sort: [] } };
    await TestBed.configureTestingModule({
      imports: [DashboardComponent],
      providers: [
        provideNoopAnimations(),
        {
          provide: ApiService,
          useValue: {
            searchPatients: () => of(page),
            search: () => of(page)
          }
        },
        {
          provide: RealtimeService,
          useValue: { lastEvent: signal(null), events: signal([]) }
        }
      ]
    }).compileComponents();

    const fixture = TestBed.createComponent(DashboardComponent);
    fixture.detectChanges();
    expect(fixture.componentInstance.cards().length).toBe(4);
    expect(fixture.componentInstance.cards()[0].value).toBe(4);
  });
});
