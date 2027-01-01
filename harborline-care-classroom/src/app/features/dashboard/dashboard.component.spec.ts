import { TestBed } from '@angular/core/testing';
import { provideRouter } from '@angular/router';
import { DashboardComponent } from './dashboard.component';

describe('DashboardComponent', () => {
  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [DashboardComponent],
      providers: [provideRouter([])]
    }).compileComponents();
  });

  it('renders the patient dashboard through the dumb view', () => {
    const fixture = TestBed.createComponent(DashboardComponent);
    fixture.detectChanges();
    const compiled = fixture.nativeElement as HTMLElement;
    expect(compiled.querySelector('h1')?.textContent).toContain('Patient dashboard');
    expect(compiled.querySelectorAll('.metric').length).toBe(4);
    expect(compiled.textContent).toContain('Recent patients');
    expect(compiled.textContent).toContain('Asha Rao');
  });

  it('handles refresh from the dumb view', () => {
    const fixture = TestBed.createComponent(DashboardComponent);
    fixture.detectChanges();
    const button = fixture.nativeElement.querySelector('.refresh') as HTMLButtonElement;
    button.click();
    fixture.detectChanges();
    expect(fixture.nativeElement.textContent).toContain('Sample patients reloaded');
  });
});
