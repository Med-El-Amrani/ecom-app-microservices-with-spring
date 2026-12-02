package ma.amrani.orderservice.entities;

public enum OrderStatus {
    PENDING,       // Commande créée, en attente de confirmation
    CONFIRMED,     // Commande confirmée
    PROCESSING,    // Commande en cours de préparation
    SHIPPED,       // Commande expédiée
    DELIVERED,     // Commande livrée
    CANCELLED,     // Commande annulée
    FAILED         // Échec du traitement de la commande
}