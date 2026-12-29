import { Component } from '@angular/core';
import { RouterLink } from '@angular/router';
import { MatButtonModule } from '@angular/material/button';
import { MatCardModule } from '@angular/material/card';

@Component({
  selector: 'app-workflow',
  imports: [RouterLink, MatButtonModule, MatCardModule],
  template: `
    <h1>US care workflow</h1>
    <p>Hospital or clinic visit path used by Harborline: register, confirm benefits, schedule, check in, document the encounter, then request prior authorization when the service needs it.</p>
    <div class="grid">
      <mat-card>
        <mat-card-header><mat-card-title>1. Register patient</mat-card-title></mat-card-header>
        <mat-card-content>Create the US Core Patient and MRN.</mat-card-content>
        <mat-card-actions><a mat-button routerLink="/patients/new">Register</a></mat-card-actions>
      </mat-card>
      <mat-card>
        <mat-card-header><mat-card-title>2. Eligibility and benefits</mat-card-title></mat-card-header>
        <mat-card-content>Add Coverage, then run a CoverageEligibilityRequest.</mat-card-content>
        <mat-card-actions><a mat-button routerLink="/eligibility">Check benefits</a></mat-card-actions>
      </mat-card>
      <mat-card>
        <mat-card-header><mat-card-title>3. Schedule appointment</mat-card-title></mat-card-header>
        <mat-card-content>Book the visit, then check the patient in to open the encounter.</mat-card-content>
        <mat-card-actions><a mat-button routerLink="/appointments">Schedule</a></mat-card-actions>
      </mat-card>
      <mat-card>
        <mat-card-header><mat-card-title>4. Encounter</mat-card-title></mat-card-header>
        <mat-card-content>Open an ambulatory, inpatient, or emergency encounter.</mat-card-content>
        <mat-card-actions><a mat-button routerLink="/encounters/new">Open encounter</a></mat-card-actions>
      </mat-card>
      <mat-card>
        <mat-card-header><mat-card-title>5. Prior authorization</mat-card-title></mat-card-header>
        <mat-card-content>Submit imaging, surgery, or other services that need payer approval.</mat-card-content>
        <mat-card-actions><a mat-button routerLink="/prior-auth">Request auth</a></mat-card-actions>
      </mat-card>
    </div>
  `,
  styles: [`.grid { display: grid; grid-template-columns: repeat(auto-fit, minmax(220px, 1fr)); gap: 1rem; }`]
})
export class WorkflowComponent {}
