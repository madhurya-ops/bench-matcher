import { Routes } from '@angular/router';
import { roleGuard } from './auth';
import { Login } from './login/login';
import { Pm } from './pm/pm';
import { Rmg } from './rmg/rmg';

export const routes: Routes = [
  { path: 'login', component: Login },
  { path: 'rmg', component: Rmg, canActivate: [roleGuard('RMG')] },
  { path: 'pm', component: Pm, canActivate: [roleGuard('PM')] },
  { path: '**', redirectTo: 'login' },
];