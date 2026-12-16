package fr.ut2j.questionnaire.controleur;

import java.util.List;

import fr.ut2j.questionnaire.modele.questionnaire.Proposition;
import fr.ut2j.questionnaire.modele.questionnaire.QuestionChoix;
import fr.ut2j.questionnaire.modele.questionnaire.QuestionOuverte;
import fr.ut2j.questionnaire.modele.questionnaire.Questionnaire;
import fr.ut2j.questionnaire.modele.questionnaire.Section;
import fr.ut2j.questionnaire.modele.reponse.ReponseChoix;
import fr.ut2j.questionnaire.modele.reponse.ReponseInvalideException;
import fr.ut2j.questionnaire.modele.reponse.ReponseTexte;
import fr.ut2j.questionnaire.modele.reponse.Soumission;
import fr.ut2j.questionnaire.modele.utilisateur.Participant;
import fr.ut2j.questionnaire.stockage.DepotQuestionnaires;
import fr.ut2j.questionnaire.vue.VueRemplissage;

/**
 * Contrôleur du participant qui remplit un questionnaire (UC13 à UC17).
 * Il suit le diagramme d'états de la soumission (etats-2-soumission) et la
 * séquence SD 3.
 */
public class ControleurRemplissage {

    private DepotQuestionnaires depot;
    private VueRemplissage vue;
    private Participant participant;
    private Soumission enCours;

    public ControleurRemplissage(DepotQuestionnaires depot) {
        this.depot = depot;
    }

    public void setVue(VueRemplissage v) {
        this.vue = v;
    }

    public Participant getParticipant() {
        return participant;
    }

    public Soumission getEnCours() {
        return enCours;
    }

    /** Appelée par la fenêtre quand quelqu'un choisit le profil participant. */
    public void connecter(String nom) {
        try {
            participant = new Participant(nom);
        } catch (IllegalArgumentException e) {
            vue.afficherErreur(e.getMessage());
            return;
        }
        consulterQuestionnairesOuverts();
    }

    /** UC13 : la liste des questionnaires auxquels on peut répondre. */
    public void consulterQuestionnairesOuverts() {
        vue.afficherListe(depot.getQuestionnairesOuverts());
    }

    /**
     * UC14 : le participant commence à remplir un questionnaire. On crée une
     * soumission vide et on affiche la première section (la racine).
     * S'il recommence, l'ancienne soumission non envoyée est simplement oubliée.
     */
    public void choisirQuestionnaire(Questionnaire q) {
        if (!q.estOuvert()) {
            vue.afficherErreur("Ce questionnaire n'est pas ouvert");
            return;
        }
        enCours = new Soumission(q);
        vue.afficherSection(q.getRacine());
    }

    /** UC15 : réponse à une question à choix (on reçoit toutes les propositions cochées). */
    public void repondre(QuestionChoix q, List<Proposition> choix) {
        if (enCours != null) {
            enCours.ajouterReponse(new ReponseChoix(q, choix));
        }
    }

    /** UC15 : réponse à une question ouverte. */
    public void repondre(QuestionOuverte q, String texte) {
        if (enCours != null) {
            enCours.ajouterReponse(new ReponseTexte(q, texte));
        }
    }

    /** Changer de section ne touche pas à la soumission, les réponses sont gardées. */
    public void allerSection(Section s) {
        vue.afficherSection(s);
    }

    /**
     * UC16 et UC17 : envoyer ses réponses (SD 3).
     * Trois cas : le questionnaire a été clôturé entre-temps, une réponse ne va
     * pas (on renvoie le participant sur la section de la question fautive, S3),
     * ou tout est bon et on enregistre (S2).
     */
    public void soumettre() {
        if (enCours == null) {
            vue.afficherErreur("Choisissez d'abord un questionnaire");
            return;
        }
        Questionnaire q = enCours.getQuestionnaire();
        if (!q.estOuvert()) {
            vue.afficherErreur("Le questionnaire est clôturé, vos réponses ne peuvent plus être envoyées");
            enCours = null;
            return;
        }
        try {
            enCours.valider();
        } catch (ReponseInvalideException e) {
            vue.afficherSection(e.getQuestion().getParent());
            vue.afficherErreur(e.getMessage());
            return;
        }
        depot.enregistrerSoumission(q, enCours);
        enCours = null;
        vue.afficherConfirmation();
    }
}
