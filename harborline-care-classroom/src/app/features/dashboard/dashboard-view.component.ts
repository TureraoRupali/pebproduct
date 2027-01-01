import { Component, input, output } from '@angular/core';
import { RouterLink } from '@angular/router';

export interface DashboardViewState {
  status: string;
  metrics: { label: string; value: number; hint: string; route?: string }[];
  patients: { mrn: string; name: string; birthDate: string; gender: string }[];
  notes: { title: string; detail: string }[];
}

@Component({
  selector: 'app-dashboard-view',
  imports: [RouterLink],
  templateUrl: './dashboard-view.component.html',
  styleUrl: './dashboard-view.component.scss'
})
export class DashboardViewComponent {
  readonly state = input.required<DashboardViewState>();
  readonly refreshRequested = output<void>();
}
