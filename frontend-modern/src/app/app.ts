import { Component, OnInit, inject, signal } from '@angular/core';
import { CatalogService } from './catalog.service';
import { Product } from './catalog.models';

@Component({
  selector: 'app-root',
  imports: [],
  template: `
    <main>
      <header>
        <h1>Catalog</h1>
        <p>Angular client for the modernized Spring Boot API.</p>
      </header>

      @if (status()) {
        <p class="status">{{ status() }}</p>
      }

      @if (loading()) {
        <p>Loading…</p>
      } @else {
        <table>
          <thead>
            <tr>
              <th>SKU</th>
              <th>Name</th>
              <th>Category</th>
              <th class="num">Price</th>
              <th class="num">Stock</th>
              <th></th>
            </tr>
          </thead>
          <tbody>
            @for (product of products(); track product.id) {
              <tr>
                <td class="mono">{{ product.sku }}</td>
                <td>{{ product.name }}</td>
                <td>{{ product.categoryName }}</td>
                <td class="num">{{ money(product.priceCents) }}</td>
                <td class="num">{{ product.stockQuantity }}</td>
                <td>
                  <button (click)="buy(product)" [disabled]="product.stockQuantity === 0">Buy one</button>
                </td>
              </tr>
            } @empty {
              <tr><td colspan="6">No products.</td></tr>
            }
          </tbody>
        </table>
      }
    </main>
  `,
  styles: [],
})
export class App implements OnInit {
  private readonly catalog = inject(CatalogService);

  protected readonly products = signal<Product[]>([]);
  protected readonly status = signal('');
  protected readonly loading = signal(true);

  ngOnInit(): void {
    this.reload();
  }

  protected reload(): void {
    this.loading.set(true);
    this.catalog.products().subscribe({
      next: (page) => {
        this.products.set(page.content);
        this.loading.set(false);
      },
      error: () => {
        this.status.set('Could not reach the API — is the modern service running on :8080?');
        this.loading.set(false);
      },
    });
  }

  protected buy(product: Product): void {
    this.catalog.placeOrder(product.sku, 1).subscribe({
      next: (order) => {
        this.status.set(`Order #${order.id} placed for ${order.customerName} — total ${money(order.totalCents)}`);
        this.reload();
      },
      error: () => this.status.set(`Could not place an order for ${product.sku}`),
    });
  }

  protected money(cents: number): string {
    return money(cents);
  }
}

function money(cents: number): string {
  return (cents / 100).toLocaleString('en-IE', { style: 'currency', currency: 'EUR' });
}
