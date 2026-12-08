export interface User {
  id: string,
  email: string,
  firstname: string,
  lastname: string,
  phone: string,
  shippingAddresses: ShippingAddress[],
  paymentMethods : PaymentMethod[]
}

export interface UserResponse {
  id: string,
  email: string,
  firstname: string,
  lastname: string,
  phone: string
}

export interface ShippingAddress {
  id: string,
  userProfileId: string,
  fullName: string,
  street: string,
  city: string,
  postalCode: string,
  country: string,
  phone: string,
  isDefault: boolean
}

export interface PaymentMethod {
  id: string,
  userProfileId: string,
  type: string,      // CARD, PAYPAL, etc.
  label: string,    // ex: "Visa **** 4242"
  last4: string,           // pour les cartes
  expiryMonth: string,
  expiryYear: string,
  isDefault: boolean
}


