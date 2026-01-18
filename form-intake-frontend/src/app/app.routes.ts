import { Routes } from '@angular/router';

export const routes: Routes = [
  {
    path: '',
    loadComponent: () => import('./components/product-selection/product-selection.component')
      .then(m => m.ProductSelectionComponent)
  },
  {
    path: 'intake',
    loadComponent: () => import('./components/intake-form/intake-form.component')
      .then(m => m.IntakeFormComponent)
  },
  {
    path: 'confirmation',
    loadComponent: () => import('./components/confirmation/confirmation.component')
      .then(m => m.ConfirmationComponent)
  },
  {
    path: '**',
    redirectTo: ''
  }
];
