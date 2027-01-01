import { Injectable, signal } from '@angular/core';
import { AppointmentApiService } from '../infra/appointment-api.service';
import { Appointment, AppointmentDraft } from '../domain/appointment.models';

@Injectable({ providedIn: 'root' })
export class AppointmentsStore {
  readonly rows = signal<Appointment[]>([]);
  readonly message = signal('');
  readonly error = signal('');
  readonly page = signal(0);
  readonly total = signal(0);
  readonly totalPages = signal(0);
  readonly size = 20;
  readonly date = signal('');

  constructor(private readonly api: AppointmentApiService) {}

  load(): void {
    this.api.search(this.page(), this.size, this.date() || undefined).subscribe({
      next: (result) => {
        this.rows.set(result.data ?? []);
        this.total.set(result.meta?.totalElements ?? 0);
        this.totalPages.set(result.meta?.totalPages ?? 0);
        this.error.set('');
      },
      error: () => this.error.set('Appointments could not be loaded.')
    });
  }

  setPage(page: number): void {
    this.page.set(page);
    this.load();
  }

  setDate(date: string): void {
    this.date.set(date);
    this.page.set(0);
    this.load();
  }

  schedule(draft: AppointmentDraft): void {
    this.api.schedule(draft).subscribe({
      next: () => { this.message.set('Appointment booked.'); this.load(); },
      error: (err) => this.message.set(err.error?.detail ?? 'Appointment could not be scheduled.')
    });
  }

  checkIn(id: string): void {
    this.api.checkIn(id).subscribe({
      next: () => { this.message.set('Patient checked in and encounter opened.'); this.load(); },
      error: (err) => this.message.set(err.error?.detail ?? 'Check-in failed.')
    });
  }
}
