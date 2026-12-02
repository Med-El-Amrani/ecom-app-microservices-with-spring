export interface CartItemResponse {
  id: string;
  productId: string;
  variantId: string;
  productName: string;
  sku: string;
  unitPrice: number;
  currency: string;
  quantity: number;
  subtotal: number;
}

export interface CartResponse {
  id: string;
  items: CartItemResponse[];
  totalItems: number;
  totalPrice: number;
}
