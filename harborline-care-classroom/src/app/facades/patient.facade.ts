import { Injectable, signal } from '@angular/core';
import { PatientService } from '../services/patient.service';
import { Patient, PatientSearchState } from '../models/patient.models';

const PAGE_SIZE = 20;

@Injectable({ providedIn: 'root' })
export class PatientFacade {
  readonly family = signal('');
  readonly page = signal(0);
  readonly rows = signal<Patient[]>([]);
  readonly total = signal(0);
  readonly totalPages = signal(0);
  readonly loading = signal(false);
  readonly error = signal('');

  constructor(private readonly patients: PatientService) {}

  state(): PatientSearchState {
    return {
      family: this.family(),
      page: this.page(),
      rows: this.rows(),
      total: this.total(),
      totalPages: this.totalPages(),
      loading: this.loading(),
      error: this.error()
    };
  }

  search(family: string, page = 0): void {
    this.family.set(family);
    this.page.set(page);
    this.loading.set(true);
    this.error.set('');
    this.patients.search({ family, page, size: PAGE_SIZE }).subscribe({
      next: (response) => {
        this.rows.set(response.data ?? []);
        this.total.set(response.meta?.totalElements ?? response.data?.length ?? 0);
        this.totalPages.set(response.meta?.totalPages ?? 1);
        this.loading.set(false);
      },
      error: () => {
        this.rows.set([]);
        this.total.set(0);
        this.totalPages.set(0);
        this.loading.set(false);
        this.error.set('Patients could not be loaded. Check sign-in and the backend.');
      }
    });
  }
}
