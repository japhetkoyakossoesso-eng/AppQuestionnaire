package fr.ut2j.questionnaire.controleur;

import java.util.ArrayList;
import java.util.List;

import fr.ut2j.questionnaire.modele.questionnaire.Question;
import fr.ut2j.questionnaire.modele.questionnaire.Questionnaire;
import fr.ut2j.questionnaire.modele.resultat.ResultatsQuestionnaire;
import fr.ut2j.questionnaire.stockage.DepotQuestionnaires;
import fr.ut2j.questionnaire.vue.VueResultats;

/**
 * Contrôleur des résultats et de la clôture (UC8 à UC12, SD 4).
 * La clôture est ici parce que, dans la DSS 3, l'enquêteur clôture depuis
 * l'écran des résultats.
 */
public class ControleurResultats {

    private DepotQuestionnaires depot;
    private VueResultats vue;
    private ResultatsQuestionnaire resultats;

    public ControleurResultats(DepotQuestionnaires depot) {
        this.depot = depot;
    }

    public void setVue(VueResultats v) {
        this.vue = v;
    }

    public ResultatsQuestionnaire getResultats() {
        return resultats;
    }

    /**
     * Donne à la vue les questionnaires qui ont des résultats, c'est-à-dire
     * ceux qui ont déjà été ouverts. Cette opération n'était pas sur le
     * diagramme de classes : on s'est rendu compte en codant la vue qu'il
     * fallait bien que quelqu'un lui envoie la liste.
     */
    public void consulterQuestionnaires() {
        List<Questionnaire> l = new ArrayList<>();
        for (Questionnaire q : depot.getQuestionnaires()) {
            if (!q.estModifiable()) {
                l.add(q);
            }
        }
        vue.afficherListe(l);
    }

    /** UC9 et UC10 : calculer les résultats et le nombre de réponses (SD 4). */
    public void consulterResultats(Questionnaire q) {
        if (q.estModifiable()) {
            vue.afficherErreur("Ce questionnaire n'est pas encore ouvert, il n'a pas de résultats");
            return;
        }
        resultats = new ResultatsQuestionnaire(q, depot.getSoumissions(q));
        int nb = resultats.getNombreReponses();
        vue.maj(nb, resultats);
    }

    /** UC11 et UC12 : le détail d'une question. */
    public void voirDetail(Question q) {
        if (resultats == null || resultats.getResultat(q) == null) {
            vue.afficherErreur("Choisissez d'abord un questionnaire");
            return;
        }
        vue.afficherDetail(resultats.getResultat(q));
    }

    /** UC8 : clôturer. Ensuite on recalcule pour que la vue montre le nouvel état. */
    public void cloturerQuestionnaire(Questionnaire q) {
        try {
            q.cloturer();
        } catch (IllegalStateException e) {
            vue.afficherErreur(e.getMessage());
            return;
        }
        consulterResultats(q);
    }
}
