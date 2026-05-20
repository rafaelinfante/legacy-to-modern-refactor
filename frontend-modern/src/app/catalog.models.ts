export interface Product {
  id: number;
  sku: string;
  name: string;
  description: string | null;
  priceCents: number;
  stockQuantity: number;
  active: boolean;
  categoryId: number;
  categoryName: string;
  createdAt: string;
}

export interface Page<T> {
  content: T[];
  page: number;
  size: number;
  totalElements: number;
  totalPages: number;
}

export interface OrderItem {
  productId: number;
  sku: string;
  productName: string;
  quantity: number;
  unitPriceCents: number;
  lineTotalCents: number;
}

export interface OrderResponse {
  id: number;
  customerId: number;
  customerName: string;
  status: string;
  placedAt: string;
  totalCents: number;
  items: OrderItem[];
}
