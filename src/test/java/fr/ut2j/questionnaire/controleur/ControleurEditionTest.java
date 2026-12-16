package fr.ut2j.questionnaire.controleur;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import fr.ut2j.questionnaire.modele.questionnaire.EtatQuestionnaire;
import fr.ut2j.questionnaire.modele.questionnaire.QuestionChoixUnique;
import fr.ut2j.questionnaire.modele.questionnaire.Questionnaire;
import fr.ut2j.questionnaire.modele.questionnaire.Section;
import fr.ut2j.questionnaire.stockage.DepotQuestionnaires;
import fr.ut2j.questionnaire.vue.VueEditionQuestionnaire;

/**
 * Tests du contrôleur d'édition (séquences SD 1 et SD 2), avec une fausse vue
 * comme pour ControleurRemplissageTest.
 */
class ControleurEditionTest {

    static class FausseVue extends VueEditionQuestionnaire {
        private static final long serialVersionUID = 1L;
        List<Questionnaire> liste;
        Questionnaire questionnaireAffiche;
        int nbMajArbre;
        List<String> erreurs = new ArrayList<>();

        FausseVue(ControleurEdition c) {
            super(c);
        }

        @Override public void afficherListe(List<Questionnaire> l) { liste = l; }
        @Override public void maj(Questionnaire q) { questionnaireAffiche = q; }
        @Override public void maj(Section racine) { nbMajArbre++; }
        @Override public void afficherErreur(String m) { erreurs.add(m); }
    }

    private DepotQuestionnaires depot;
    private ControleurEdition c;
    private FausseVue vue;

    @BeforeEach
    void preparer() {
        depot = new DepotQuestionnaires();
        c = new ControleurEdition(depot);
        vue = new FausseVue(c);
        c.setVue(vue);
        c.connecter("Durand");
    }

    @Test
    void creerUnQuestionnaire() {
        c.creerQuestionnaire("Satisfaction BU", "");
        Questionnaire q = c.getEnEdition();
        assertEquals("Satisfaction BU", q.getTitre());
        assertEquals("Durand", q.getAuteur().getNom());
        assertSame(q, vue.questionnaireAffiche);
        assertEquals(List.of(q), depot.getQuestionnaires());
        assertEquals(List.of(q), vue.liste);
    }

    @Test
    void unTitreVideEstRefuse() {
        c.creerQuestionnaire("", "");
        assertEquals(1, vue.erreurs.size());
        assertTrue(depot.getQuestionnaires().isEmpty());
    }

    @Test
    void ajouterUneQuestionAChoixUnique() {
        // SD 1 : Q2 dans la section « Horaires »
        c.creerQuestionnaire("Satisfaction BU", "");
        Section racine = c.getEnEdition().getRacine();
        c.ajouterSection(racine, "Horaires");
        Section horaires = (Section) racine.getElements().get(0);
        c.ajouterQuestion(horaires, TypeQuestion.CHOIX_UNIQUE, "Êtes-vous satisfait des horaires ?", true,
                List.of("Oui", "Non", "Sans avis"));

        assertEquals(1, horaires.getElements().size());
        QuestionChoixUnique q2 = (QuestionChoixUnique) horaires.getElements().get(0);
        assertEquals(3, q2.getPropositions().size());
        assertEquals(2, vue.nbMajArbre); // une fois pour la section, une fois pour la question
        assertTrue(vue.erreurs.isEmpty());
    }

    @Test
    void questionIncompleteRefusee() {
        c.creerQuestionnaire("Satisfaction BU", "");
        Section racine = c.getEnEdition().getRacine();
        c.ajouterQuestion(racine, TypeQuestion.CHOIX_MULTIPLE, "Quels espaces ?", true, List.of("Une seule"));
        c.ajouterQuestion(racine, TypeQuestion.OUVERTE, "  ", false, null);
        assertEquals(2, vue.erreurs.size());
        assertEquals(0, racine.getElements().size());
    }

    @Test
    void monterDescendreSupprimer() {
        c.creerQuestionnaire("Test", "");
        Section racine = c.getEnEdition().getRacine();
        c.ajouterQuestion(racine, TypeQuestion.OUVERTE, "A", false, null);
        c.ajouterQuestion(racine, TypeQuestion.OUVERTE, "B", false, null);
        c.monter(racine.getElements().get(1));
        assertEquals("B", racine.getElements().get(0).getLibelle());
        c.supprimer(racine.getElements().get(0));
        assertEquals(1, racine.getElements().size());

        c.supprimer(racine); // la racine ne se supprime pas
        assertEquals(1, vue.erreurs.size());
    }

    @Test
    void ouvrirUnQuestionnaireVideEstRefuse() {
        // scénario S5
        c.creerQuestionnaire("Test", "");
        c.ouvrirQuestionnaire(c.getEnEdition());
        assertEquals(EtatQuestionnaire.EN_CONSTRUCTION, c.getEnEdition().getEtat());
        assertEquals(List.of("Le questionnaire est vide"), vue.erreurs);
    }

    @Test
    void ouvrirPuisPlusRienNeBouge() {
        c.creerQuestionnaire("Satisfaction BU", "");
        Questionnaire q = c.getEnEdition();
        c.ajouterQuestion(q.getRacine(), TypeQuestion.OUVERTE, "Vos suggestions", false, null);
        c.ouvrirQuestionnaire(q);
        assertEquals(EtatQuestionnaire.OUVERT, q.getEtat());
        assertEquals(List.of(q), depot.getQuestionnairesOuverts());

        // une fois ouvert, on ne peut plus rien ajouter
        c.ajouterQuestion(q.getRacine(), TypeQuestion.OUVERTE, "En plus", false, null);
        assertEquals(1, q.compterQuestions());
        assertEquals(1, vue.erreurs.size());
    }

    @Test
    void chaqueEnqueteurNeVoitQueSesQuestionnaires() {
        c.creerQuestionnaire("Celui de Durand", "");
        c.connecter("Martin");
        assertTrue(vue.liste.isEmpty());
        c.connecter("Durand");
        assertEquals(1, vue.liste.size());
    }
}
