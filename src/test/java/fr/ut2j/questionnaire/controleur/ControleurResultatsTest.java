package fr.ut2j.questionnaire.controleur;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import fr.ut2j.questionnaire.ExempleBU;
import fr.ut2j.questionnaire.modele.questionnaire.EtatQuestionnaire;
import fr.ut2j.questionnaire.modele.questionnaire.Questionnaire;
import fr.ut2j.questionnaire.modele.reponse.ReponseChoix;
import fr.ut2j.questionnaire.modele.reponse.Soumission;
import fr.ut2j.questionnaire.modele.resultat.ResultatQuestion;
import fr.ut2j.questionnaire.modele.resultat.ResultatQuestionChoix;
import fr.ut2j.questionnaire.modele.resultat.ResultatsQuestionnaire;
import fr.ut2j.questionnaire.modele.utilisateur.Enqueteur;
import fr.ut2j.questionnaire.stockage.DepotQuestionnaires;
import fr.ut2j.questionnaire.vue.VueResultats;

/**
 * Tests du contrôleur des résultats et de la clôture (SD 4, DSS 3).
 */
class ControleurResultatsTest {

    static class FausseVue extends VueResultats {
        private static final long serialVersionUID = 1L;
        List<Questionnaire> liste;
        int nb = -1;
        ResultatQuestion detail;
        List<String> erreurs = new ArrayList<>();

        FausseVue(ControleurResultats c) {
            super(c);
        }

        @Override public void afficherListe(List<Questionnaire> l) { liste = l; }
        @Override public void maj(int n, ResultatsQuestionnaire res) { nb = n; }
        @Override public void afficherDetail(ResultatQuestion r) { detail = r; }
        @Override public void afficherErreur(String m) { erreurs.add(m); }
    }

    private ExempleBU ex;
    private DepotQuestionnaires depot;
    private ControleurResultats c;
    private FausseVue vue;

    @BeforeEach
    void preparer() {
        ex = new ExempleBU();
        depot = new DepotQuestionnaires();
        depot.enregistrer(ex.bu);
        ex.bu.ouvrir();

        // deux réponses, comme Léa et Tom dans S4
        Soumission s1 = new Soumission(ex.bu);
        s1.ajouterReponse(new ReponseChoix(ex.q1, List.of(ex.sallesTravail)));
        s1.ajouterReponse(new ReponseChoix(ex.q2, List.of(ex.oui)));
        depot.enregistrerSoumission(ex.bu, s1);
        Soumission s2 = new Soumission(ex.bu);
        s2.ajouterReponse(new ReponseChoix(ex.q1, List.of(ex.salleInfo)));
        s2.ajouterReponse(new ReponseChoix(ex.q2, List.of(ex.non)));
        depot.enregistrerSoumission(ex.bu, s2);

        c = new ControleurResultats(depot);
        vue = new FausseVue(c);
        c.setVue(vue);
        c.connecter("Durand"); // l'auteur de « Satisfaction BU »
    }

    @Test
    void chacunNeVoitQueSesQuestionnaires() {
        assertEquals(List.of(ex.bu), vue.liste);

        c.connecter("Martin");
        assertTrue(vue.liste.isEmpty());
        c.voirDetail(ex.q2); // les résultats de Durand ne sont pas restés en mémoire
        assertNull(vue.detail);
    }

    @Test
    void nomVideRefuse() {
        c.connecter("  ");
        assertEquals(1, vue.erreurs.size());
    }

    @Test
    void consulterLesResultats() {
        c.consulterResultats(ex.bu);
        assertEquals(2, vue.nb);
        assertTrue(vue.erreurs.isEmpty());
    }

    @Test
    void voirLeDetailDUneQuestion() {
        c.consulterResultats(ex.bu);
        c.voirDetail(ex.q2);
        assertSame(ex.q2, vue.detail.getQuestion());
        assertEquals(1, ((ResultatQuestionChoix) vue.detail).getNombreSelections(ex.oui));
    }

    @Test
    void voirLeDetailSansAvoirChoisiDeQuestionnaire() {
        c.voirDetail(ex.q2);
        assertNull(vue.detail);
        assertEquals(1, vue.erreurs.size());
    }

    @Test
    void pasDeResultatsPourUnQuestionnaireEnConstruction() {
        Questionnaire brouillon = new Questionnaire("Brouillon", "", new Enqueteur("Durand"));
        depot.enregistrer(brouillon);
        c.consulterResultats(brouillon);
        assertEquals(1, vue.erreurs.size());

        // et il n'apparaît pas dans la liste
        c.consulterQuestionnaires();
        assertEquals(List.of(ex.bu), vue.liste);
    }

    @Test
    void cloturerPuisLesResultatsRestentConsultables() {
        c.cloturerQuestionnaire(ex.bu);
        assertEquals(EtatQuestionnaire.CLOTURE, ex.bu.getEtat());
        assertEquals(2, vue.nb); // la vue a été remise à jour
        assertTrue(depot.getQuestionnairesOuverts().isEmpty());

        c.cloturerQuestionnaire(ex.bu); // une deuxième fois : erreur
        assertEquals(1, vue.erreurs.size());
    }
}
