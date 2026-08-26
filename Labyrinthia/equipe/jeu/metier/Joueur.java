package jeu.metier;

/**
 * Représente le joueur se déplaçant dans le labyrinthe : sa position
 * courante et le nombre de coups joués.
 *
 * @author Groupe X
 * @version 1.0
 */
public class Joueur
{
	/* - - - - - - - - - - - - - */
	/* Attributs                 */
	/* - - - - - - - - - - - - - */

	/** Position courante du joueur. */
	private Position position;

	/** Nombre de déplacements effectués. */
	private int nbCoups;

	/* - - - - - - - - - - - - - */
	/* Constructeur              */
	/* - - - - - - - - - - - - - */

	/**
	 * Place le joueur à une position de départ.
	 *
	 * @param depart position initiale du joueur
	 */
	public Joueur(Position depart)
	{
		this.position = depart;
		this.nbCoups  = 0;
	}

	/* - - - - - - - - - - - - - */
	/* Accesseurs                */
	/* - - - - - - - - - - - - - */

	/** @return la position courante du joueur */
	public Position getPosition() { return this.position; }

	/** @return le nombre de coups joués */
	public int getNbCoups() { return this.nbCoups; }

	/* - - - - - - - - - - - - - */
	/* Methodes                  */
	/* - - - - - - - - - - - - - */

	/**
	 * Déplace le joueur dans une direction donnée, si le labyrinthe
	 * l'autorise (pas de mur, case dans la grille).
	 *
	 * @param labyrinthe labyrinthe dans lequel le joueur évolue
	 * @param direction  direction du déplacement souhaité
	 * @return {@code true} si le déplacement a effectivement eu lieu
	 */
	public boolean seDeplacer(Labyrinthe labyrinthe, Direction direction)
	{
		if (!labyrinthe.peutSeDeplacer(this.position, direction))
			return false;

		this.position = this.position.voisine(direction);
		this.nbCoups++;
		return true;
	}

	/**
	 * Indique si le joueur a atteint la sortie du labyrinthe.
	 *
	 * @param labyrinthe labyrinthe dans lequel le joueur évolue
	 * @return {@code true} si le joueur est sur la case de sortie
	 */
	public boolean aGagne(Labyrinthe labyrinthe)
	{
		return this.position.equals(labyrinthe.getSortie());
	}
}
