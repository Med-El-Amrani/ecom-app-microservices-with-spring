import { Service, inject } from '@angular/core';
import {HttpClient, HttpParams} from '@angular/common/http';
import {Observable} from 'rxjs';
import {PageResponse, Product} from '../models/product.model';

@Service()
export class ProductService {
  private http = inject(HttpClient);
  private apiUrl = 'http://localhost:8080/api/catalog/products';


  getProducts( page: number = 0, size: number = 12, search?:string): Observable<PageResponse<Product>> {
    let params = new HttpParams()
      .set('page', page)
      .set('size', size);
    if(search){
      params = params.set('search', search);
    }
    return this.http.get<PageResponse<Product>>(this.apiUrl, {params});
  }

  getProductBySlug(slug: string): Observable<Product> {
    return this.http.get<Product>(`${this.apiUrl}/slug/${slug}`);
  }

  getProductsByBrand(page: number = 0, size: number=20, brandId: number): Observable<PageResponse<Product>>{
    let params = new HttpParams().set('page', page).set('size', size);
    return this.http.get<PageResponse<Product>>(`${this.apiUrl}/brand/${brandId}`, {params});
  }

  getProductsByCategory(page: number = 0, size: number=20, categoryId: number): Observable<PageResponse<Product>>{
    let params = new HttpParams().set('page', page).set('size', size);
    return this.http.get<PageResponse<Product>>(`${this.apiUrl}/category/${categoryId}`, {params});
  }

  getProductsByCategoryAndBrand(page: number = 0, size: number=20, categoryId: number,brandId: number): Observable<PageResponse<Product>>{
    let params = new HttpParams().set('page', page).set('size', size);
    return this.http.get<PageResponse<Product>>(`${this.apiUrl}/category/${categoryId}/brand/${brandId}`, {params});
  }
}
