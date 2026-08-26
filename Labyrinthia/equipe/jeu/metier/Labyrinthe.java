package jeu.metier;

/**
 * Représente la grille complète du labyrinthe, composée de cellules,
 * avec une entrée et une sortie.
 *
 * @author Groupe X
 * @version 1.0
 */
public class Labyrinthe
{
	/* - - - - - - - - - - - - - */
	/* Attributs                 */
	/* - - - - - - - - - - - - - */

	/** Nombre de lignes de la grille. */
	private int nbLignes;

	/** Nombre de colonnes de la grille. */
	private int nbColonnes;

	/** Grille des cellules, indexée par [ligne][colonne]. */
	private Cellule[][] grille;

	/** Position d'entrée du labyrinthe. */
	private Position entree;

	/** Position de sortie du labyrinthe. */
	private Position sortie;

	/* - - - - - - - - - - - - - */
	/* Constructeur              */
	/* - - - - - - - - - - - - - */

	/**
	 * Construit une grille vide (tous les murs présents) de la taille
	 * indiquée. L'entrée est fixée en haut à gauche et la sortie en bas
	 * à droite.
	 *
	 * @param nbLignes   nombre de lignes
	 * @param nbColonnes nombre de colonnes
	 */
	public Labyrinthe(int nbLignes, int nbColonnes)
	{
		this.nbLignes   = nbLignes  ;
		this.nbColonnes = nbColonnes;
		this.grille     = new Cellule[nbLignes][nbColonnes];

		for (int l = 0; l < nbLignes; l++)
			for (int c = 0; c < nbColonnes; c++)
				this.grille[l][c] = new Cellule(new Position(l, c));

		this.entree = new Position(0, 0);
		this.sortie = new Position(nbLignes - 1, nbColonnes - 1);
	}

	/* - - - - - - - - - - - - - */
	/* Accesseurs                */
	/* - - - - - - - - - - - - - */

	/** @return le nombre de lignes de la grille */
	public int getNbLignes() { return this.nbLignes; }

	/** @return le nombre de colonnes de la grille */
	public int getNbColonnes() { return this.nbColonnes; }

	/** @return la position d'entrée du labyrinthe */
	public Position getEntree() { return this.entree; }

	/** @return la position de sortie du labyrinthe */
	public Position getSortie() { return this.sortie; }

	/**
	 * Retourne la cellule située à une position donnée.
	 *
	 * @param position position recherchée
	 * @return la cellule correspondante, ou {@code null} si hors grille
	 */
	public Cellule getCellule(Position position)
	{
		if (!contient(position)) return null;
		return this.grille[position.getLigne()][position.getColonne()];
	}

	/* - - - - - - - - - - - - - */
	/* Methodes                  */
	/* - - - - - - - - - - - - - */

	/**
	 * Indique si une position appartient à la grille.
	 *
	 * @param position position à tester
	 * @return {@code true} si la position est dans les bornes de la grille
	 */
	public boolean contient(Position position)
	{
		return position.getLigne()   >= 0 && position.getLigne()   < this.nbLignes
		    && position.getColonne() >= 0 && position.getColonne() < this.nbColonnes;
	}

	/**
	 * Indique si le joueur peut se déplacer depuis une position donnée
	 * dans une direction donnée (case dans la grille et absence de mur).
	 *
	 * @param depart    position de départ
	 * @param direction direction du déplacement souhaité
	 * @return {@code true} si le déplacement est possible
	 */
	public boolean peutSeDeplacer(Position depart, Direction direction)
	{
		Position arrivee = depart.voisine(direction);

		if (!contient(arrivee)) return false;

		return !getCellule(depart).aUnMur(direction);
	}

	/**
	 * Relie deux cellules voisines en abattant le mur commun dans les
	 * deux sens. Utilisé par le générateur lors de la construction du
	 * labyrinthe.
	 *
	 * @param depart    position de la première cellule
	 * @param direction direction vers la cellule voisine à relier
	 */
	public void relier(Position depart, Direction direction)
	{
		Position arrivee = depart.voisine(direction);
		if (!contient(arrivee)) return;

		getCellule(depart)  .abattreMur(direction);
		getCellule(arrivee) .abattreMur(direction.opposee());
	}
}
