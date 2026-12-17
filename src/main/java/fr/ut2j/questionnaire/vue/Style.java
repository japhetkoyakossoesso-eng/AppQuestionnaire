package fr.ut2j.questionnaire.vue;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.UIManager;

import fr.ut2j.questionnaire.modele.questionnaire.Questionnaire;

/**
 * Les couleurs et les petits composants communs aux trois vues, pour que
 * toute l'application ait la même allure. Il n'y a ici que du dessin : rien
 * sur les questionnaires ni sur les réponses.
 */
final class Style {

    static final Color FOND = new Color(0xF4F4F4);
    static final Color CARTE = Color.WHITE;
    static final Color BORDURE = new Color(0xCFCFCF);
    static final Color TEXTE = new Color(0x1F2937);
    static final Color TEXTE_DISCRET = new Color(0x5B6472);
    static final Color BLEU = new Color(0x24508F);
    static final Color BLEU_CLAIR = new Color(0xDCE6F3);
    static final Color VERT = new Color(0x1B7F4B);
    static final Color ORANGE = new Color(0xA85B00);
    static final Color ROUGE = new Color(0xB93232);

    private Style() {
    }

    /** À appeler avant de créer la fenêtre : taille du texte, et boutons des messages en français. */
    static void installer() {
        String[] composants = { "Label", "Button", "RadioButton", "CheckBox", "TextField", "TextArea", "List",
                "Tree", "ComboBox", "TabbedPane", "OptionPane" };
        for (String c : composants) {
            Font f = UIManager.getFont(c + ".font");
            if (f != null) {
                UIManager.put(c + ".font", f.deriveFont(14f));
            }
        }
        UIManager.put("OptionPane.yesButtonText", "Oui");
        UIManager.put("OptionPane.noButtonText", "Non");
        UIManager.put("OptionPane.cancelButtonText", "Annuler");
    }

    static JLabel titre(JLabel l) {
        l.setFont(l.getFont().deriveFont(Font.BOLD, 20f));
        l.setForeground(TEXTE);
        return l;
    }

    static JLabel sousTitre(String texte) {
        JLabel l = new JLabel(texte);
        l.setFont(l.getFont().deriveFont(Font.BOLD, 13f));
        l.setForeground(TEXTE_DISCRET);
        return l;
    }

    /** Un titre au-dessus d'une liste (ou d'un arbre) posée sur une carte blanche. */
    static JPanel bloc(String titre, JComponent contenu) {
        JPanel p = new JPanel(new BorderLayout(0, 8));
        p.setOpaque(false);
        p.add(sousTitre(titre), BorderLayout.NORTH);
        p.add(carteDefilante(contenu), BorderLayout.CENTER);
        return p;
    }

    static Carte carteDefilante(JComponent contenu) {
        Carte c = new Carte();
        c.setLayout(new BorderLayout());
        c.add(defilant(contenu, CARTE), BorderLayout.CENTER);
        return c;
    }

    /** Un JScrollPane sans cadre. */
    static JScrollPane defilant(JComponent contenu, Color fond) {
        JScrollPane sp = new JScrollPane(contenu);
        sp.setBorder(BorderFactory.createEmptyBorder());
        sp.getViewport().setBackground(fond);
        sp.setBackground(fond);
        sp.getVerticalScrollBar().setUnitIncrement(16);
        return sp;
    }

    static Color couleurEtat(Questionnaire q) {
        switch (q.getEtat()) {
            case EN_CONSTRUCTION: return ORANGE;
            case OUVERT: return VERT;
            default: return ROUGE;
        }
    }

    private static Graphics2D lisse(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        return g2;
    }

    /** Un panneau blanc avec un bord fin. */
    static class Carte extends JPanel {
        private static final long serialVersionUID = 1L;

        Carte() {
            setOpaque(false);
            setBorder(BorderFactory.createEmptyBorder(10, 12, 10, 12));
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = lisse(g);
            g2.setColor(CARTE);
            g2.fillRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 6, 6);
            g2.setColor(BORDURE);
            g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 6, 6);
            g2.dispose();
            super.paintComponent(g);
        }
    }

    /**
     * Un bouton plat. Le bouton « plein » est coloré, pour l'action
     * principale de l'écran ; les autres sont blancs avec un bord.
     */
    static class Bouton extends JButton {
        private static final long serialVersionUID = 1L;
        private final Color couleur;
        private final boolean plein;

        Bouton(String texte, Color couleur, boolean plein) {
            super(texte);
            this.couleur = couleur;
            this.plein = plein;
            setContentAreaFilled(false);
            setBorderPainted(false);
            setFocusPainted(false);
            setOpaque(false);
            setBorder(BorderFactory.createEmptyBorder(9, 16, 9, 16));
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = lisse(g);
            g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
            Color fond = plein ? couleur : CARTE;
            Color texte = plein ? Color.WHITE : couleur;
            Color bord = plein ? couleur : BORDURE;
            if (!isEnabled()) {
                fond = new Color(0xE8EBF0);
                texte = new Color(0x9AA2AF);
                bord = fond;
            } else if (getModel().isPressed() || getModel().isRollover()) {
                fond = plein ? couleur.darker() : BLEU_CLAIR;
            }
            g2.setColor(fond);
            g2.fillRoundRect(1, 1, getWidth() - 3, getHeight() - 3, 6, 6);
            g2.setColor(isFocusOwner() ? (plein ? TEXTE : BLEU) : bord);
            g2.drawRoundRect(1, 1, getWidth() - 3, getHeight() - 3, 6, 6);
            // on écrit le texte nous-mêmes, sinon le Mac impose sa propre couleur
            g2.setFont(getFont());
            g2.setColor(texte);
            java.awt.FontMetrics fm = g2.getFontMetrics();
            g2.drawString(getText(), (getWidth() - fm.stringWidth(getText())) / 2,
                    (getHeight() - fm.getHeight()) / 2 + fm.getAscent());
            g2.dispose();
        }
    }

    /** Une étiquette sur fond de couleur, pour le nombre de réponses reçues. */
    static class Pastille extends JLabel {
        private static final long serialVersionUID = 1L;

        Pastille() {
            setForeground(Color.WHITE);
            setFont(getFont().deriveFont(Font.BOLD, 13f));
            setBorder(BorderFactory.createEmptyBorder(4, 12, 4, 12));
            setVisible(false);
        }

        void montrer(String texte, Color couleur) {
            setText(texte);
            setBackground(couleur);
            setVisible(true);
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = lisse(g);
            g2.setColor(getBackground());
            g2.fillRoundRect(0, 0, getWidth(), getHeight(), 6, 6);
            g2.dispose();
            super.paintComponent(g);
        }
    }

    /** La barre d'une proposition dans les résultats, remplie selon le pourcentage. */
    static class Barre extends JComponent {
        private static final long serialVersionUID = 1L;
        private final int pourcent;

        Barre(int pourcent) {
            this.pourcent = pourcent;
            setPreferredSize(new Dimension(100, 14));
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = lisse(g);
            g2.setColor(BORDURE);
            g2.fillRect(0, 0, getWidth(), getHeight());
            g2.setColor(BLEU);
            g2.fillRect(0, 0, getWidth() * pourcent / 100, getHeight());
            g2.dispose();
        }
    }
}
