package fr.ut2j.questionnaire.modele.questionnaire;

/**
 * Une des réponses possibles d'une question à choix (« Oui », « Non »,
 * « Sans avis »…). Elle n'existe que dans sa question (composition), c'est
 * donc QuestionChoix qui la crée.
 */
public class Proposition {

    private String libelle;

    public Proposition(String libelle) {
        if (libelle == null || libelle.isBlank()) {
            throw new IllegalArgumentException("Une proposition ne peut pas être vide");
        }
        this.libelle = libelle;
    }

    public String getLibelle() {
        return libelle;
    }

    @Override
    public String toString() {
        return libelle;
    }
}
