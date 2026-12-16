package fr.ut2j.questionnaire.modele.resultat;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import fr.ut2j.questionnaire.ExempleBU;
import fr.ut2j.questionnaire.modele.questionnaire.QuestionOuverte;
import fr.ut2j.questionnaire.modele.reponse.ReponseChoix;
import fr.ut2j.questionnaire.modele.reponse.ReponseTexte;
import fr.ut2j.questionnaire.modele.reponse.Soumission;

/**
 * Tests du calcul des résultats, avec les deux soumissions du scénario S4
 * (Léa et Tom). On vérifie les chiffres à la main.
 */
class ResultatsQuestionnaireTest {

    private ExempleBU ex;
    private Soumission sLea;
    private Soumission sTom;

    @BeforeEach
    void preparer() {
        ex = new ExempleBU();
        ex.bu.ouvrir();

        sLea = new Soumission(ex.bu);
        sLea.ajouterReponse(new ReponseChoix(ex.q1, List.of(ex.sallesTravail, ex.salleInfo)));
        sLea.ajouterReponse(new ReponseChoix(ex.q2, List.of(ex.oui)));
        sLea.ajouterReponse(new ReponseTexte(ex.q3, "Ouvrir le dimanche"));

        sTom = new Soumission(ex.bu);
        sTom.ajouterReponse(new ReponseChoix(ex.q1, List.of(ex.sallesTravail)));
        sTom.ajouterReponse(new ReponseChoix(ex.q2, List.of(ex.non)));
        // Tom n'a rien écrit à Q3 (facultative)
    }

    @Test
    void sansAucuneSoumission() {
        ResultatsQuestionnaire res = new ResultatsQuestionnaire(ex.bu, List.of());
        assertEquals(0, res.getNombreReponses());
        assertEquals(3, res.getResultats().size()); // un résultat par question quand même
        ResultatQuestionChoix r2 = (ResultatQuestionChoix) res.getResultat(ex.q2);
        assertEquals(0, r2.getNombreSelections(ex.oui));
    }

    @Test
    void nombreDeReponses() {
        ResultatsQuestionnaire res = new ResultatsQuestionnaire(ex.bu, List.of(sLea, sTom));
        assertEquals(2, res.getNombreReponses());
    }

    @Test
    void unResultatParQuestionDansLOrdre() {
        ResultatsQuestionnaire res = new ResultatsQuestionnaire(ex.bu, List.of(sLea, sTom));
        List<ResultatQuestion> l = res.getResultats();
        assertSame(ex.q1, l.get(0).getQuestion());
        assertSame(ex.q2, l.get(1).getQuestion());
        assertSame(ex.q3, l.get(2).getQuestion());
        assertTrue(l.get(0) instanceof ResultatQuestionChoix);
        assertTrue(l.get(2) instanceof ResultatQuestionOuverte);
    }

    @Test
    void comptageDesPropositions() {
        ResultatsQuestionnaire res = new ResultatsQuestionnaire(ex.bu, List.of(sLea, sTom));
        ResultatQuestionChoix r1 = (ResultatQuestionChoix) res.getResultat(ex.q1);
        assertEquals(2, r1.getNombreSelections(ex.sallesTravail));
        assertEquals(1, r1.getNombreSelections(ex.salleInfo));

        // le détail de Q2 du scénario S4 : Oui 1, Non 1, Sans avis 0
        ResultatQuestionChoix r2 = (ResultatQuestionChoix) res.getResultat(ex.q2);
        assertEquals(1, r2.getNombreSelections(ex.oui));
        assertEquals(1, r2.getNombreSelections(ex.non));
        assertEquals(0, r2.getNombreSelections(ex.sansAvis));
    }

    @Test
    void lesTextesDesQuestionsOuvertes() {
        ResultatsQuestionnaire res = new ResultatsQuestionnaire(ex.bu, List.of(sLea, sTom));
        ResultatQuestionOuverte r3 = (ResultatQuestionOuverte) res.getResultat(ex.q3);
        assertEquals(List.of("Ouvrir le dimanche"), r3.getTextes()); // la réponse vide de Tom n'apparaît pas
    }

    @Test
    void uneQuestionQuiNestPasDansLeQuestionnaire() {
        ResultatsQuestionnaire res = new ResultatsQuestionnaire(ex.bu, List.of(sLea));
        assertNull(res.getResultat(new QuestionOuverte("Ailleurs", false)));
    }
}
