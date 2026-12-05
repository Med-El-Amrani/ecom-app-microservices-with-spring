import {Component, inject, OnInit, signal} from '@angular/core';
import {ActivatedRoute, RouterLink} from '@angular/router';
import {ProductService} from '../../services/product';
import {Product, Variant} from '../../models/product.model';
import { DecimalPipe, KeyValuePipe } from '@angular/common';
import {CartService} from '../../../cart/services/cart';
import {CategoryService} from '../../services/category-service';

@Component({
  imports: [KeyValuePipe, DecimalPipe, RouterLink],
  selector: 'app-product-details',
  styleUrl: './product-details.scss',
  templateUrl: './product-details.html',
})
export class ProductDetails implements OnInit {
  private route = inject(ActivatedRoute);
  private productService = inject(ProductService);
  private cartService = inject(CartService);

  product = signal<Product | null>(null);
  selectedVariant = signal<Variant | null>(null);

  loading = signal(true);
  errorMessage = signal('');
  successMessage = signal('');


  ngOnInit(): void {
    const slug = this.route.snapshot.paramMap.get('slug');
    if(!slug){
      this.errorMessage.set('Product slug not found!');
      this.loading.set(false);
      return;
    }

    this.productService.getProductBySlug(slug).subscribe({
      next: (product) => {
        this.product.set(product);
        this.loading.set(false);
      },
      error: (error) => {
        console.error('Error loading product:', error);
        this.errorMessage.set('Unable to load product details.');
        this.loading.set(false);
      },
    });
  }

  selectVariant(variant: Variant): void {
    this.selectedVariant.set(variant);
    this.successMessage.set('');
  }

  addingToCart = signal(false);

  addToCart(): void {
    const currentProduct = this.product();
    const variant = this.selectedVariant();
    if (!currentProduct || !variant) return;

    this.addingToCart.set(true);
    this.successMessage.set('');

    this.cartService.addItem(currentProduct.id, variant.id, 1).subscribe({
      next: () => {
        this.successMessage.set('Produit ajouté au panier !');
        this.addingToCart.set(false);
      },
      error: (err) => {
        this.successMessage.set(err.error?.error ?? 'Erreur lors de l\'ajout au panier.');
        this.addingToCart.set(false);
      },
    });
  }

}
