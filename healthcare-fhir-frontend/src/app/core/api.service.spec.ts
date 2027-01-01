import { TestBed } from '@angular/core/testing';
import { provideHttpClient } from '@angular/common/http';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { ApiService } from './api.service';

describe('ApiService', () => {
  let api: ApiService;
  let httpMock: HttpTestingController;

  beforeEach(() => {
    TestBed.configureTestingModule({
      providers: [ApiService, provideHttpClient(), provideHttpClientTesting()]
    });
    api = TestBed.inject(ApiService);
    httpMock = TestBed.inject(HttpTestingController);
  });

  afterEach(() => httpMock.verify());

  it('searches patients with paging parameters', () => {
    api.searchPatients({ family: 'Okonkwo', page: 0, size: 20 }).subscribe();
    const req = httpMock.expectOne((request) => request.url === 'http://localhost:9090/api/patients');
    expect(req.request.params.get('family')).toBe('Okonkwo');
    expect(req.request.params.get('size')).toBe('20');
    req.flush({ data: [], meta: { page: 0, size: 20, totalElements: 0, totalPages: 0, sort: [] } });
  });
});
