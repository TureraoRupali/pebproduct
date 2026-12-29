import { TestBed } from '@angular/core/testing';
import { HttpClient, provideHttpClient, withInterceptors } from '@angular/common/http';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { authInterceptor } from './auth.interceptor';
import { AuthService } from './auth.service';

describe('authInterceptor', () => {
  let http: HttpClient;
  let httpMock: HttpTestingController;

  beforeEach(() => {
    TestBed.configureTestingModule({
      providers: [
        provideHttpClient(withInterceptors([authInterceptor])),
        provideHttpClientTesting(),
        { provide: AuthService, useValue: { accessToken: () => 'test-token', refresh: async () => false } }
      ]
    });
    http = TestBed.inject(HttpClient);
    httpMock = TestBed.inject(HttpTestingController);
  });

  afterEach(() => httpMock.verify());

  it('attaches the bearer token to API calls', () => {
    http.get('/api/patients').subscribe();
    const req = httpMock.expectOne('/api/patients');
    expect(req.request.headers.get('Authorization')).toBe('Bearer test-token');
    req.flush({ data: [] });
  });

  it('leaves the Keycloak token call unauthenticated by the interceptor', () => {
    http.post('http://localhost:8180/realms/harborline/protocol/openid-connect/token', {}).subscribe();
    const req = httpMock.expectOne('http://localhost:8180/realms/harborline/protocol/openid-connect/token');
    expect(req.request.headers.has('Authorization')).toBeFalse();
    req.flush({});
  });
});
