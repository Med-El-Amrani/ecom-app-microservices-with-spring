import { Component, Input } from '@angular/core';
import { DecimalPipe } from '@angular/common';
import { Product } from '../../models/product.model'
import { RouterLink } from '@angular/router';

@Component({
  imports: [RouterLink, DecimalPipe],
  selector: 'app-product-card',
  standalone: true,
  styleUrl: './product-card.scss',
  templateUrl: './product-card.html',
})
export class ProductCard {
  @Input({required: true}) product!: Product;
}
