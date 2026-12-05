export interface OrderItem {
  id: string;
  productId: string;
  variantId: string;
  productName: string;
  sku: string;
  quantity: number;
  unitPrice: number;
  lineTotal: number;
  currency: string;
}

export interface ShippingAddress {
  fullName: string;
  street: string;
  city: string;
  postalCode: string;
  country: string;
  phone: string;
}


export interface Order {
  id: string;
  orderNumber: string;
  status: string;
  subTotal: number;
  discount: number;
  shippingCost: number;
  totalAmount: number;
  currency: string;
  couponCode: string;
  createdAt: string;
  items: OrderItem[];
  shippingAddress: ShippingAddress;
}

export interface OrderSummary {
  id: string;
  orderNumber: string;
  status: string;
  totalAmount: number;
  currency: string;
  createdAt: string;
}

export interface OrderRequest {
  shippingAddress: ShippingAddress;
  couponCode: string;
}
