package jeu.ihm;

import java.awt.Color;
import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.util.List;

import javax.swing.JPanel;

import jeu.metier.Cellule;
import jeu.metier.Direction;
import jeu.metier.Labyrinthe;
import jeu.metier.Partie;
import jeu.metier.Position;

/**
 * Composant graphique chargé de dessiner l'état courant d'une partie :
 * la grille du labyrinthe, ses murs, le joueur, la sortie, et
 * éventuellement le chemin solution.
 * Ce composant ne fait qu'afficher un état qu'on lui fournit ; il ne
 * contient aucune règle de jeu.
 *
 * @author Groupe X
 * @version 1.0
 */
public class PanneauLabyrinthe extends JPanel
{
	/** Taille en pixels d'une cellule affichée. */
	private static final int TAILLE_CASE = 32;

	/** Marge autour de la grille. */
	private static final int MARGE = 10;

	/** Épaisseur des murs dessinés. */
	private static final int EPAISSEUR_MUR = 3;

	/** Partie actuellement affichée (peut être {@code null} avant toute partie). */
	private Partie partie;

	/** Chemin solution à afficher, ou {@code null} si aucun. */
	private List<Position> chemin;

	/**
	 * Construit le panneau, initialement vide.
	 */
	public PanneauLabyrinthe()
	{
		setBackground(Color.WHITE);
	}

	/**
	 * Définit la partie à afficher et redessine le panneau.
	 *
	 * @param partie partie courante, ou {@code null} pour effacer l'affichage
	 */
	public void setPartie(Partie partie)
	{
		this.partie  = partie;
		this.chemin  = null;
		majTaillePreferee();
		revalidate();
		repaint();
	}

	/**
	 * Définit le chemin solution à superposer à l'affichage (ou l'efface
	 * si {@code null}).
	 *
	 * @param chemin chemin à afficher, peut être {@code null}
	 */
	public void setChemin(List<Position> chemin)
	{
		this.chemin = chemin;
		repaint();
	}

	/**
	 * Met à jour la taille préférée du panneau en fonction de la taille
	 * du labyrinthe courant, pour que la fenêtre s'adapte correctement.
	 */
	private void majTaillePreferee()
	{
		if (this.partie == null) return;

		Labyrinthe labyrinthe = this.partie.getLabyrinthe();
		int largeur = 2 * MARGE + labyrinthe.getNbColonnes() * TAILLE_CASE;
		int hauteur = 2 * MARGE + labyrinthe.getNbLignes()   * TAILLE_CASE;
		setPreferredSize(new Dimension(largeur, hauteur));
	}

	@Override
	protected void paintComponent(Graphics g)
	{
		super.paintComponent(g);

		if (this.partie == null) return;

		Graphics2D g2 = (Graphics2D) g;
		g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

		Labyrinthe labyrinthe = this.partie.getLabyrinthe();

		dessinerChemin(g2, labyrinthe);
		dessinerMurs(g2, labyrinthe);
		dessinerSortie(g2, labyrinthe);
		dessinerJoueur(g2);
	}

	/**
	 * Dessine, si présent, le chemin solution sous forme de cases
	 * surlignées.
	 *
	 * @param g2         contexte graphique
	 * @param labyrinthe labyrinthe affiché
	 */
	private void dessinerChemin(Graphics2D g2, Labyrinthe labyrinthe)
	{
		if (this.chemin == null) return;

		g2.setColor(new Color(255, 235, 59, 150));
		for (Position p : this.chemin)
		{
			int x = MARGE + p.getColonne() * TAILLE_CASE;
			int y = MARGE + p.getLigne()   * TAILLE_CASE;
			g2.fillRect(x, y, TAILLE_CASE, TAILLE_CASE);
		}
	}

	/**
	 * Dessine les murs de chaque cellule de la grille.
	 *
	 * @param g2         contexte graphique
	 * @param labyrinthe labyrinthe affiché
	 */
	private void dessinerMurs(Graphics2D g2, Labyrinthe labyrinthe)
	{
		g2.setColor(Color.DARK_GRAY);
		g2.setStroke(new java.awt.BasicStroke(EPAISSEUR_MUR));

		for (int l = 0; l < labyrinthe.getNbLignes(); l++)
		{
			for (int c = 0; c < labyrinthe.getNbColonnes(); c++)
			{
				Position pos = new Position(l, c);
				Cellule cellule = labyrinthe.getCellule(pos);

				int x = MARGE + c * TAILLE_CASE;
				int y = MARGE + l * TAILLE_CASE;

				if (cellule.aUnMur(Direction.NORD))  g2.drawLine(x, y, x + TAILLE_CASE, y);
				if (cellule.aUnMur(Direction.OUEST))  g2.drawLine(x, y, x, y + TAILLE_CASE);
				if (cellule.aUnMur(Direction.SUD))    g2.drawLine(x, y + TAILLE_CASE, x + TAILLE_CASE, y + TAILLE_CASE);
				if (cellule.aUnMur(Direction.EST))    g2.drawLine(x + TAILLE_CASE, y, x + TAILLE_CASE, y + TAILLE_CASE);
			}
		}
	}

	/**
	 * Dessine la case de sortie du labyrinthe.
	 *
	 * @param g2         contexte graphique
	 * @param labyrinthe labyrinthe affiché
	 */
	private void dessinerSortie(Graphics2D g2, Labyrinthe labyrinthe)
	{
		Position sortie = labyrinthe.getSortie();
		int x = MARGE + sortie.getColonne() * TAILLE_CASE;
		int y = MARGE + sortie.getLigne()   * TAILLE_CASE;

		g2.setColor(new Color(76, 175, 80));
		int marge = 6;
		g2.fillRect(x + marge, y + marge, TAILLE_CASE - 2 * marge, TAILLE_CASE - 2 * marge);
	}

	/**
	 * Dessine le joueur à sa position courante.
	 *
	 * @param g2 contexte graphique
	 */
	private void dessinerJoueur(Graphics2D g2)
	{
		Position pos = this.partie.getJoueur().getPosition();
		int x = MARGE + pos.getColonne() * TAILLE_CASE;
		int y = MARGE + pos.getLigne()   * TAILLE_CASE;

		g2.setColor(new Color(33, 150, 243));
		int marge = 5;
		g2.fillOval(x + marge, y + marge, TAILLE_CASE - 2 * marge, TAILLE_CASE - 2 * marge);
	}
}
