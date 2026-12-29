import { Injectable } from '@angular/core';
import { HttpClient, HttpParams } from '@angular/common/http';
import { Observable } from 'rxjs';
import { environment } from '../../environments/environment';
import {
  ApiResponse,
  AuditEventDto,
  ConnectionResponse,
  OrganizationDto,
  PatientDto,
  PractitionerDto
} from './models';

@Injectable({ providedIn: 'root' })
export class ApiService {
  constructor(private readonly http: HttpClient) {}

  search<T>(path: string, query: Record<string, string | number | undefined> = {}): Observable<ApiResponse<T[]>> {
    let params = new HttpParams();
    Object.entries(query).forEach(([key, value]) => {
      if (value !== undefined && value !== '') {
        params = params.set(key, String(value));
      }
    });
    return this.http.get<ApiResponse<T[]>>(`${environment.apiBase}${path}`, { params });
  }

  get<T>(path: string): Observable<ApiResponse<T>> {
    return this.http.get<ApiResponse<T>>(`${environment.apiBase}${path}`);
  }

  post<T>(path: string, body: unknown): Observable<ApiResponse<T>> {
    return this.http.post<ApiResponse<T>>(`${environment.apiBase}${path}`, body);
  }

  put<T>(path: string, body: unknown): Observable<ApiResponse<T>> {
    return this.http.put<ApiResponse<T>>(`${environment.apiBase}${path}`, body);
  }

  searchPatients(query: Record<string, string | number | undefined>): Observable<ApiResponse<PatientDto[]>> {
    return this.search<PatientDto>('/api/patients', query);
  }

  createPatient(body: PatientDto): Observable<ApiResponse<PatientDto>> {
    return this.post<PatientDto>('/api/patients', body);
  }

  getPatient(id: string): Observable<ApiResponse<PatientDto>> {
    return this.get<PatientDto>(`/api/patients/${id}`);
  }

  searchPractitioners(query: Record<string, string | number | undefined>): Observable<ApiResponse<PractitionerDto[]>> {
    return this.search<PractitionerDto>('/api/practitioners', query);
  }

  searchOrganizations(query: Record<string, string | number | undefined>): Observable<ApiResponse<OrganizationDto[]>> {
    return this.search<OrganizationDto>('/api/organizations', query);
  }

  listConnections(): Observable<ApiResponse<ConnectionResponse[]>> {
    return this.get<ConnectionResponse[]>('/api/smart/connections');
  }

  createConnection(body: unknown): Observable<ApiResponse<ConnectionResponse>> {
    return this.post<ConnectionResponse>('/api/smart/connections', body);
  }

  startLaunch(body: unknown): Observable<ApiResponse<{ authorizationUrl: string; state: string }>> {
    return this.post<{ authorizationUrl: string; state: string }>('/api/smart/launches', body);
  }

  searchAudit(query: Record<string, string | number | undefined>): Observable<ApiResponse<AuditEventDto[]>> {
    return this.search<AuditEventDto>('/api/audit-events', query);
  }
}
