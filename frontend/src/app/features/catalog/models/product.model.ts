export interface Product {
  id: string;
  name: string;
  description: string;
  slug: string;
  category: string;
  brand: string;
  variants: Variant[];
  images: ProductImage[];
}

export interface Variant {
  id: string;
  sku: string;
  price: number;
  currency: string;
  stock: number;
  attributes: Record<string, string>;
}

export interface ProductImage {
  id: string;
  url: string;
  position: number;
}

export interface PageResponse<T> {
  content: T[];
  totalElements: number;
  totalPages: number;
  size: number;
  number: number;
  first: boolean;
  last: boolean;
  empty: boolean;
}
