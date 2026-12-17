package fr.ut2j.questionnaire.vue;

import java.awt.BorderLayout;
import java.awt.GridBagLayout;
import java.awt.GridLayout;

import javax.swing.BorderFactory;
import javax.swing.ButtonGroup;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JMenu;
import javax.swing.JMenuBar;
import javax.swing.JMenuItem;
import javax.swing.JPanel;
import javax.swing.JRadioButton;
import javax.swing.JTabbedPane;
import javax.swing.JTextField;

import fr.ut2j.questionnaire.controleur.ControleurEdition;
import fr.ut2j.questionnaire.controleur.ControleurRemplissage;
import fr.ut2j.questionnaire.controleur.ControleurResultats;

/**
 * La fenêtre de l'application. Elle crée les trois vues et affiche celle dont
 * on a besoin.
 *
 * Au lancement, on arrive sur l'accueil : on choisit son profil et on tape son
 * nom (il n'y a pas de mot de passe, cf. les cas d'utilisation). L'enquêteur a
 * ensuite deux onglets, « Mes questionnaires » et « Résultats » ; le
 * participant arrive directement sur l'écran de remplissage. Le menu permet de
 * changer de profil, ce qui est pratique pour tester les deux rôles sans
 * relancer le programme.
 */
public class FenetrePrincipale extends JFrame {

    private static final long serialVersionUID = 1L;

    private ControleurEdition controleurEdition;
    private ControleurRemplissage controleurRemplissage;
    private ControleurResultats controleurResultats;

    private VueEditionQuestionnaire vueEdition;
    private VueRemplissage vueRemplissage;
    private VueResultats vueResultats;
    private JTabbedPane ongletsEnqueteur;

    public FenetrePrincipale(ControleurEdition ce, ControleurRemplissage cr, ControleurResultats cres) {
        super("AppQuestionnaire");
        Style.installer();
        this.controleurEdition = ce;
        this.controleurRemplissage = cr;
        this.controleurResultats = cres;

        vueEdition = new VueEditionQuestionnaire(ce);
        vueRemplissage = new VueRemplissage(cr);
        vueResultats = new VueResultats(cres);

        ongletsEnqueteur = new JTabbedPane();
        ongletsEnqueteur.setBackground(Style.FOND);
        ongletsEnqueteur.addTab("Mes questionnaires", vueEdition);
        ongletsEnqueteur.addTab("Résultats", vueResultats);
        // en arrivant sur l'onglet Résultats, on recharge la liste (un questionnaire a pu être ouvert entre-temps)
        ongletsEnqueteur.addChangeListener(e -> {
            if (ongletsEnqueteur.getSelectedComponent() == vueResultats) {
                controleurResultats.consulterQuestionnaires();
            }
        });

        JMenuBar barre = new JMenuBar();
        JMenu menu = new JMenu("Fichier");
        JMenuItem changer = new JMenuItem("Changer de profil");
        changer.addActionListener(e -> afficherAccueil());
        JMenuItem quitter = new JMenuItem("Quitter");
        quitter.addActionListener(e -> dispose());
        menu.add(changer);
        menu.add(quitter);
        barre.add(menu);
        setJMenuBar(barre);

        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1100, 720);
        setMinimumSize(new java.awt.Dimension(900, 560));
        setLocationRelativeTo(null);
        afficherAccueil();
    }

    public VueEditionQuestionnaire getVueEdition() {
        return vueEdition;
    }

    public VueRemplissage getVueRemplissage() {
        return vueRemplissage;
    }

    public VueResultats getVueResultats() {
        return vueResultats;
    }

    /** Remplace le contenu de la fenêtre par le panneau p. */
    public void afficherVue(JPanel p) {
        setContentPane(p);
        revalidate();
        repaint();
    }

    private void afficherAccueil() {
        setTitle("AppQuestionnaire");
        JPanel accueil = new JPanel(new GridBagLayout());
        accueil.setBackground(Style.FOND);
        JPanel formulaire = new Style.Carte();
        formulaire.setLayout(new GridLayout(0, 1, 5, 8));
        formulaire.setBorder(BorderFactory.createEmptyBorder(24, 32, 28, 32));

        JRadioButton enqueteur = new JRadioButton("Je suis enquêteur (je crée des questionnaires)", true);
        JRadioButton participant = new JRadioButton("Je suis participant (je réponds)");
        ButtonGroup g = new ButtonGroup();
        g.add(enqueteur);
        g.add(participant);
        JTextField nom = new JTextField(20);
        JButton entrer = new Style.Bouton("Entrer", Style.BLEU, true);

        formulaire.add(Style.titre(new JLabel("Bienvenue")));
        formulaire.add(Style.sousTitre("Choisissez votre profil"));
        formulaire.add(enqueteur);
        formulaire.add(participant);
        formulaire.add(Style.sousTitre("Votre nom"));
        formulaire.add(nom);
        formulaire.add(entrer);
        accueil.add(formulaire);

        entrer.addActionListener(e -> choisirProfil(enqueteur.isSelected(), nom.getText().trim()));
        nom.addActionListener(e -> choisirProfil(enqueteur.isSelected(), nom.getText().trim()));
        afficherVue(accueil);
    }

    // le bandeau en haut : en plein écran, on ne voit plus le titre de la fenêtre
    private JPanel avecEntete(JComponent vue, String nom, String profil) {
        JPanel entete = new JPanel(new BorderLayout());
        entete.setBackground(Style.CARTE);
        entete.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 1, 0, Style.BORDURE),
                BorderFactory.createEmptyBorder(6, 20, 6, 12)));
        JButton changer = new Style.Bouton("Changer de profil", Style.BLEU, false);
        changer.addActionListener(e -> afficherAccueil());
        entete.add(new JLabel("Connecté : " + nom + " (" + profil + ")"), BorderLayout.WEST);
        entete.add(changer, BorderLayout.EAST);

        JPanel p = new JPanel(new BorderLayout());
        p.setBackground(Style.FOND);
        p.add(entete, BorderLayout.NORTH);
        p.add(vue, BorderLayout.CENTER);
        return p;
    }

    private void choisirProfil(boolean estEnqueteur, String nom) {
        if (nom.isEmpty()) {
            javax.swing.JOptionPane.showMessageDialog(this, "Tapez votre nom pour continuer");
            return;
        }
        if (estEnqueteur) {
            ongletsEnqueteur.setSelectedComponent(vueEdition);
            afficherVue(avecEntete(ongletsEnqueteur, nom, "enquêteur"));
            setTitle("AppQuestionnaire - enquêteur : " + nom);
            controleurEdition.connecter(nom);
            controleurResultats.connecter(nom);
        } else {
            afficherVue(avecEntete(vueRemplissage, nom, "participant"));
            setTitle("AppQuestionnaire - participant : " + nom);
            vueRemplissage.vider();
            controleurRemplissage.connecter(nom);
        }
    }
}
