import { TestBed } from '@angular/core/testing';
import { provideHttpClient } from '@angular/common/http';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { PatientService } from './patient.service';

describe('PatientService', () => {
  let service: PatientService;
  let http: HttpTestingController;

  beforeEach(() => {
    TestBed.configureTestingModule({
      providers: [PatientService, provideHttpClient(), provideHttpClientTesting()]
    });
    service = TestBed.inject(PatientService);
    http = TestBed.inject(HttpTestingController);
  });

  afterEach(() => http.verify());

  it('searches patients by family name', () => {
    service.search({ family: 'Okonkwo', page: 0, size: 20 }).subscribe();
    const req = http.expectOne((request) => request.url === 'http://localhost:9090/api/patients');
    expect(req.request.params.get('family')).toBe('Okonkwo');
    expect(req.request.params.get('page')).toBe('0');
    expect(req.request.params.get('sort')).toBe('family,asc');
    req.flush({ data: [], meta: { page: 0, size: 20, totalElements: 0, totalPages: 0, sort: ['family,asc'] } });
  });
});
