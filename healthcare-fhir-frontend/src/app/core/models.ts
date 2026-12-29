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

export interface AddressDto {
  line: string[];
  city: string;
  state: string;
  postalCode: string;
  country: string;
}

export interface CodingDto {
  system: string;
  code: string;
  display: string;
}

export interface PatientDto {
  id?: string;
  versionId?: string;
  mrn: string;
  familyName: string;
  givenName: string;
  birthDate: string;
  gender: string;
  phone?: string;
  email?: string;
  address?: AddressDto;
}

export interface PractitionerDto {
  id?: string;
  familyName: string;
  givenName: string;
  npi: string;
  phone?: string;
  prefix?: string;
}

export interface OrganizationDto {
  id?: string;
  name: string;
  npi?: string;
  phone?: string;
  active?: boolean;
}

export interface ConnectionResponse {
  id: string;
  vendor: string;
  displayName: string;
  issuer: string;
  fhirBaseUrl: string;
  clientId: string;
  status: string;
}

export interface AuditEventDto {
  id: string;
  actor: string;
  action: string;
  resourceType: string;
  resourceId: string;
  outcome: string;
  correlationId: string;
  occurredAt: string;
}

export interface TokenSet {
  accessToken: string;
  refreshToken?: string;
  idToken?: string;
  expiresAt: number;
}
