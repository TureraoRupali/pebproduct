import { Observable } from 'rxjs';
import { debounceTime, distinctUntilChanged, switchMap } from 'rxjs/operators';
import { ApiResponse, PatientDto } from '../../core/models';

export function patientSearchPipeline(
  query$: Observable<string>,
  search: (family: string) => Observable<ApiResponse<PatientDto[]>>
): Observable<ApiResponse<PatientDto[]>> {
  return query$.pipe(
    debounceTime(300),
    distinctUntilChanged(),
    switchMap((family) => search(family))
  );
}
