import { Component } from '@angular/core';
import { DashboardViewComponent, DashboardViewState } from './dashboard-view.component';

@Component({
  selector: 'app-dashboard',
  imports: [DashboardViewComponent],
  template: `
    <app-dashboard-view
      [state]="state"
      (refreshRequested)="onRefresh()" />
  `
})
export class DashboardComponent {
  state: DashboardViewState = {
    status: '',
    metrics: [
      { label: 'Total patients', value: 4, hint: 'View list →', route: '/patients' },
      { label: 'Female', value: 3, hint: 'Sample count' },
      { label: 'Male', value: 1, hint: 'Sample count' },
      { label: 'New this week', value: 1, hint: 'Recently registered' }
    ],
    patients: [
      { mrn: 'HL-1001', name: 'Asha Rao', birthDate: '1992-04-18', gender: 'female' },
      { mrn: 'HL-1002', name: 'James Okonkwo', birthDate: '1958-04-02', gender: 'male' },
      { mrn: 'HL-1003', name: 'Nora Hale', birthDate: '1984-06-12', gender: 'female' },
      { mrn: 'HL-1004', name: 'Linh Nguyen', birthDate: '1988-04-12', gender: 'female' }
    ],
    notes: [
      { title: 'Smart holds the data', detail: 'Sample patients live in the container' },
      { title: 'Dumb draws the screen', detail: 'The view receives input and shows it' },
      { title: 'Refresh is an event', detail: 'The button tells the smart component' }
    ]
  };

  onRefresh(): void {
    this.state = {
      ...this.state,
      status: 'Sample patients reloaded. The server comes in a later session.'
    };
  }
}
