import { Injectable, computed, signal } from '@angular/core';
import { HttpClient, HttpParams } from '@angular/common/http';
import { firstValueFrom } from 'rxjs';
import { environment } from '../../environments/environment';
import { TokenSet } from './models';

const STORAGE_KEY = 'harborline.auth';
const VERIFIER_KEY = 'harborline.pkce';
const STATE_KEY = 'harborline.state';

@Injectable({ providedIn: 'root' })
export class AuthService {
  private readonly tokens = signal<TokenSet | null>(this.read());

  readonly signedIn = computed(() => !!this.tokens()?.accessToken);
  readonly username = computed(() => this.claim('preferred_username') ?? this.claim('sub') ?? '');
  readonly roles = computed(() => this.realmRoles());

  constructor(private readonly http: HttpClient) {}

  accessToken(): string | null {
    return this.tokens()?.accessToken ?? null;
  }

  hasAnyRole(...roles: string[]): boolean {
    const current = this.roles();
    return roles.some((role) => current.includes(role));
  }

  async login(): Promise<void> {
    const verifier = this.randomString(64);
    const state = this.randomString(24);
    sessionStorage.setItem(VERIFIER_KEY, verifier);
    sessionStorage.setItem(STATE_KEY, state);
    const challenge = await this.challenge(verifier);
    const params = new URLSearchParams({
      client_id: environment.clientId,
      redirect_uri: environment.redirectUri,
      response_type: 'code',
      scope: 'openid profile',
      state,
      code_challenge: challenge,
      code_challenge_method: 'S256'
    });
    window.location.href = `${environment.keycloakUrl}/realms/${environment.realm}/protocol/openid-connect/auth?${params}`;
  }

  async completeLogin(code: string, state: string): Promise<void> {
    const expected = sessionStorage.getItem(STATE_KEY);
    const verifier = sessionStorage.getItem(VERIFIER_KEY);
    if (!expected || expected !== state || !verifier) {
      throw new Error('Sign-in state did not match');
    }
    const body = new HttpParams()
      .set('grant_type', 'authorization_code')
      .set('client_id', environment.clientId)
      .set('code', code)
      .set('redirect_uri', environment.redirectUri)
      .set('code_verifier', verifier);
    const response = await firstValueFrom(
      this.http.post<Record<string, string>>(
        `${environment.keycloakUrl}/realms/${environment.realm}/protocol/openid-connect/token`,
        body.toString(),
        { headers: { 'Content-Type': 'application/x-www-form-urlencoded' } }
      )
    );
    this.store(response);
    sessionStorage.removeItem(VERIFIER_KEY);
    sessionStorage.removeItem(STATE_KEY);
  }

  async refresh(): Promise<boolean> {
    const refreshToken = this.tokens()?.refreshToken;
    if (!refreshToken) {
      return false;
    }
    try {
      const body = new HttpParams()
        .set('grant_type', 'refresh_token')
        .set('client_id', environment.clientId)
        .set('refresh_token', refreshToken);
      const response = await firstValueFrom(
        this.http.post<Record<string, string>>(
          `${environment.keycloakUrl}/realms/${environment.realm}/protocol/openid-connect/token`,
          body.toString(),
          { headers: { 'Content-Type': 'application/x-www-form-urlencoded' } }
        )
      );
      this.store(response);
      return true;
    } catch {
      this.logout();
      return false;
    }
  }

  logout(): void {
    this.tokens.set(null);
    sessionStorage.removeItem(STORAGE_KEY);
    window.location.href = '/login';
  }

  private store(response: Record<string, string>): void {
    const expiresIn = Number(response['expires_in'] ?? 300);
    const tokens: TokenSet = {
      accessToken: response['access_token'],
      refreshToken: response['refresh_token'],
      idToken: response['id_token'],
      expiresAt: Date.now() + expiresIn * 1000
    };
    sessionStorage.setItem(STORAGE_KEY, JSON.stringify(tokens));
    this.tokens.set(tokens);
  }

  private read(): TokenSet | null {
    const raw = sessionStorage.getItem(STORAGE_KEY);
    if (!raw) {
      return null;
    }
    try {
      return JSON.parse(raw) as TokenSet;
    } catch {
      return null;
    }
  }

  private payload(): Record<string, unknown> | null {
    const token = this.tokens()?.accessToken;
    if (!token) {
      return null;
    }
    const parts = token.split('.');
    if (parts.length < 2) {
      return null;
    }
    try {
      return JSON.parse(atob(parts[1].replace(/-/g, '+').replace(/_/g, '/'))) as Record<string, unknown>;
    } catch {
      return null;
    }
  }

  private claim(name: string): string | null {
    const value = this.payload()?.[name];
    return typeof value === 'string' ? value : null;
  }

  private realmRoles(): string[] {
    const access = this.payload()?.['realm_access'] as { roles?: string[] } | undefined;
    return access?.roles ?? [];
  }

  private randomString(length: number): string {
    const bytes = new Uint8Array(length);
    crypto.getRandomValues(bytes);
    return Array.from(bytes, (b) => ('0' + b.toString(16)).slice(-2)).join('').slice(0, length);
  }

  private async challenge(verifier: string): Promise<string> {
    const digest = await crypto.subtle.digest('SHA-256', new TextEncoder().encode(verifier));
    const bytes = String.fromCharCode(...new Uint8Array(digest));
    return btoa(bytes).replace(/\+/g, '-').replace(/\//g, '_').replace(/=+$/g, '');
  }
}
