import { ChangeDetectionStrategy, Component, input, output } from '@angular/core';
import { DatePipe } from '@angular/common';
import { RouterLink } from '@angular/router';
import { DashboardState } from '../../domain/dashboard.models';

@Component({
  selector: 'app-dashboard-view',
  imports: [DatePipe, RouterLink],
  templateUrl: './dashboard-view.component.html',
  styleUrl: './dashboard-view.component.scss',
  changeDetection: ChangeDetectionStrategy.OnPush
})
export class DashboardViewComponent {
  readonly state = input.required<DashboardState>();
  readonly refreshRequested = output<void>();
  readonly checkInRequested = output<string>();
  readonly today = new Date();

  todaysAppointments() {
    return this.state().appointments.slice(0, 8);
  }

  eligibleCount() { return this.state().eligibility.filter((row) => row.inforce).length; }
}
