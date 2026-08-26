package jeu.metier;

/**
 * Représente le score réalisé par un joueur à l'issue d'une partie :
 * son nom, le temps mis et le nombre de coups joués.
 *
 * @author Groupe X
 * @version 1.0
 */
public class Score
{
	/* - - - - - - - - - - - - - */
	/* Attributs                 */
	/* - - - - - - - - - - - - - */

	/** Nom du joueur. */
	private String nom;

	/** Temps mis pour terminer la partie, en secondes. */
	private long tempsSecondes;

	/** Nombre de coups joués pour atteindre la sortie. */
	private int nbCoups;

	/* - - - - - - - - - - - - - */
	/* Constructeur              */
	/* - - - - - - - - - - - - - */

	/**
	 * Construit un score.
	 *
	 * @param nom           nom du joueur
	 * @param tempsSecondes temps mis en secondes
	 * @param nbCoups       nombre de coups joués
	 */
	public Score(String nom, long tempsSecondes, int nbCoups)
	{
		this.nom           = nom          ;
		this.tempsSecondes = tempsSecondes;
		this.nbCoups       = nbCoups      ;
	}

	/* - - - - - - - - - - - - - */
	/* Accesseurs                */
	/* - - - - - - - - - - - - - */

	/** @return le nom du joueur */
	public String getNom() { return this.nom; }

	/** @return le temps mis, en secondes */
	public long getTempsSecondes() { return this.tempsSecondes; }

	/** @return le nombre de coups joués */
	public int getNbCoups() { return this.nbCoups; }

	/**
	 * Retourne une représentation textuelle du score, utilisée
	 * notamment pour la sauvegarde au format texte.
	 *
	 * @return chaîne représentant le score sous la forme
	 *         {@code "nom;tempsSecondes;nbCoups"}
	 */
	@Override
	public String toString()
	{
		return this.nom + ";" + this.tempsSecondes + ";" + this.nbCoups;
	}

	/**
	 * Reconstruit un score à partir de sa représentation textuelle.
	 *
	 * @param ligne ligne au format {@code "nom;tempsSecondes;nbCoups"}
	 * @return le score correspondant
	 */
	public static Score depuisLigne(String ligne)
	{
		String[] champs = ligne.split(";");
		return new Score(champs[0], Long.parseLong(champs[1]), Integer.parseInt(champs[2]));
	}
}
