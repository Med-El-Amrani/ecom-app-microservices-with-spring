import {inject, Service} from '@angular/core';
import {HttpClient, HttpParams} from '@angular/common/http';
import {Observable} from 'rxjs';
import {PageResponse} from '../models/product.model';
import {Brand} from '../models/brand.model';

@Service()
export class BrandService {
  private http = inject(HttpClient);
  private apiUrl = 'http://localhost:8080/api/catalog/brands';

  getBrands(page: number = 0, size: number = 30) : Observable<PageResponse<Brand>> {
    let params = new HttpParams()
      .set('page', page)
      .set('size', size);
    return this.http.get<PageResponse<Brand>>(this.apiUrl, {params});
  }
}
