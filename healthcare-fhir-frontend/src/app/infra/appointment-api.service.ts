import { Injectable } from '@angular/core';
import { ApiService } from '../core/api.service';
import { Appointment, AppointmentDraft } from '../domain/appointment.models';

@Injectable({ providedIn: 'root' })
export class AppointmentApiService {
  constructor(private readonly api: ApiService) {}

  search(page: number, size: number, date?: string) {
    return this.api.search<Appointment>('/api/appointments', { page, size, date, sort: 'date,asc' });
  }

  schedule(draft: AppointmentDraft) {
    return this.api.post<Appointment>('/api/appointments', {
      status: 'booked',
      patientId: draft.patientId,
      practitionerId: draft.practitionerId,
      start: new Date(draft.start).toISOString(),
      end: new Date(draft.end).toISOString(),
      description: draft.description
    });
  }

  checkIn(id: string) {
    return this.api.post(`/api/appointments/${encodeURIComponent(id)}/check-in`, {});
  }
}
