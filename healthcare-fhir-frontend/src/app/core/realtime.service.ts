import { Injectable, signal } from '@angular/core';
import { AuthService } from './auth.service';
import { FhirChangeEvent } from '../domain/dashboard.models';
import { environment } from '../../environments/environment';

export type { FhirChangeEvent };

@Injectable({ providedIn: 'root' })
export class RealtimeService {
  readonly connected = signal(false);
  readonly lastEvent = signal<FhirChangeEvent | null>(null);
  readonly events = signal<FhirChangeEvent[]>([]);
  private abort?: AbortController;

  constructor(private readonly auth: AuthService) {}

  start(): void {
    this.stop();
    const token = this.auth.accessToken();
    if (!token) {
      return;
    }
    this.abort = new AbortController();
    void this.readStream(token, this.abort.signal);
  }

  stop(): void {
    this.abort?.abort();
    this.abort = undefined;
    this.connected.set(false);
  }

  private async readStream(token: string, signal: AbortSignal): Promise<void> {
    try {
      const response = await fetch(`${environment.apiBase}/api/events`, {
        headers: { Authorization: `Bearer ${token}`, Accept: 'text/event-stream' },
        signal
      });
      if (response.status === 401) {
        this.connected.set(false);
        const refreshed = await this.auth.refresh();
        if (refreshed && !signal.aborted) {
          this.start();
        }
        return;
      }
      if (!response.ok || !response.body) {
        this.connected.set(false);
        this.scheduleReconnect(signal);
        return;
      }
      this.connected.set(true);
      const reader = response.body.getReader();
      const decoder = new TextDecoder();
      let buffer = '';
      while (true) {
        const { done, value } = await reader.read();
        if (done) {
          break;
        }
        buffer += decoder.decode(value, { stream: true });
        const chunks = buffer.split(/\r?\n\r?\n/);
        buffer = chunks.pop() ?? '';
        for (const chunk of chunks) {
          this.consume(chunk);
        }
      }
      this.connected.set(false);
      this.scheduleReconnect(signal);
    } catch {
      this.connected.set(false);
      this.scheduleReconnect(signal);
    }
  }

  private scheduleReconnect(signal: AbortSignal): void {
    if (signal.aborted) {
      return;
    }
    window.setTimeout(() => {
      if (!signal.aborted) {
        this.start();
      }
    }, 2000);
  }

  private consume(chunk: string): void {
    const dataLine = chunk.split(/\r?\n/).find((line) => line.startsWith('data:'));
    if (!dataLine) {
      return;
    }
    const raw = dataLine.slice(5).trim();
    if (!raw.startsWith('{')) {
      return;
    }
    const event = JSON.parse(raw) as FhirChangeEvent;
    this.lastEvent.set(event);
    this.events.set([event, ...this.events()].slice(0, 12));
  }
}
