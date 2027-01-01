import { Component, input, output } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { PatientSearchState } from '../../models/patient.models';

@Component({
  selector: 'app-patients-view',
  imports: [FormsModule],
  templateUrl: './patients-view.component.html',
  styleUrl: './patients-view.component.scss'
})
export class PatientsViewComponent {
  readonly state = input.required<PatientSearchState>();
  readonly searchRequested = output<string>();
  readonly pageRequested = output<number>();

  family = '';

  submit(): void {
    this.searchRequested.emit(this.family);
  }
}
