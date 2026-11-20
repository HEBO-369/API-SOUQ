import { Routes } from '@angular/router';
import {Shell} from './layout/shell/shell';
import { Test } from './test/test';

export const routes: Routes = [
  {
    path: '',
    component: Test,
  },
  { path: '**', redirectTo: '' },
];
