package jeu.metier;

/**
 * Représente une partie en cours : le labyrinthe joué, le joueur, et
 * le chronomètre de la partie.
 *
 * @author Groupe X
 * @version 1.0
 */
public class Partie
{
	/* - - - - - - - - - - - - - */
	/* Attributs                 */
	/* - - - - - - - - - - - - - */

	/** Labyrinthe de la partie. */
	private Labyrinthe labyrinthe;

	/** Joueur de la partie. */
	private Joueur joueur;

	/** Instant de début de la partie, en millisecondes (epoch). */
	private long instantDebut;

	/** Instant de fin de la partie, en millisecondes (epoch), ou -1 si en cours. */
	private long instantFin;

	/* - - - - - - - - - - - - - */
	/* Constructeur              */
	/* - - - - - - - - - - - - - */

	/**
	 * Démarre une nouvelle partie sur un labyrinthe donné.
	 *
	 * @param labyrinthe labyrinthe à parcourir
	 */
	public Partie(Labyrinthe labyrinthe)
	{
		this.labyrinthe   = labyrinthe;
		this.joueur       = new Joueur(labyrinthe.getEntree());
		this.instantDebut = System.currentTimeMillis();
		this.instantFin   = -1;
	}

	/* - - - - - - - - - - - - - */
	/* Accesseurs                */
	/* - - - - - - - - - - - - - */

	/** @return le labyrinthe de la partie */
	public Labyrinthe getLabyrinthe() { return this.labyrinthe; }

	/** @return le joueur de la partie */
	public Joueur getJoueur() { return this.joueur; }

	/** @return {@code true} si la partie est terminée (sortie atteinte) */
	public boolean estTerminee() { return this.instantFin != -1; }

	/* - - - - - - - - - - - - - */
	/* Methodes                  */
	/* - - - - - - - - - - - - - */

	/**
	 * Fait tenter un déplacement au joueur et met à jour l'état de la
	 * partie (fin de partie si la sortie est atteinte).
	 *
	 * @param direction direction du déplacement souhaité
	 * @return {@code true} si le déplacement a effectivement eu lieu
	 */
	public boolean jouerCoup(Direction direction)
	{
		if (estTerminee()) return false;

		boolean deplace = this.joueur.seDeplacer(this.labyrinthe, direction);

		if (deplace && this.joueur.aGagne(this.labyrinthe))
			this.instantFin = System.currentTimeMillis();

		return deplace;
	}

	/**
	 * Calcule le temps écoulé depuis le début de la partie.
	 *
	 * @return le temps écoulé, en secondes
	 */
	public long getTempsEcouleSecondes()
	{
		long fin = estTerminee() ? this.instantFin : System.currentTimeMillis();
		return (fin - this.instantDebut) / 1000;
	}

	/**
	 * Construit le score final de la partie pour un joueur nommé.
	 *
	 * @param nom nom du joueur à enregistrer
	 * @return le score correspondant à l'état actuel de la partie
	 */
	public Score construireScore(String nom)
	{
		return new Score(nom, getTempsEcouleSecondes(), this.joueur.getNbCoups());
	}
}
