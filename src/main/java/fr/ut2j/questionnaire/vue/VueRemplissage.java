package fr.ut2j.questionnaire.vue;

import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.FlowLayout;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.ButtonGroup;
import javax.swing.DefaultListModel;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JRadioButton;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.ListSelectionModel;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;

import fr.ut2j.questionnaire.controleur.ControleurRemplissage;
import fr.ut2j.questionnaire.modele.questionnaire.ElementQuestionnaire;
import fr.ut2j.questionnaire.modele.questionnaire.Proposition;
import fr.ut2j.questionnaire.modele.questionnaire.Question;
import fr.ut2j.questionnaire.modele.questionnaire.QuestionChoix;
import fr.ut2j.questionnaire.modele.questionnaire.QuestionChoixUnique;
import fr.ut2j.questionnaire.modele.questionnaire.QuestionOuverte;
import fr.ut2j.questionnaire.modele.questionnaire.Questionnaire;
import fr.ut2j.questionnaire.modele.questionnaire.Section;

/**
 * L'écran du participant : il choisit un questionnaire ouvert puis le remplit
 * section par section.
 *
 * Une « page » correspond à une section qui contient directement des
 * questions. Les boutons Précédent et Suivant passent d'une page à l'autre,
 * dans l'ordre de l'arbre. La vue garde ce que le participant a coché ou tapé
 * pour pouvoir le réafficher quand il revient sur une page, mais c'est le
 * contrôleur qui range les réponses dans la soumission.
 */
public class VueRemplissage extends JPanel {

    private static final long serialVersionUID = 1L;

    private ControleurRemplissage controleur;

    private DefaultListModel<Questionnaire> modeleListe = new DefaultListModel<>();
    private JList<Questionnaire> liste = new JList<>(modeleListe);
    private JLabel titreSection = new JLabel("Choisissez un questionnaire dans la liste");
    private JPanel zoneQuestions = new JPanel();
    private JButton boutonPrecedent = new Style.Bouton("< Section précédente", Style.BLEU, false);
    private JButton boutonSuivant = new Style.Bouton("Section suivante >", Style.BLEU, false);
    private JButton boutonSoumettre = new Style.Bouton("Envoyer mes réponses", Style.BLEU, true);

    private List<Section> pages = new ArrayList<>();
    private int pageCourante = -1;
    private String description = "";
    // ce que le participant a déjà saisi, pour le réafficher
    private Map<QuestionChoix, Set<Proposition>> coches = new HashMap<>();
    private Map<QuestionOuverte, String> textes = new HashMap<>();

