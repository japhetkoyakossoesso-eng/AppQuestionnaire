package fr.ut2j.questionnaire.controleur;

import java.util.ArrayList;
import java.util.List;

import fr.ut2j.questionnaire.modele.questionnaire.ElementQuestionnaire;
import fr.ut2j.questionnaire.modele.questionnaire.Question;
import fr.ut2j.questionnaire.modele.questionnaire.QuestionChoix;
import fr.ut2j.questionnaire.modele.questionnaire.QuestionChoixMultiple;
import fr.ut2j.questionnaire.modele.questionnaire.QuestionChoixUnique;
import fr.ut2j.questionnaire.modele.questionnaire.QuestionOuverte;
import fr.ut2j.questionnaire.modele.questionnaire.Questionnaire;
import fr.ut2j.questionnaire.modele.questionnaire.Section;
import fr.ut2j.questionnaire.modele.utilisateur.Enqueteur;
import fr.ut2j.questionnaire.stockage.DepotQuestionnaires;
import fr.ut2j.questionnaire.vue.VueEditionQuestionnaire;

/**
 * Contrôleur de l'enquêteur qui construit ses questionnaires (UC1 à UC7).
 *
 * Comme dans l'exemple des meubles du cours (CM3), il reçoit les actions de la
 * vue, demande au modèle de se modifier, puis dit à la vue de se mettre à jour
 * (maj) ou d'afficher une erreur. Il ne fait pas de calcul lui-même.
 */
public class ControleurEdition {

    private DepotQuestionnaires depot;
    private VueEditionQuestionnaire vue;
    private Enqueteur enqueteur;
    private Questionnaire enEdition;

    public ControleurEdition(DepotQuestionnaires depot) {
        this.depot = depot;
    }

    public void setVue(VueEditionQuestionnaire v) {
        this.vue = v;
    }

    public Enqueteur getEnqueteur() {
        return enqueteur;
    }

    public Questionnaire getEnEdition() {
        return enEdition;
    }

    /**
     * Appelée par la fenêtre quand quelqu'un choisit le profil enquêteur.
     * Il n'y a pas de mot de passe, on retrouve ses questionnaires par son nom.
     */
    public void connecter(String nom) {
        try {
            enqueteur = new Enqueteur(nom);
        } catch (IllegalArgumentException e) {
            vue.afficherErreur(e.getMessage());
            return;
        }
        enEdition = null;
        vue.afficherListe(mesQuestionnaires());
    }

    // les questionnaires du dépôt écrits par l'enquêteur connecté
    private List<Questionnaire> mesQuestionnaires() {
        List<Questionnaire> l = new ArrayList<>();
        for (Questionnaire q : depot.getQuestionnaires()) {
            if (q.getAuteur().getNom().equals(enqueteur.getNom())) {
                l.add(q);
            }
        }
        return l;
    }

    /** UC1 : créer un questionnaire vide. Il est rangé tout de suite dans le dépôt. */
    public void creerQuestionnaire(String titre, String description) {
        Questionnaire q;
        try {
            q = new Questionnaire(titre, description, enqueteur);
        } catch (IllegalArgumentException e) {
            vue.afficherErreur(e.getMessage());
            return;
        }
        depot.enregistrer(q);
        enEdition = q;
        vue.afficherListe(mesQuestionnaires());
        vue.maj(q);
    }

    /** L'enquêteur choisit dans la liste le questionnaire sur lequel il veut travailler. */
    public void editer(Questionnaire q) {
        enEdition = q;
        vue.maj(q);
    }

    /**
     * Vérifie qu'on a bien un questionnaire en cours et qu'on a encore le
     * droit d'y toucher. Sinon on prévient la vue et on renvoie faux.
     */
    private boolean peutModifier() {
        if (enEdition == null) {
            vue.afficherErreur("Choisissez d'abord un questionnaire");
            return false;
        }
        if (!enEdition.estModifiable()) {
            vue.afficherErreur("Le questionnaire n'est plus modifiable");
            return false;
        }
        return true;
    }

    /** UC3 : ajouter une sous-section à la fin de la section parent. */
    public void ajouterSection(Section parent, String titre) {
        if (!peutModifier()) {
            return;
        }
        try {
            parent.ajouter(new Section(titre));
        } catch (IllegalArgumentException e) {
            vue.afficherErreur(e.getMessage());
            return;
        }
        vue.maj(enEdition.getRacine());
    }

    /**
     * UC4a, UC4b, UC4c : ajouter une question à la fin d'une section (SD 1).
     * Pour une question à choix, il faut au moins 2 propositions.
     *
     * @param propositions ignorées pour une question ouverte
     */
    public void ajouterQuestion(Section s, TypeQuestion type, String intitule, boolean obligatoire,
            List<String> propositions) {
        if (!peutModifier()) {
            return;
        }
        Question q;
        try {
            if (type == TypeQuestion.OUVERTE) {
                q = new QuestionOuverte(intitule, obligatoire);
            } else {
                if (propositions == null || propositions.size() < 2) {
                    vue.afficherErreur("Question incomplète : il faut au moins 2 propositions");
                    return;
                }
                QuestionChoix qc;
                if (type == TypeQuestion.CHOIX_UNIQUE) {
                    qc = new QuestionChoixUnique(intitule, obligatoire);
                } else {
                    qc = new QuestionChoixMultiple(intitule, obligatoire);
                }
                for (String libelle : propositions) {
                    qc.ajouterProposition(libelle);
                }
                q = qc;
            }
            s.ajouter(q);
        } catch (IllegalArgumentException e) {
            // intitulé vide, proposition vide ou en double... le modèle nous dit quoi
            vue.afficherErreur("Question incomplète : " + e.getMessage());
            return;
        }
        vue.maj(enEdition.getRacine());
    }

    /** UC5 : remonter un élément d'un cran dans sa section. */
    public void monter(ElementQuestionnaire e) {
        if (peutModifier() && aUnParent(e)) {
            e.getParent().monter(e);
            vue.maj(enEdition.getRacine());
        }
    }

    /** UC5 : descendre un élément d'un cran dans sa section. */
    public void descendre(ElementQuestionnaire e) {
        if (peutModifier() && aUnParent(e)) {
            e.getParent().descendre(e);
            vue.maj(enEdition.getRacine());
        }
    }

    /** UC6 : supprimer une question ou une section (avec tout ce qu'elle contient). */
    public void supprimer(ElementQuestionnaire e) {
        if (peutModifier() && aUnParent(e)) {
            e.getParent().supprimer(e);
            vue.maj(enEdition.getRacine());
        }
    }

    // la racine n'a pas de parent : on ne peut ni la bouger ni la supprimer
    private boolean aUnParent(ElementQuestionnaire e) {
        if (e == null || e.getParent() == null) {
            vue.afficherErreur("Choisissez une question ou une sous-section");
            return false;
        }
        return true;
    }

    /**
     * UC7 : ouvrir le questionnaire aux participants (SD 2). On compte d'abord
     * les questions (parcours du Composite) : un questionnaire vide est refusé (S5).
     */
    public void ouvrirQuestionnaire(Questionnaire q) {
        if (!q.estModifiable()) {
            vue.afficherErreur("Ce questionnaire est déjà ouvert ou clôturé");
            return;
        }
        int n = q.compterQuestions();
        if (n > 0) {
            q.ouvrir();
            depot.enregistrer(q);
            vue.maj(q);
        } else {
            vue.afficherErreur("Le questionnaire est vide");
        }
    }
}
