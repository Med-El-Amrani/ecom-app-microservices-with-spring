import { Component, inject, OnInit, signal } from '@angular/core';
import { Router, RouterLink } from '@angular/router';
import { DecimalPipe } from '@angular/common';
import { Order } from '../../models/order.model';

@Component({
  imports: [RouterLink, DecimalPipe],
  selector: 'app-order-confirmation',
  templateUrl: './order-confirmation.html',
  styleUrl: './order-confirmation.scss',
})
export class OrderConfirmation implements OnInit {
  private router = inject(Router);

  order = signal<Order | null>(null);

  ngOnInit(): void {
    const state = history.state as { order?: Order };
    if (state?.order) {
      this.order.set(state.order);
    } else {
      this.router.navigate(['/orders']);
    }
  }
}
