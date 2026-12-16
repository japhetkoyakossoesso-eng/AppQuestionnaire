package fr.ut2j.questionnaire.modele.questionnaire;

/**
 * Les trois états d'un questionnaire (voir le diagramme d'états-transitions
 * etats-1-questionnaire de l'étape 4).
 * On ne peut qu'avancer : EN_CONSTRUCTION, puis OUVERT, puis CLOTURE.
 */
public enum EtatQuestionnaire {
    /** L'enquêteur est en train de le construire, on peut encore tout modifier. */
    EN_CONSTRUCTION,
    /** Les participants peuvent répondre, l'arbre ne bouge plus. */
    OUVERT,
    /** Plus de réponses possibles, on peut juste regarder les résultats. */
    CLOTURE
}
