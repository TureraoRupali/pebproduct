import { TestBed } from '@angular/core/testing';
import { provideRouter } from '@angular/router';
import { DashboardViewComponent, DashboardViewState } from './dashboard-view.component';

const sampleState: DashboardViewState = {
  status: '',
  metrics: [
    { label: 'Total patients', value: 4, hint: 'View list →', route: '/patients' },
    { label: 'Female', value: 3, hint: 'Sample count' },
    { label: 'Male', value: 1, hint: 'Sample count' },
    { label: 'New this week', value: 1, hint: 'Recently registered' }
  ],
  patients: [
    { mrn: 'HL-1001', name: 'Asha Rao', birthDate: '1992-04-18', gender: 'female' }
  ],
  notes: [
    { title: 'Dumb draws the screen', detail: 'The view receives input and shows it' }
  ]
};

describe('DashboardViewComponent', () => {
  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [DashboardViewComponent],
      providers: [provideRouter([])]
    }).compileComponents();
  });

  it('draws patients from input', () => {
    const fixture = TestBed.createComponent(DashboardViewComponent);
    fixture.componentRef.setInput('state', sampleState);
    fixture.detectChanges();
    const compiled = fixture.nativeElement as HTMLElement;
    expect(compiled.querySelectorAll('.metric').length).toBe(4);
    expect(compiled.textContent).toContain('Asha Rao');
  });

  it('emits refreshRequested when Refresh is clicked', () => {
    const fixture = TestBed.createComponent(DashboardViewComponent);
    fixture.componentRef.setInput('state', sampleState);
    fixture.detectChanges();
    let emitted = false;
    fixture.componentInstance.refreshRequested.subscribe(() => {
      emitted = true;
    });
    (fixture.nativeElement.querySelector('.refresh') as HTMLButtonElement).click();
    expect(emitted).toBeTrue();
  });
});
