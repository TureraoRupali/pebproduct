import { Injectable } from '@angular/core';
import { HttpClient, HttpParams } from '@angular/common/http';
import { Observable } from 'rxjs';
import { environment } from '../../environments/environment';
import { ApiResponse, Patient, PatientSearchQuery } from '../models/patient.models';

@Injectable({ providedIn: 'root' })
export class PatientService {

  constructor(private readonly http: HttpClient) {}

  search(query: PatientSearchQuery): Observable<ApiResponse<Patient[]>> {
   
    let params = new HttpParams()
      .set('page', String(query.page))
      .set('size', String(query.size))
      .set('sort', 'family,asc');

    if (query.family.trim()) {
      params = params.set('family', query.family.trim());
    }
    return this.http.get<ApiResponse<Patient[]>>(`${environment.apiBase}/api/patients`, { params });

    // return http.get('');
  }
}
