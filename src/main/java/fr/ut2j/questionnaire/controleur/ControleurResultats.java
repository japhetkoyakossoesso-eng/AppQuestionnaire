package fr.ut2j.questionnaire.controleur;

import java.util.ArrayList;
import java.util.List;

import fr.ut2j.questionnaire.modele.questionnaire.Question;
import fr.ut2j.questionnaire.modele.questionnaire.Questionnaire;
import fr.ut2j.questionnaire.modele.resultat.ResultatsQuestionnaire;
import fr.ut2j.questionnaire.modele.utilisateur.Enqueteur;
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
    private Enqueteur enqueteur;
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

    /** Appelée par la fenêtre quand quelqu'un choisit le profil enquêteur. */
    public void connecter(String nom) {
        try {
            enqueteur = new Enqueteur(nom);
        } catch (IllegalArgumentException e) {
            vue.afficherErreur(e.getMessage());
            return;
        }
        resultats = null;
        consulterQuestionnaires();
    }

    /**
     * Donne à la vue les questionnaires de l'enquêteur connecté qui ont des
     * résultats, c'est-à-dire ceux qui ont déjà été ouverts. On ne montre pas
     * ceux des autres : seul le créateur peut voir les résultats et clôturer.
     */
    public void consulterQuestionnaires() {
        List<Questionnaire> l = new ArrayList<>();
        for (Questionnaire q : depot.getQuestionnaires()) {
            boolean estLeSien = enqueteur != null && q.getAuteur().getNom().equals(enqueteur.getNom());
            if (estLeSien && !q.estModifiable()) {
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
