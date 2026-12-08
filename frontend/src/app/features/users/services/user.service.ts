import {inject, Service, signal} from '@angular/core';
import {HttpClient} from '@angular/common/http';
import {PaymentMethod, ShippingAddress, User, UserResponse} from '../models/User';
import {Observable} from 'rxjs';

@Service()
export class UserService {
  private http = inject(HttpClient);
  private url = "http://localhost:8080/api/users";
  private usersSubUrl = "/users";
  private payMethodsSubUrl = "/pay-methods";
  private addressSubUrl = "/shipping-address";

  user = signal<User | null>(null);

  getShippingAddresses() : Observable<ShippingAddress[]> {
    return this.http.get<ShippingAddress[]>(`${this.url}${this.addressSubUrl}`);
  }

  getPaymentMethods(): Observable<PaymentMethod[]> {
    return this.http.get<PaymentMethod[]>(`${this.url}${this.payMethodsSubUrl}`);
  }

  getUserData(): Observable<UserResponse> {
    return this.http.get<UserResponse>(`${this.url}${this.usersSubUrl}/me`);
  }


}
