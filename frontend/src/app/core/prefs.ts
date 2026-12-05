import { Injectable, effect, signal } from '@angular/core';
import { Howl } from 'howler';
import { read, write } from './api';

/** Neige et son. Neige coupée d'office si l'utilisateur préfère moins d'animations ; son coupé par défaut. */
@Injectable({ providedIn: 'root' })
export class Prefs {
  readonly reducedMotion = typeof matchMedia !== 'undefined' && matchMedia('(prefers-reduced-motion: reduce)').matches;
  readonly snow = signal(read('cc.snow') === null ? !this.reducedMotion : read('cc.snow') === '1');
  readonly sound = signal(read('cc.sound') === '1');

  private sounds?: Record<'grelot' | 'papier', Howl>;

  constructor() {
    effect(() => write('cc.snow', this.snow() ? '1' : '0'));
    effect(() => write('cc.sound', this.sound() ? '1' : '0'));
  }

  play(name: 'grelot' | 'papier') {
    if (!this.sound()) return;
    this.sounds ??= {
      grelot: new Howl({ src: ['sons/grelot.wav'], volume: 0.35 }),
      papier: new Howl({ src: ['sons/papier.wav'], volume: 0.5 }),
    };
    this.sounds[name].play();
  }
}
