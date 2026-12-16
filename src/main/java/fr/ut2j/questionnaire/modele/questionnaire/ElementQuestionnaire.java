package fr.ut2j.questionnaire.modele.questionnaire;

import java.util.List;

/**
 * Le « Composant » du patron Composite (CM2, l'exemple des colis).
 *
 * Tout ce qu'on range dans un questionnaire est un ElementQuestionnaire :
 * soit une Section (le contenant), soit une Question (la feuille).
 * Dans le cours c'est une interface, mais nous avons pris une classe abstraite
 * pour pouvoir écrire une seule fois le lien vers la section parente.
 */
public abstract class ElementQuestionnaire {

    // null pour la section racine, sinon la section qui contient l'élément
    private Section parent;

    /**
     * @return la section qui contient cet élément, ou null si c'est la racine
     *         (ou si l'élément n'a pas encore été rangé quelque part)
     */
    public Section getParent() {
        return parent;
    }

    /**
     * Appelée uniquement par Section, dans ajouter() et supprimer(), pour que
     * les deux bouts du lien restent cohérents. C'est pour ça qu'elle est protégée.
     */
    protected void setParent(Section s) {
        this.parent = s;
    }

    /** Le texte à afficher : le titre d'une section ou l'intitulé d'une question. */
    public abstract String getLibelle();

    /** Nombre de questions contenues dans l'élément (1 pour une question). */
    public abstract int compterQuestions();

    /** Toutes les questions de l'élément, dans l'ordre d'affichage. */
    public abstract List<Question> getQuestions();

    /**
     * On renvoie le libellé : comme ça un JTree ou une JList côté Swing
     * affiche directement quelque chose de lisible.
     */
    @Override
    public String toString() {
        return getLibelle();
    }
}
