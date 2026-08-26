package jeu.metier;

/**
 * Énumère les quatre directions de déplacement possibles dans le
 * labyrinthe.
 *
 * @author Groupe X
 * @version 1.0
 */
public enum Direction
{
	NORD, SUD, EST, OUEST;

	/**
	 * Retourne la direction opposée.
	 *
	 * @return la direction inverse
	 */
	public Direction opposee()
	{
		switch (this)
		{
			case NORD : return SUD  ;
			case SUD  : return NORD ;
			case EST  : return OUEST;
			case OUEST: return EST  ;
			default   : throw new IllegalStateException();
		}
	}
}
