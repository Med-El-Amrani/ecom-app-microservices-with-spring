import {inject, Service, signal} from '@angular/core';
import {HttpClient, HttpParams} from '@angular/common/http';
import {Observable, tap} from 'rxjs';
import {PageResponse} from '../../catalog/models/product.model';
import {Order, OrderSummary, ShippingAddress} from '../models/order.model';

@Service()
export class OrderService {
  private http = inject(HttpClient);
  private apiUrl = "http://localhost:8080/api/orders/orders";

  private orderSignal = signal<Order | null>(null);

  getOrders(page: number = 0, size: number = 12) : Observable<PageResponse<OrderSummary>> {
    let params = new HttpParams()
      .set("page", page)
      .set("size", size);

    return this.http.get<PageResponse<OrderSummary>>(this.apiUrl, {params});
  }

  createOrder(shippingAddress: ShippingAddress, couponCode: string = "") : Observable<Order> {
    return this.http.post<Order>(`${this.apiUrl}/checkout`, {shippingAddress, couponCode}).pipe(
      tap(order => this.orderSignal.set(order))
    );
  }

}
