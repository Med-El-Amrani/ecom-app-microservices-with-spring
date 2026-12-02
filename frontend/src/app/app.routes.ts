import { Routes } from '@angular/router';
import { authGuard } from './core/auth/auth.guard';

export const routes: Routes = [
  {
    path: 'products/:slug',
    loadComponent: () =>
      import('./features/catalog/pages/product-details/product-details')
        .then(m => m.ProductDetails)
  },
  {
    path: 'products',
    loadComponent: () =>
      import('./features/catalog/pages/product-list/product-list')
        .then(m => m.ProductList)
  },
  {
    path: 'cart',
    canActivate: [authGuard],
    loadComponent: () =>
      import('./features/cart/pages/cart/cart')
        .then(m => m.Cart)
  },
  {
    path: '',
    redirectTo: 'products',
    pathMatch: 'full'
  }
];
