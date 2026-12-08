import {Component, inject, OnInit, signal} from '@angular/core';
import {PaymentMethod, ShippingAddress, UserResponse} from '../../models/User';
import {UserService} from '../../services/user.service';

@Component({
  imports: [],
  selector: 'app-user-profile',
  styleUrl: './user-profile.scss',
  templateUrl: './user-profile.html',
})
export class UserProfile implements OnInit{
  userService = inject(UserService);
  userResponse = signal<UserResponse | null>(null);
  addresses = signal<ShippingAddress[]>([]);
  payMethods= signal<PaymentMethod[]>([]);

  errorMessage = "";

  ngOnInit(): void {
    this.userService.getUserData().subscribe({
      next: (response) => {
        this.userResponse.set(response);
      },
      error: () => {
        this.errorMessage = "Can't fetch user data";
      }
    });

    this.userService.getPaymentMethods().subscribe({
      next: (response) => {
        this.payMethods.set(response);
      },
      error: () => {
        this.errorMessage = "Can't fetch payment methods";
      }
    });

    this.userService.getShippingAddresses().subscribe({
      next: (response) => {
        this.addresses.set(response);
      },
      error: () => {
        this.errorMessage = "Can't fetch payment methods";
      }
    });
  }

}
