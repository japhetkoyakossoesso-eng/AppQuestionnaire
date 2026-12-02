package fr.ut2j.questionnaire.controleur;

/**
 * Type de question choisi par l'enquêteur dans la vue d'édition.
 * Le contrôleur s'en sert pour savoir quelle classe de question créer.
 */
public enum TypeQuestion {
    CHOIX_UNIQUE,
    CHOIX_MULTIPLE,
    OUVERTE
}
