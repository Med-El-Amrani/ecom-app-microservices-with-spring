import { Component, inject, OnInit, signal, computed } from '@angular/core';
import { ActivatedRoute, Router } from '@angular/router';
import { ProductCard } from '../../components/product-card/product-card';
import { Product } from '../../models/product.model';
import { ProductService } from '../../services/product';
import { CategoryService } from '../../services/category-service';
import { Category } from '../../models/category.model';
import { Brand } from '../../models/brand.model';
import { BrandService } from '../../services/brand-service';

@Component({
  imports: [ProductCard],
  selector: 'app-product-list',
  styleUrl: './product-list.scss',
  templateUrl: './product-list.html',
})
export class ProductList implements OnInit {
  private productService = inject(ProductService);
  private categoryService = inject(CategoryService);
  private brandService = inject(BrandService);
  private route = inject(ActivatedRoute);
  private router = inject(Router);

  products = signal<Product[]>([]);
  categories = signal<Category[]>([]);
  brands = signal<Brand[]>([]);
  totalElements = signal(0);

  selectedBrand = signal<Brand | null>(null);
  selectedCategory = signal<Category | null>(null);

  loading = signal(false);
  errorMessage = signal('');

  activeFilters = computed(() => {
    const filters: { label: string; type: 'brand' | 'category' }[] = [];
    const cat = this.selectedCategory();
    const brand = this.selectedBrand();
    if (cat) filters.push({ label: cat.name, type: 'category' });
    if (brand) filters.push({ label: brand.name, type: 'brand' });
    return filters;
  });

  breadcrumb = computed(() => {
    const parts = ['Boutique'];
    const cat = this.selectedCategory();
    const brand = this.selectedBrand();
    if (cat) parts.push(cat.name);
    if (brand) parts.push(brand.name);
    return parts;
  });

  ngOnInit(): void {
    const params = this.route.snapshot.queryParamMap;
    const categoryId = params.get('categoryId') ? +params.get('categoryId')! : null;
    const brandId = params.get('brandId') ? +params.get('brandId')! : null;

    this.loadMetadata(categoryId, brandId);
    this.fetchProducts(categoryId, brandId);
  }

  private loadMetadata(categoryId: number | null, brandId: number | null): void {
    this.categoryService.getCategories().subscribe({
      next: (response) => {
        this.categories.set(response.content);
        if (categoryId) {
          const cat = response.content.find(c => c.id === categoryId);
          if (cat) this.selectedCategory.set(cat);
        }
      },
      error: () => {}
    });

    this.brandService.getBrands().subscribe({
      next: (response) => {
        this.brands.set(response.content);
        if (brandId) {
          const brand = response.content.find(b => b.id === brandId);
          if (brand) this.selectedBrand.set(brand);
        }
      },
      error: () => {}
    });
  }

  private fetchProducts(categoryId: number | null, brandId: number | null): void {
    this.loading.set(true);
    this.errorMessage.set('');

    let obs$;
    if (categoryId && brandId) {
      obs$ = this.productService.getProductsByCategoryAndBrand(0, 30, categoryId, brandId);
    } else if (categoryId) {
      obs$ = this.productService.getProductsByCategory(0, 30, categoryId);
    } else if (brandId) {
      obs$ = this.productService.getProductsByBrand(0, 30, brandId);
    } else {
      obs$ = this.productService.getProducts(0, 30);
    }

    obs$.subscribe({
      next: (response) => {
        this.products.set(response.content);
        this.totalElements.set(response.totalElements);
        this.loading.set(false);
      },
      error: () => {
        this.errorMessage.set('Impossible de charger les produits.');
        this.loading.set(false);
      }
    });
  }

  selectCategory(category: Category): void {
    const isSame = this.selectedCategory()?.id === category.id;
    this.selectedCategory.set(isSame ? null : category);
    this.applyFilters();
  }

  selectBrand(brand: Brand): void {
    const isSame = this.selectedBrand()?.id === brand.id;
    this.selectedBrand.set(isSame ? null : brand);
    this.applyFilters();
  }

  clearFilter(type: 'brand' | 'category'): void {
    if (type === 'brand') this.selectedBrand.set(null);
    else this.selectedCategory.set(null);
    this.applyFilters();
  }

  clearAllFilters(): void {
    this.selectedBrand.set(null);
    this.selectedCategory.set(null);
    this.applyFilters();
  }

  private applyFilters(): void {
    const brand = this.selectedBrand();
    const category = this.selectedCategory();

    const queryParams: Record<string, number> = {};
    if (brand) queryParams['brandId'] = brand.id;
    if (category) queryParams['categoryId'] = category.id;

    this.router.navigate([], {
      relativeTo: this.route,
      queryParams,
      replaceUrl: false
    });

    this.fetchProducts(category?.id ?? null, brand?.id ?? null);
  }
}
