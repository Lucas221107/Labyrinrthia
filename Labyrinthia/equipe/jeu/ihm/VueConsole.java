package jeu.ihm;

import java.util.List;
import java.util.Scanner;

import jeu.metier.Cellule;
import jeu.metier.Direction;
import jeu.metier.Labyrinthe;
import jeu.metier.Partie;
import jeu.metier.Position;
import jeu.metier.Score;

/**
 * Vue en mode texte du jeu : affiche le labyrinthe, le joueur, la
 * sortie, et lit les commandes saisies par l'utilisateur.
 * Ne contient aucune logique de jeu : elle se contente d'afficher
 * l'état qu'on lui fournit et de transmettre les entrées brutes.
 *
 * @author Groupe X
 * @version 1.0
 */
public class VueConsole
{
	/** Flux de lecture des entrées clavier. */
	private Scanner scanner;

	/**
	 * Construit la vue console.
	 */
	public VueConsole()
	{
		this.scanner = new Scanner(System.in);
	}

	/**
	 * Affiche l'état courant de la partie : la grille du labyrinthe
	 * avec le joueur ('J') et la sortie ('S').
	 *
	 * @param partie partie à afficher
	 */
	public void afficherPartie(Partie partie)
	{
		Labyrinthe labyrinthe = partie.getLabyrinthe();
		Position joueur = partie.getJoueur().getPosition();
		Position sortie = labyrinthe.getSortie();

		StringBuilder sb = new StringBuilder();

		/* Bordure haute. */
		sb.append(" ");
		for (int c = 0; c < labyrinthe.getNbColonnes(); c++) sb.append("__");
		sb.append("\n");

		for (int l = 0; l < labyrinthe.getNbLignes(); l++)
		{
			sb.append("|");
			for (int c = 0; c < labyrinthe.getNbColonnes(); c++)
			{
				Position pos = new Position(l, c);
				Cellule cellule = labyrinthe.getCellule(pos);

				String bas = cellule.aUnMur(Direction.SUD) ? "_" : " ";

				String contenu;
				if (pos.equals(joueur))      contenu = "J";
				else if (pos.equals(sortie)) contenu = "S";
				else                          contenu = bas;

				sb.append(contenu);
				sb.append(cellule.aUnMur(Direction.EST) ? "|" : " ");
			}
			sb.append("\n");
		}

		System.out.println(sb);
		System.out.println("Coups joués : " + partie.getJoueur().getNbCoups()
			+ " | Temps : " + partie.getTempsEcouleSecondes() + "s");
	}

	/**
	 * Affiche un chemin solution calculé par le solveur.
	 *
	 * @param chemin liste ordonnée des positions du chemin
	 */
	public void afficherChemin(List<Position> chemin)
	{
		if (chemin.isEmpty())
		{
			System.out.println("Aucun chemin trouvé.");
			return;
		}

		StringBuilder sb = new StringBuilder("Chemin le plus court (" + (chemin.size() - 1) + " pas) : ");
		for (Position p : chemin) sb.append(p).append(" ");
		System.out.println(sb);
	}

	/**
	 * Affiche la liste des meilleurs scores, triée par nombre de coups.
	 *
	 * @param scores liste des scores à afficher
	 */
	public void afficherScores(List<Score> scores)
	{
		System.out.println("--- Meilleurs scores ---");
		scores.stream()
			.sorted((a, b) -> Integer.compare(a.getNbCoups(), b.getNbCoups()))
			.limit(10)
			.forEach(s -> System.out.println(
				s.getNom() + " - " + s.getNbCoups() + " coups - " + s.getTempsSecondes() + "s"));
	}

	/**
	 * Affiche un message quelconque à l'utilisateur.
	 *
	 * @param message message à afficher
	 */
	public void afficherMessage(String message)
	{
		System.out.println(message);
	}

	/**
	 * Lit une ligne de commande saisie par l'utilisateur.
	 *
	 * @param invite texte affiché avant la saisie
	 * @return la ligne saisie, débarrassée des espaces superflus
	 */
	public String lireCommande(String invite)
	{
		System.out.print(invite);
		return this.scanner.nextLine().trim();
	}
}
