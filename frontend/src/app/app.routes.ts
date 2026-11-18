import { Routes } from '@angular/router';
import {Shell} from './layout/shell/shell';
import { Test } from './test/test';

export const routes: Routes = [
  {
    path: '',
    // component: Shell,
    component: Test,
    // children: [
    //   { path: '', redirectTo: 'auth/login', pathMatch: 'full' },
    //   {
    //     path: 'auth',
    //     loadChildren: () =>
    //       import('./features/auth/auth.routes').then(m => m.AUTH_ROUTES),
    //   },
    // ],
  },
  // { path: '**', redirectTo: '' },
];
