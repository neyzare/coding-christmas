import { HttpClient, HttpErrorResponse, HttpInterceptorFn, httpResource } from '@angular/common/http';
import { Injectable, computed, inject, signal } from '@angular/core';
import { catchError, throwError } from 'rxjs';

export interface DaySummary { day: number; unlocked: boolean; unlockAt: string; stars: number; }
export interface DayView {
  day: number; story: string; part1: string; part2: string | null; stars: number;
  answer1: string | null; answer2: string | null; retryAfterSeconds: number | null;
}
export interface AnswerResult { correct: boolean; hint: 'TOO_HIGH' | 'TOO_LOW' | null; retryAfterSeconds: number; }
export interface LeaderRow { username: string; stars: number; lastStarAt: string; }
interface TokenResponse { token: string; username: string; }

/** Jeton JWT gardé en localStorage. Le serveur reste seul juge : le front n'affiche que ce qu'il renvoie. */
@Injectable({ providedIn: 'root' })
export class Auth {
  private readonly http = inject(HttpClient);
  readonly token = signal<string | null>(read('cc.token'));
  readonly username = signal<string | null>(read('cc.user'));
  readonly loggedIn = computed(() => this.token() !== null);
  /** Pseudo et étoiles du joueur connecté, pour l'en-tête. */
  readonly me = httpResource<{ username: string; stars: number }>(() => this.token() ? '/api/me' : undefined);

  login(username: string, password: string, create: boolean) {
    return this.http.post<TokenResponse>(`/api/auth/${create ? 'register' : 'login'}`, { username, password });
  }

  store(r: TokenResponse) {
    this.token.set(r.token);
    this.username.set(r.username);
    write('cc.token', r.token);
    write('cc.user', r.username);
  }

  logout() {
    this.token.set(null);
    this.username.set(null);
    write('cc.token', null);
    write('cc.user', null);
  }
}

export const authInterceptor: HttpInterceptorFn = (req, next) => {
  const auth = inject(Auth);
  const token = auth.token();
  const authed = token && req.url.startsWith('/api/') ? req.clone({ setHeaders: { Authorization: `Bearer ${token}` } }) : req;
  return next(authed).pipe(catchError((e: HttpErrorResponse) => {
    if (e.status === 401 && token) auth.logout(); // jeton expiré : on repart en visiteur
    return throwError(() => e);
  }));
};

@Injectable({ providedIn: 'root' })
export class Api {
  private readonly http = inject(HttpClient);
  input(day: number) { return this.http.get(`/api/days/${day}/input`, { responseType: 'text' }); }
  answer(day: number, part: number, answer: string) {
    return this.http.post<AnswerResult>(`/api/days/${day}/answer`, { part, answer });
  }
}

export function read(key: string): string | null {
  try { return localStorage.getItem(key); } catch { return null; }
}

export function write(key: string, value: string | null) {
  try { value === null ? localStorage.removeItem(key) : localStorage.setItem(key, value); } catch { /* stockage bloqué */ }
}

const MOIS = new Intl.DateTimeFormat('fr-FR', { day: 'numeric', month: 'long', timeZone: 'Europe/Paris' });
export const dateParis = (iso: string) => MOIS.format(new Date(iso));
