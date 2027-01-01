export interface FhirChangeEvent {
  action: string;
  resourceType: string;
  id: string | null;
  occurredAt: string;
}

export interface DashboardMetric { label: string; value: number | null; route: string }
export interface AppointmentSummary { id: string; patientId: string; status: string; start: string; description?: string }
export interface EligibilitySummary { responseId: string; inforce: boolean; disposition: string }
export interface PriorAuthSummary { claimId: string; serviceDisplay: string; outcome: string; disposition: string }
export interface ConnectionSummary { id: string; displayName: string; vendor: string; status: string }

export interface DashboardOverview {
  patientsTotal: number | null;
  appointmentsTotal: number | null;
  eligibilityTotal: number | null;
  priorAuthTotal: number | null;
  todaysAppointments: AppointmentSummary[];
  eligibility: EligibilitySummary[];
  priorAuth: PriorAuthSummary[];
  connections: ConnectionSummary[];
}

export interface DashboardState {
  loading: boolean;
  error: string | null;
  metrics: DashboardMetric[];
  appointments: AppointmentSummary[];
  eligibility: EligibilitySummary[];
  priorAuth: PriorAuthSummary[];
  connections: ConnectionSummary[];
  events: FhirChangeEvent[];
  connected: boolean;
  updatedAt: Date | null;
}
