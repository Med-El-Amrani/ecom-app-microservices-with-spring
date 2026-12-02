import { Service, inject, signal, computed } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable, tap } from 'rxjs';
import { CartResponse } from '../models/cart-item.model';

@Service()
export class CartService {
  private http = inject(HttpClient);
  private apiUrl = 'http://localhost:8080/api/cart/cart';

  private cartSignal = signal<CartResponse | null>(null);
  cart = this.cartSignal.asReadonly();

  totalItems = computed(() => this.cartSignal()?.totalItems ?? 0);
  totalPrice = computed(() => this.cartSignal()?.totalPrice ?? 0);

  loadCart(): Observable<CartResponse> {
    return this.http.get<CartResponse>(this.apiUrl).pipe(
      tap(cart => this.cartSignal.set(cart))
    );
  }

  addItem(productId: string, variantId: string, quantity = 1): Observable<CartResponse> {
    return this.http.post<CartResponse>(`${this.apiUrl}/items`, { productId, variantId, quantity }).pipe(
      tap(cart => this.cartSignal.set(cart))
    );
  }

  updateItem(variantId: string, quantity: number): Observable<CartResponse> {
    return this.http.put<CartResponse>(`${this.apiUrl}/items/${variantId}`, { quantity }).pipe(
      tap(cart => this.cartSignal.set(cart))
    );
  }

  removeItem(variantId: string): Observable<CartResponse> {
    return this.http.delete<CartResponse>(`${this.apiUrl}/items/${variantId}`).pipe(
      tap(cart => this.cartSignal.set(cart))
    );
  }

  clearCart(): Observable<CartResponse> {
    return this.http.delete<CartResponse>(this.apiUrl).pipe(
      tap(cart => this.cartSignal.set(cart))
    );
  }
}
