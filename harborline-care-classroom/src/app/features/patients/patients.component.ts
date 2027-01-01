import { Component, OnInit } from '@angular/core';
import { PatientFacade } from '../../facades/patient.facade';
import { PatientsViewComponent } from './patients-view.component';

@Component({
  selector: 'app-patients',
  imports: [PatientsViewComponent],
  template: `
    <app-patients-view
      [state]="facade.state()"
      (searchRequested)="onSearch($event)"
      (pageRequested)="onPage($event)" />
  `
})
export class PatientsComponent implements OnInit {
  constructor(readonly facade: PatientFacade) {}

  ngOnInit(): void {
    this.facade.search('');
  }

  onSearch(family: string): void {
    this.facade.search(family, 0);
  }

  onPage(page: number): void {
    this.facade.search(this.facade.family(), page);
  }
}
