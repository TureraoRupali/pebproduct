export interface PageMeta {
  page: number;
  size: number;
  totalElements: number;
  totalPages: number;
  sort: string[];
}

export interface ApiResponse<T> {
  data: T;
  meta?: PageMeta;
}

export interface Patient {
  id?: string;
  mrn: string;
  familyName: string;
  givenName: string;
  birthDate: string;
  gender: string;
}

export interface PatientSearchQuery {
  family: string;
  page: number;
  size: number;
}

export interface PatientSearchState {
  family: string;
  page: number;
  rows: Patient[];
  total: number;
  totalPages: number;
  loading: boolean;
  error: string;
}
