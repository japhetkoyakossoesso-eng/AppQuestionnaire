package fr.ut2j.questionnaire.modele.reponse;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import fr.ut2j.questionnaire.ExempleBU;
import fr.ut2j.questionnaire.modele.questionnaire.QuestionOuverte;

/**
 * Tests de la soumission : ajout et remplacement des réponses, et surtout
 * valider(), qui doit s'arrêter sur la première question qui pose problème
 * (scénarios S2 et S3).
 */
class SoumissionTest {

    private ExempleBU ex;
    private Soumission s;

    @BeforeEach
    void preparer() {
        ex = new ExempleBU();
        ex.bu.ouvrir();
        s = new Soumission(ex.bu);
    }

    @Test
    void auDebutIlNYAAucuneReponse() {
        assertSame(ex.bu, s.getQuestionnaire());
        assertEquals(0, s.getReponses().size());
        assertNull(s.getReponse(ex.q1));
    }

    @Test
    void retrouverUneReponseParSaQuestion() {
        ReponseTexte r = new ReponseTexte(ex.q3, "Ouvrir le dimanche");
        s.ajouterReponse(r);
        assertSame(r, s.getReponse(ex.q3));
        assertNull(s.getReponse(ex.q2));
    }

    @Test
    void unNouveauChoixRemplaceLAncien() {
        // le participant change d'avis : on ne doit garder que la dernière réponse
        s.ajouterReponse(new ReponseChoix(ex.q2, List.of(ex.oui)));
        ReponseChoix nouvelle = new ReponseChoix(ex.q2, List.of(ex.non));
        s.ajouterReponse(nouvelle);
        assertEquals(1, s.getReponses().size());
        assertSame(nouvelle, s.getReponse(ex.q2));
    }

    @Test
    void uneQuestionDUnAutreQuestionnaireEstRefusee() {
        QuestionOuverte intruse = new QuestionOuverte("Question d'ailleurs", false);
        assertThrows(IllegalArgumentException.class, () -> s.ajouterReponse(new ReponseTexte(intruse, "...")));
    }

    @Test
    void soumissionCompleteValide() {
        // scénario S2 : Léa répond à tout
        s.ajouterReponse(new ReponseChoix(ex.q1, List.of(ex.sallesTravail, ex.salleInfo)));
        s.ajouterReponse(new ReponseChoix(ex.q2, List.of(ex.oui)));
        s.ajouterReponse(new ReponseTexte(ex.q3, "Plus de prises électriques"));
        assertDoesNotThrow(() -> s.valider());
    }

    @Test
    void laQuestionFacultativePeutResterVide() {
        s.ajouterReponse(new ReponseChoix(ex.q1, List.of(ex.sallesTravail)));
        s.ajouterReponse(new ReponseChoix(ex.q2, List.of(ex.non)));
        assertDoesNotThrow(() -> s.valider());
    }

    @Test
    void oubliDUneQuestionObligatoire() {
        // scénario S3 : Tom a oublié Q2 ; l'exception doit dire laquelle
        s.ajouterReponse(new ReponseChoix(ex.q1, List.of(ex.sallesTravail)));
        ReponseInvalideException e = assertThrows(ReponseInvalideException.class, () -> s.valider());
        assertSame(ex.q2, e.getQuestion());
        // et grâce au parent, on sait qu'il faut revenir à la section « Horaires »
        assertSame(ex.horaires, e.getQuestion().getParent());
    }

    @Test
    void laPremiereErreurArreteTout() {
        // rien de rempli : c'est Q1 (la première dans l'ordre) qui doit être signalée
        ReponseInvalideException e = assertThrows(ReponseInvalideException.class, () -> s.valider());
        assertSame(ex.q1, e.getQuestion());
    }

    @Test
    void deuxChoixPourUneQuestionAChoixUnique() {
        s.ajouterReponse(new ReponseChoix(ex.q1, List.of(ex.sallesTravail)));
        s.ajouterReponse(new ReponseChoix(ex.q2, List.of(ex.oui, ex.non)));
        ReponseInvalideException e = assertThrows(ReponseInvalideException.class, () -> s.valider());
        assertSame(ex.q2, e.getQuestion());
    }
}
