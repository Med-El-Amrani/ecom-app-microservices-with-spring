import {inject, Service} from '@angular/core';
import {HttpClient, HttpParams} from '@angular/common/http';
import {PageResponse} from '../models/product.model';
import {Category} from '../models/category.model';
import {Observable} from 'rxjs';

@Service()
export class CategoryService {
  private http = inject(HttpClient);
  private apiUrl = 'http://localhost:8080/api/catalog/categories';


  getCategories(page: number = 0, size: number = 30): Observable<PageResponse<Category>> {

    let params = new HttpParams()
    .set('page', page)
    .set('size', size);

    return this.http.get<PageResponse<Category>>(this.apiUrl, {params} );
  }
}
