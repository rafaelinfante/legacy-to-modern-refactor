import { HttpClient } from '@angular/common/http';
import { Injectable, inject } from '@angular/core';
import { Observable } from 'rxjs';
import { OrderResponse, Page, Product } from './catalog.models';

@Injectable({ providedIn: 'root' })
export class CatalogService {
  private readonly http = inject(HttpClient);

  products(query = ''): Observable<Page<Product>> {
    const q = query ? `&q=${encodeURIComponent(query)}` : '';
    return this.http.get<Page<Product>>(`/api/products?page=0&size=50${q}`);
  }

  placeOrder(sku: string, quantity: number): Observable<OrderResponse> {
    return this.http.post<OrderResponse>('/api/orders', {
      customerId: 1,
      lines: [{ sku, quantity }],
    });
  }
}
