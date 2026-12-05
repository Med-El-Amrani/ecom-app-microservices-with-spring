import { Component, inject, OnInit, signal } from '@angular/core';
import { Router, RouterLink } from '@angular/router';
import { DecimalPipe } from '@angular/common';
import { CartService } from '../../services/cart';
import {NonNullableFormBuilder, Validators, ReactiveFormsModule} from '@angular/forms';
import {OrderService} from '../../../orders/services/order';
import {ShippingAddress} from '../../../orders/models/order.model';

@Component({
  imports: [RouterLink, DecimalPipe, ReactiveFormsModule],
  selector: 'app-cart',
  styleUrl: './cart.scss',
  templateUrl: './cart.html',
})
export class Cart implements OnInit {
  cartService = inject(CartService);
  private fb = inject(NonNullableFormBuilder);
  private orderService = inject(OrderService);
  private router = inject(Router);

  loading = signal(false);
  error = signal('');

  showAddressForm = signal(false);
  selectedAddress = signal<'current' | 'new'>('current');

  currentAddress = signal<ShippingAddress | null>(null);

  addressForm = this.fb.group({
    "fullName": ['', Validators.required],
    "street": ['', Validators.required],
    "city": ['', Validators.required],
    "postalCode": ['', Validators.required],
    "country": ['', Validators.required],
    "phone": ['', Validators.required]
  });

  ngOnInit(): void {
    this.loading.set(true);
    this.cartService.loadCart().subscribe({
      next: () => this.loading.set(false),
      error: () => {
        this.setError('Impossible de charger le panier.');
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

  checkout(): void {
    this.showAddressForm.set(true);
  }

  confirmOrder(): void {
    let shippingAddress;

    if(this.selectedAddress() === 'current'){
      shippingAddress = this.currentAddress();
    } else {
      if(this.addressForm.invalid){
        this.addressForm.markAllAsTouched();
        return;
      }
      shippingAddress = this.addressForm.getRawValue();
    }

    if(!shippingAddress){
      this.setError('Veuillez sélectionner une adresse de livraison.');
      return;
    }

    this.orderService.createOrder(shippingAddress).subscribe({
      next: order => {
        this.cartService.clearCart().subscribe();
        this.router.navigate(['/orders/confirmation'], { state: { order } });
      },
      error: () => {
        this.setError("Impossible de créer la commande.");
      }
    });
  }

  private setError(message: string) {
    this.error.set(message);

    setTimeout(() => {
      this.error.set("");
    }, 5000);
  }

}
