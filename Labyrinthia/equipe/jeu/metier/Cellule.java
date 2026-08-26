package jeu.metier;

import java.util.EnumMap;
import java.util.Map;

/**
 * Représente une case du labyrinthe. Chaque cellule connaît, pour
 * chacune de ses quatre directions, si un mur y est présent.
 *
 * @author Groupe X
 * @version 1.0
 */
public class Cellule
{
	/* - - - - - - - - - - - - - */
	/* Attributs                 */
	/* - - - - - - - - - - - - - */

	/** Position de la cellule dans la grille. */
	private Position position;

	/** Présence d'un mur pour chaque direction (par défaut : tous fermés). */
	private Map<Direction, Boolean> murs;

	/** Indique si la cellule a déjà été visitée lors de la génération. */
	private boolean visitee;

	/* - - - - - - - - - - - - - */
	/* Constructeur              */
	/* - - - - - - - - - - - - - */

	/**
	 * Construit une cellule avec ses quatre murs fermés.
	 *
	 * @param position position de la cellule dans la grille
	 */
	public Cellule(Position position)
	{
		this.position = position;
		this.murs     = new EnumMap<>(Direction.class);
		this.visitee  = false;

		for (Direction direction : Direction.values())
			this.murs.put(direction, true);
	}

	/* - - - - - - - - - - - - - */
	/* Accesseurs                */
	/* - - - - - - - - - - - - - */

	/** @return la position de la cellule */
	public Position getPosition() { return this.position; }

	/** @return {@code true} si la cellule a déjà été visitée */
	public boolean estVisitee() { return this.visitee; }

	/** Marque la cellule comme visitée. */
	public void marquerVisitee() { this.visitee = true; }

	/**
	 * Indique si un mur est présent dans une direction donnée.
	 *
	 * @param direction direction à tester
	 * @return {@code true} si un mur bloque cette direction
	 */
	public boolean aUnMur(Direction direction)
	{
		return this.murs.get(direction);
	}

	/* - - - - - - - - - - - - - */
	/* Methodes                  */
	/* - - - - - - - - - - - - - */

	/**
	 * Abat le mur de la cellule dans la direction indiquée (utilisé lors
	 * de la génération du labyrinthe pour relier deux cellules voisines).
	 *
	 * @param direction direction du mur à abattre
	 */
	public void abattreMur(Direction direction)
	{
		this.murs.put(direction, false);
	}
}
