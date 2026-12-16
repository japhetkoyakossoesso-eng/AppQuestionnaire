package fr.ut2j.questionnaire;

import fr.ut2j.questionnaire.modele.questionnaire.Proposition;
import fr.ut2j.questionnaire.modele.questionnaire.QuestionChoixMultiple;
import fr.ut2j.questionnaire.modele.questionnaire.QuestionChoixUnique;
import fr.ut2j.questionnaire.modele.questionnaire.QuestionOuverte;
import fr.ut2j.questionnaire.modele.questionnaire.Questionnaire;
import fr.ut2j.questionnaire.modele.questionnaire.Section;
import fr.ut2j.questionnaire.modele.utilisateur.Enqueteur;

/**
 * Le questionnaire « Satisfaction BU » de nos scénarios (S1 à S4), qu'on
 * réutilise dans plusieurs classes de test pour ne pas le réécrire à chaque fois.
 *
 * racine « Satisfaction BU »
 *   ├── q1 « Quels espaces utilisez-vous ? » (choix multiple, obligatoire)
 *   └── section « Horaires »
 *         ├── q2 « Êtes-vous satisfait des horaires ? » (choix unique, obligatoire)
 *         └── q3 « Vos suggestions » (ouverte, facultative)
 */
public class ExempleBU {

    public final Questionnaire bu;
    public final Section horaires;
    public final QuestionChoixMultiple q1;
    public final QuestionChoixUnique q2;
    public final QuestionOuverte q3;
    public final Proposition sallesTravail, salleInfo, oui, non, sansAvis;

    public ExempleBU() {
        bu = new Questionnaire("Satisfaction BU", "Enquête auprès des étudiants", new Enqueteur("Durand"));
        horaires = new Section("Horaires");
        q1 = new QuestionChoixMultiple("Quels espaces utilisez-vous ?", true);
        q1.ajouterProposition("Salles de travail");
        q1.ajouterProposition("Salle informatique");
        q2 = new QuestionChoixUnique("Êtes-vous satisfait des horaires ?", true);
        q2.ajouterProposition("Oui");
        q2.ajouterProposition("Non");
        q2.ajouterProposition("Sans avis");
        q3 = new QuestionOuverte("Vos suggestions", false);

        bu.getRacine().ajouter(q1);
        bu.getRacine().ajouter(horaires);
        horaires.ajouter(q2);
        horaires.ajouter(q3);

        sallesTravail = q1.getPropositions().get(0);
        salleInfo = q1.getPropositions().get(1);
        oui = q2.getPropositions().get(0);
        non = q2.getPropositions().get(1);
        sansAvis = q2.getPropositions().get(2);
    }
}
