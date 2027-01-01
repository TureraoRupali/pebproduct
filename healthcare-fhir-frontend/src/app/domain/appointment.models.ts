export interface Appointment {
  id: string;
  patientId: string;
  practitionerId: string;
  status: string;
  start: string;
  end: string;
  description?: string;
}

export interface AppointmentDraft {
  patientId: string;
  practitionerId: string;
  start: string;
  end: string;
  description: string;
}
