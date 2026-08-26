package jeu.metier;

/**
 * Représente une position dans la grille du labyrinthe, repérée par
 * un numéro de ligne et un numéro de colonne.
 *
 * @author Groupe X
 * @version 1.0
 */
public class Position
{
	/* - - - - - - - - - - - - - */
	/* Attributs                 */
	/* - - - - - - - - - - - - - */

	/** Numéro de ligne (0 = haut de la grille). */
	private int ligne;

	/** Numéro de colonne (0 = gauche de la grille). */
	private int colonne;

	/* - - - - - - - - - - - - - */
	/* Constructeur              */
	/* - - - - - - - - - - - - - */

	/**
	 * Construit une position.
	 *
	 * @param ligne   numéro de ligne
	 * @param colonne numéro de colonne
	 */
	public Position(int ligne, int colonne)
	{
		this.ligne   = ligne  ;
		this.colonne = colonne;
	}

	/* - - - - - - - - - - - - - */
	/* Accesseurs                */
	/* - - - - - - - - - - - - - */

	/** @return le numéro de ligne */
	public int getLigne()   { return this.ligne  ; }

	/** @return le numéro de colonne */
	public int getColonne() { return this.colonne; }

	/* - - - - - - - - - - - - - */
	/* Methodes                  */
	/* - - - - - - - - - - - - - */

	/**
	 * Calcule la position voisine dans une direction donnée.
	 *
	 * @param direction direction du déplacement
	 * @return la position obtenue après déplacement d'une case
	 */
	public Position voisine(Direction direction)
	{
		switch (direction)
		{
			case NORD : return new Position(this.ligne - 1, this.colonne    );
			case SUD  : return new Position(this.ligne + 1, this.colonne    );
			case EST  : return new Position(this.ligne    , this.colonne + 1);
			case OUEST: return new Position(this.ligne    , this.colonne - 1);
			default   : throw new IllegalArgumentException("Direction inconnue");
		}
	}

	@Override
	public boolean equals(Object o)
	{
		if (this == o) return true;
		if (!(o instanceof Position)) return false;
		Position autre = (Position) o;
		return this.ligne == autre.ligne && this.colonne == autre.colonne;
	}

	@Override
	public int hashCode()
	{
		return this.ligne * 31 + this.colonne;
	}

	/**
	 * Retourne une représentation textuelle de la position sous la forme
	 * {@code "(ligne, colonne)"}.
	 *
	 * @return chaîne représentant la position
	 */
	@Override
	public String toString()
	{
		return "(" + this.ligne + ", " + this.colonne + ")";
	}
}
