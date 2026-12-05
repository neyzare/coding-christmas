import { Routes } from '@angular/router';

export const routes: Routes = [
  { path: '', title: 'Coding Christmas', loadComponent: () => import('./tree/tree-page').then(m => m.TreePage) },
  { path: 'jour/:day', loadComponent: () => import('./day/day-page').then(m => m.DayPage) },
  { path: 'classement', title: 'Classement · Coding Christmas', loadComponent: () => import('./leaderboard/leaderboard-page').then(m => m.LeaderboardPage) },
  { path: 'a-propos', title: 'À propos · Coding Christmas', loadComponent: () => import('./about/about-page').then(m => m.AboutPage) },
  { path: 'connexion', title: 'Connexion · Coding Christmas', loadComponent: () => import('./auth/login-page').then(m => m.LoginPage) },
  { path: '**', redirectTo: '' },
];
