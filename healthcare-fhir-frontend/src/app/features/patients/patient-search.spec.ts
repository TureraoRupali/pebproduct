import { fakeAsync, tick } from '@angular/core/testing';
import { Subject, of } from 'rxjs';
import { patientSearchPipeline } from './patient-search';
import { ApiResponse, PatientDto } from '../../core/models';

describe('patientSearchPipeline', () => {
  it('debounces, ignores duplicates, and switches to the latest query', fakeAsync(() => {
    const query$ = new Subject<string>();
    const searched: string[] = [];
    const results: string[] = [];

    patientSearchPipeline(query$, (family) => {
      searched.push(family);
      return of({ data: [{ mrn: family } as PatientDto] } as ApiResponse<PatientDto[]>);
    }).subscribe((page) => results.push(page.data[0].mrn));

    query$.next('Oko');
    tick(299);
    query$.next('Oko');
    tick(300);
    expect(searched).toEqual(['Oko']);

    query$.next('Shah');
    tick(300);
    expect(searched).toEqual(['Oko', 'Shah']);
    expect(results).toEqual(['Oko', 'Shah']);
  }));
});
