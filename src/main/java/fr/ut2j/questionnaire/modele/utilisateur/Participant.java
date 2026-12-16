package fr.ut2j.questionnaire.modele.utilisateur;

/**
 * Remplit et soumet un questionnaire ouvert. Ses réponses restent anonymes :
 * la soumission ne garde pas de lien vers lui.
 */
public class Participant extends Utilisateur {

    public Participant(String nom) {
        super(nom);
    }
}
