import { Injectable } from '@angular/core';
import { map } from 'rxjs';
import { ApiService } from '../core/api.service';
import { DashboardOverview } from '../domain/dashboard.models';

@Injectable({ providedIn: 'root' })
export class DashboardApiService {
  constructor(private readonly api: ApiService) {}

  load() {
    return this.api.get<DashboardOverview>('/api/dashboard/overview').pipe(
      map((response) => response.data)
    );
  }

  checkIn(id: string) {
    return this.api.post(`/api/appointments/${encodeURIComponent(id)}/check-in`, {});
  }
}
