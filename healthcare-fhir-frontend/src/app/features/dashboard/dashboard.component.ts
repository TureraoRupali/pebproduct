import { Component, OnDestroy, OnInit } from '@angular/core';
import { DashboardStore } from '../../application/dashboard.store';
import { DashboardViewComponent } from './dashboard-view.component';

@Component({
  selector: 'app-dashboard',
  imports: [DashboardViewComponent],
  template: `<app-dashboard-view [state]="store.vm()" (refreshRequested)="store.refresh()" (checkInRequested)="store.checkIn($event)" />`
})
export class DashboardComponent implements OnInit, OnDestroy {
  constructor(readonly store: DashboardStore) {}

  ngOnInit(): void {
    this.store.start();
  }

  ngOnDestroy(): void {
    this.store.stop();
  }
}
