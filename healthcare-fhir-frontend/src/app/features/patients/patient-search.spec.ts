import { fakeAsync, tick } from '@angular/core/testing';
import { Subject, of } from 'rxjs';
import { patientSearchPipeline } from './patient-search';
import { ApiResponse, PatientDto } from '../../core/models';

describe('patientSearchPipeline', () => {
  it('debounces, ignores duplicates, and switches to the latest query', fakeAsync(() => {
    const query$ = new Subject<{ family: string; page: number }>();
    const searched: string[] = [];
    const results: string[] = [];

    patientSearchPipeline(query$, (query) => {
      searched.push(query.family + ':' + query.page);
      return of({ data: [{ mrn: query.family } as PatientDto] } as ApiResponse<PatientDto[]>);
    }).subscribe((page) => results.push(page.data[0].mrn));

    query$.next({ family: 'Oko', page: 0 });
    tick(299);
    query$.next({ family: 'Oko', page: 0 });
    tick(300);
    expect(searched).toEqual(['Oko:0']);

    query$.next({ family: 'Shah', page: 0 });
    tick(300);
    expect(searched).toEqual(['Oko:0', 'Shah:0']);
    query$.next({ family: 'Shah', page: 1 });
    tick(300);
    expect(searched).toEqual(['Oko:0', 'Shah:0', 'Shah:1']);
    expect(results).toEqual(['Oko', 'Shah', 'Shah']);
  }));
});
