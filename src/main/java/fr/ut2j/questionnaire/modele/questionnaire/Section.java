package fr.ut2j.questionnaire.modele.questionnaire;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Le « Contenant » du patron Composite : une section regroupe des questions
 * et éventuellement des sous-sections. L'ordre des éléments compte (c'est
 * l'ordre dans lequel le participant les verra), d'où la liste.
 */
public class Section extends ElementQuestionnaire {

    private String titre;
    private List<ElementQuestionnaire> elements;

    /**
     * @param titre le titre de la section, il ne doit pas être vide
     */
    public Section(String titre) {
        if (titre == null || titre.isBlank()) {
            throw new IllegalArgumentException("Une section doit avoir un titre");
        }
        this.titre = titre;
        this.elements = new ArrayList<>();
    }

    @Override
    public String getLibelle() {
        return titre;
    }

    /**
     * Range un élément à la fin de la section (comme dans SD 1) et met à jour
     * son parent. On refuse un élément qui est déjà rangé ailleurs, et on refuse
     * aussi de mettre une section dans elle-même ou dans une de ses
     * sous-sections, sinon l'arbre ferait une boucle et compterQuestions()
     * ne s'arrêterait jamais.
     *
     * @param e la section ou la question à ajouter
     */
    public void ajouter(ElementQuestionnaire e) {
        if (e == null) {
            throw new IllegalArgumentException("Rien à ajouter");
        }
        if (e.getParent() != null) {
            throw new IllegalArgumentException("« " + e.getLibelle() + " » est déjà dans une section");
        }
        // on remonte depuis this : si on retombe sur e, c'est qu'il y aurait une boucle
        Section s = this;
        while (s != null) {
            if (s == e) {
                throw new IllegalArgumentException("Une section ne peut pas se contenir elle-même");
            }
            s = s.getParent();
        }
        elements.add(e);
        e.setParent(this);
    }

    /**
     * Retire un élément de la section (et tout ce qu'il contient, si c'est une
     * sous-section). Il n'a plus de parent après ça.
     */
    public void supprimer(ElementQuestionnaire e) {
        if (elements.remove(e)) {
            e.setParent(null);
        }
    }

    /**
     * Échange l'élément avec celui d'avant. S'il est déjà le premier,
     * on ne fait rien (pas la peine de lever une erreur pour ça).
     */
    public void monter(ElementQuestionnaire e) {
        int i = indiceDe(e);
        if (i > 0) {
            Collections.swap(elements, i, i - 1);
        }
    }

    /** Pareil que monter(), mais avec l'élément d'après. */
    public void descendre(ElementQuestionnaire e) {
        int i = indiceDe(e);
        if (i < elements.size() - 1) {
            Collections.swap(elements, i, i + 1);
        }
    }

    // position de e dans la section, avec une erreur claire s'il n'y est pas
    private int indiceDe(ElementQuestionnaire e) {
        int i = elements.indexOf(e);
        if (i == -1) {
            throw new IllegalArgumentException("Cet élément n'est pas dans la section « " + titre + " »");
        }
        return i;
    }

    /**
     * @return les éléments dans l'ordre. La liste n'est pas modifiable :
     *         il faut passer par ajouter() / supprimer() pour que les parents
     *         restent justes.
     */
    public List<ElementQuestionnaire> getElements() {
        return Collections.unmodifiableList(elements);
    }

    /**
     * Le cœur du Composite (SD 2) : on demande à chaque élément combien il a
     * de questions et on fait la somme. Une sous-section refait la même chose
     * chez elle, c'est récursif sans qu'on ait besoin de tester le type.
     */
    @Override
    public int compterQuestions() {
        int n = 0;
        for (ElementQuestionnaire e : elements) {
            n = n + e.compterQuestions();
        }
        return n;
    }

    /** Même principe que compterQuestions(), mais on récupère les questions (SD 3). */
    @Override
    public List<Question> getQuestions() {
        List<Question> questions = new ArrayList<>();
        for (ElementQuestionnaire e : elements) {
            questions.addAll(e.getQuestions());
        }
        return questions;
    }
}
