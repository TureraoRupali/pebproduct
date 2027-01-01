import { Observable } from 'rxjs';
import { debounceTime, distinctUntilChanged, switchMap } from 'rxjs/operators';
import { ApiResponse, PatientDto } from '../../core/models';

export interface PatientSearchQuery {
  family: string;
  page: number;
}

export function patientSearchPipeline(
  query$: Observable<PatientSearchQuery>,
  search: (query: PatientSearchQuery) => Observable<ApiResponse<PatientDto[]>>
): Observable<ApiResponse<PatientDto[]>> {
  return query$.pipe(
    debounceTime(300),
    distinctUntilChanged((left, right) => left.family === right.family && left.page === right.page),
    switchMap((query) => search(query))
  );
}