    public VueRemplissage(ControleurRemplissage c) {
        this.controleur = c;
        setLayout(new BorderLayout(20, 14));
        setBackground(Style.FOND);
        setBorder(BorderFactory.createEmptyBorder(18, 20, 14, 20));

        liste.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        liste.setCellRenderer(new VueEditionQuestionnaire.RenduQuestionnaire());
        JPanel gauche = Style.bloc("Questionnaires ouverts", liste);
        gauche.setPreferredSize(new java.awt.Dimension(290, 0));
        add(gauche, BorderLayout.WEST);

        JPanel centre = new JPanel(new BorderLayout(0, 12));
        centre.setOpaque(false);
        Style.titre(titreSection);
        centre.add(titreSection, BorderLayout.NORTH);
        zoneQuestions.setLayout(new BoxLayout(zoneQuestions, BoxLayout.Y_AXIS));
        // on met les questions en haut d'un BorderLayout pour qu'elles ne s'étirent pas sur toute la hauteur
        zoneQuestions.setOpaque(false);
        JPanel haut = new JPanel(new BorderLayout());
        haut.setBackground(Style.FOND);
        haut.add(zoneQuestions, BorderLayout.NORTH);
        centre.add(Style.defilant(haut, Style.FOND), BorderLayout.CENTER);
        add(centre, BorderLayout.CENTER);

        JPanel bas = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        bas.setOpaque(false);
        bas.add(Style.sousTitre("* = obligatoire   "));
        bas.add(boutonPrecedent);
        bas.add(boutonSuivant);
        bas.add(boutonSoumettre);
        add(bas, BorderLayout.SOUTH);

        liste.addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting() && liste.getSelectedValue() != null) {
                choisir(liste.getSelectedValue());
            }
        });
        boutonPrecedent.addActionListener(e -> cliquerSectionPrecedente());
        boutonSuivant.addActionListener(e -> cliquerSectionSuivante());
        boutonSoumettre.addActionListener(e -> cliquerSoumettre());
        majBoutons();
    }

    // ===================== appelées par le contrôleur =====================

    public void afficherListe(List<Questionnaire> questionnaires) {
        modeleListe.clear();
        for (Questionnaire q : questionnaires) {
            modeleListe.addElement(q);
        }
        if (questionnaires.isEmpty()) {
            titreSection.setText("Aucun questionnaire n'est ouvert pour le moment");
        }
    }

    /**
     * Affiche les questions d'une section. Si c'est une section sans question
     * directe (par exemple une racine qui ne contient que des sous-sections),
     * on affiche la première page qui en a.
     */
    public void afficherSection(Section s) {
        if (!pagesCorrespondent(s)) {
            preparerPages(racineDe(s));
        }
        int i = pages.indexOf(s);
        pageCourante = (i >= 0) ? i : (pages.isEmpty() ? -1 : 0);
        dessinerPage();
    }

    public void afficherErreur(String message) {
        // les messages du modèle commencent par une minuscule
        message = message.substring(0, 1).toUpperCase() + message.substring(1);
        JOptionPane.showMessageDialog(this, message, "Réponse à corriger", JOptionPane.WARNING_MESSAGE);
    }

    public void afficherConfirmation() {
        JOptionPane.showMessageDialog(this, "Merci ! Vos réponses ont bien été enregistrées.");
        vider();
        controleur.consulterQuestionnairesOuverts();
    }

    /** Revient à l'écran de départ, pour que le participant suivant ne voie pas les réponses du précédent. */
    public void vider() {
        pages.clear();
        pageCourante = -1;
        coches.clear();
        textes.clear();
        zoneQuestions.removeAll();
        zoneQuestions.revalidate();
        zoneQuestions.repaint();
        titreSection.setText("Choisissez un questionnaire dans la liste");
        liste.clearSelection();
        majBoutons();
    }

    // ===================== les pages =====================

    private boolean pagesCorrespondent(Section s) {
        return !pages.isEmpty() && racineDe(pages.get(0)) == racineDe(s);
    }

    private static Section racineDe(Section s) {
        while (s.getParent() != null) {
            s = s.getParent();
        }
        return s;
    }

    private void preparerPages(Section racine) {
        pages.clear();
        coches.clear();
        textes.clear();
        ajouterPages(racine);
    }

    // parcours en profondeur : une section est une page si elle a au moins une question directe
    private void ajouterPages(Section s) {
        boolean aDesQuestions = false;
        for (ElementQuestionnaire e : s.getElements()) {
            if (e instanceof Question) {
                aDesQuestions = true;
            }
        }
        if (aDesQuestions) {
            pages.add(s);
        }
        for (ElementQuestionnaire e : s.getElements()) {
            if (e instanceof Section) {
                ajouterPages((Section) e);
            }
        }
    }

    private void dessinerPage() {
        zoneQuestions.removeAll();
        if (pageCourante >= 0) {
            Section s = pages.get(pageCourante);
            titreSection.setText(s.getLibelle() + "   (page " + (pageCourante + 1) + " sur " + pages.size() + ")");
            // la description est affichée au début du questionnaire (DSS 2)
            if (pageCourante == 0 && !description.isEmpty()) {
                zoneQuestions.add(texteDescription());
                zoneQuestions.add(Box.createVerticalStrut(14));
            }
            for (ElementQuestionnaire e : s.getElements()) {
                if (e instanceof QuestionChoix) {
                    zoneQuestions.add(panneauChoix((QuestionChoix) e));
                } else if (e instanceof QuestionOuverte) {
                    zoneQuestions.add(panneauOuverte((QuestionOuverte) e));
                }
                zoneQuestions.add(Box.createVerticalStrut(14));
            }
        }
        zoneQuestions.revalidate();
        zoneQuestions.repaint();
        majBoutons();
    }

    private JTextArea texteDescription() {
        JTextArea t = new JTextArea(description);
        t.setEditable(false);
        t.setFocusable(false);
        t.setLineWrap(true);
        t.setWrapStyleWord(true);
        t.setOpaque(false);
        t.setBorder(null);
        t.setForeground(Style.TEXTE_DISCRET);
        t.setAlignmentX(Component.LEFT_ALIGNMENT);
        return t;
    }

    // un cadre par question, avec l'intitulé en gras au-dessus des réponses possibles
    private JPanel cadre(Question q) {
        JPanel p = new Style.Carte();
        p.setLayout(new BoxLayout(p, BoxLayout.Y_AXIS));
        p.setAlignmentX(Component.LEFT_ALIGNMENT);
        p.setBorder(BorderFactory.createEmptyBorder(14, 16, 14, 16));
        JLabel intitule = new JLabel(q.getLibelle() + (q.estObligatoire() ? " *" : ""));
        intitule.setFont(intitule.getFont().deriveFont(java.awt.Font.BOLD, 15f));
        p.add(intitule);
        p.add(Box.createVerticalStrut(8));
        return p;
    }

    // des boutons radio pour un choix unique, des cases à cocher pour un choix multiple
    private JPanel panneauChoix(QuestionChoix q) {
        JPanel p = cadre(q);
        Set<Proposition> dejaCochees = coches.getOrDefault(q, new LinkedHashSet<>());
        ButtonGroup groupe = new ButtonGroup();
        for (Proposition prop : q.getPropositions()) {
            if (q instanceof QuestionChoixUnique) {
                JRadioButton b = new JRadioButton(prop.getLibelle(), dejaCochees.contains(prop));
                groupe.add(b);
                b.addActionListener(e -> cocher(q, prop));
                p.add(b);
            } else {
                JCheckBox b = new JCheckBox(prop.getLibelle(), dejaCochees.contains(prop));
                b.addActionListener(e -> cocher(q, prop));
                p.add(b);
            }
        }
        return p;
    }

    private JPanel panneauOuverte(QuestionOuverte q) {
        JPanel p = cadre(q);
        JTextArea zone = new JTextArea(textes.getOrDefault(q, ""), 3, 40);
        zone.setLineWrap(true);
        zone.setWrapStyleWord(true);
        zone.setBorder(BorderFactory.createEmptyBorder(6, 8, 6, 8));
        zone.getDocument().addDocumentListener(new DocumentListener() {
            @Override public void insertUpdate(DocumentEvent e) { saisir(q, zone.getText()); }
            @Override public void removeUpdate(DocumentEvent e) { saisir(q, zone.getText()); }
            @Override public void changedUpdate(DocumentEvent e) { saisir(q, zone.getText()); }
        });
        JScrollPane sp = new JScrollPane(zone);
        sp.setBorder(BorderFactory.createLineBorder(Style.BORDURE));
        sp.setAlignmentX(Component.LEFT_ALIGNMENT);
        sp.setMaximumSize(new java.awt.Dimension(Integer.MAX_VALUE, 80));
        p.add(sp);
        return p;
    }

    private void majBoutons() {
        boutonPrecedent.setEnabled(pageCourante > 0);
        boutonSuivant.setEnabled(pageCourante >= 0 && pageCourante < pages.size() - 1);
        boutonSoumettre.setEnabled(pageCourante >= 0);
    }

    // ===================== les actions de l'utilisateur =====================

    private void choisir(Questionnaire q) {
        preparerPages(q.getRacine());
        description = q.getDescription();
        controleur.choisirQuestionnaire(q);
    }

    /**
     * Le participant clique sur une proposition. Pour un choix unique, elle
     * remplace l'ancienne ; pour un choix multiple, on coche ou décoche.
     * On envoie ensuite toute la liste au contrôleur.
     */
    private void cocher(QuestionChoix q, Proposition p) {
        Set<Proposition> s = coches.computeIfAbsent(q, k -> new LinkedHashSet<>());
        if (q instanceof QuestionChoixUnique) {
            s.clear();
            s.add(p);
        } else if (!s.remove(p)) {
            s.add(p);
        }
        controleur.repondre(q, new ArrayList<>(s));
    }

    private void saisir(QuestionOuverte q, String texte) {
        textes.put(q, texte);
        controleur.repondre(q, texte);
    }

    private void cliquerSectionSuivante() {
        if (pageCourante < pages.size() - 1) {
            controleur.allerSection(pages.get(pageCourante + 1));
        }
    }

    private void cliquerSectionPrecedente() {
        if (pageCourante > 0) {
            controleur.allerSection(pages.get(pageCourante - 1));
        }
    }

    private void cliquerSoumettre() {
        controleur.soumettre();
    }
}
