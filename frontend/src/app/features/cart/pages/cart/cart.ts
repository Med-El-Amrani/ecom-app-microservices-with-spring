import { Component, inject, OnInit, signal } from '@angular/core';
import { RouterLink } from '@angular/router';
import { DecimalPipe } from '@angular/common';
import { CartService } from '../../services/cart';

@Component({
  imports: [RouterLink, DecimalPipe],
  selector: 'app-cart',
  styleUrl: './cart.scss',
  templateUrl: './cart.html',
})
export class Cart implements OnInit {
  cartService = inject(CartService);

  loading = signal(false);
  error = signal('');

  ngOnInit(): void {
    this.loading.set(true);
    this.cartService.loadCart().subscribe({
      next: () => this.loading.set(false),
      error: () => {
        this.error.set('Impossible de charger le panier.');
        this.loading.set(false);
      },
    });
  }

  updateQuantity(variantId: string, quantity: number): void {
    if (quantity <= 0) {
      this.removeItem(variantId);
      return;
    }
    this.cartService.updateItem(variantId, quantity).subscribe();
  }

  removeItem(variantId: string): void {
    this.cartService.removeItem(variantId).subscribe();
  }

  clear(): void {
    this.cartService.clearCart().subscribe();
  }
}
