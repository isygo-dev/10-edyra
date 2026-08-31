package eu.isygoit.enums;

public enum EnrollmentStatus {
    PROMISE,            // Promesse d'inscription
    PRE_ENROLLED,       // Pré-inscription (dossier commencé)
    CONFIRMED,          // Inscription confirmée (administrativement)
    PARTIALLY_PAID,     // Paiement partiel effectué
    PAID,               // Entièrement payée
    CANCELLED,          // Annulée
    WAITING_LIST,       // En liste d'attente
    REJECTED            // Rejetée
}