package jeu.controleur;

import java.io.BufferedReader;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;
import java.util.ArrayList;
import java.util.List;

import jeu.ihm.VueConsole;
import jeu.metier.Direction;
import jeu.metier.GenerateurLabyrinthe;
import jeu.metier.Labyrinthe;
import jeu.metier.Partie;
import jeu.metier.Position;
import jeu.metier.Score;
import jeu.metier.Solveur;

/**
 * Orchestre le déroulement d'une partie : fait le lien entre la vue
 * (saisie / affichage) et le modèle (labyrinthe, joueur, partie),
 * sans contenir lui-même de règles de jeu.
 *
 * @author Groupe X
 * @version 1.0
 */
public class ControleurJeu
{
	/** Vue console utilisée pour l'affichage et la saisie. */
	private VueConsole vue;

	/** Chemin du fichier dans lequel sont enregistrés les scores. */
	private String cheminScores;

	/**
	 * Construit le contrôleur avec ses dépendances.
	 *
	 * @param vue          vue à utiliser
	 * @param cheminScores chemin du fichier de sauvegarde des scores
	 */
	public ControleurJeu(VueConsole vue, String cheminScores)
	{
		this.vue          = vue         ;
		this.cheminScores = cheminScores;
	}

	/**
	 * Lance le menu principal du jeu et boucle jusqu'à ce que
	 * l'utilisateur choisisse de quitter.
	 */
	public void demarrer()
	{
		boolean continuer = true;

		while (continuer)
		{
			this.vue.afficherMessage("\n=== LABYRINTHIA ===");
			this.vue.afficherMessage("1. Nouvelle partie");
			this.vue.afficherMessage("2. Voir les meilleurs scores");
			this.vue.afficherMessage("3. Quitter");

			String choix = this.vue.lireCommande("Votre choix : ");

			switch (choix)
			{
				case "1": jouerUnePartie(); break;
				case "2": this.vue.afficherScores(chargerScores()); break;
				case "3": continuer = false; break;
				default : this.vue.afficherMessage("Choix invalide.");
			}
		}
	}

	/**
	 * Demande la taille du labyrinthe, le génère, puis fait jouer une
	 * partie complète jusqu'à la victoire ou l'abandon du joueur.
	 */
	private void jouerUnePartie()
	{
		int taille = lireTaille();

		Labyrinthe labyrinthe = new GenerateurLabyrinthe().generer(taille, taille);
		Partie partie = new Partie(labyrinthe);

		this.vue.afficherMessage(
			"Déplacez-vous avec z (nord) / s (sud) / q (ouest) / d (est)."
			+ " Tapez 'aide' pour voir la solution, 'stop' pour abandonner.");

		while (!partie.estTerminee())
		{
			this.vue.afficherPartie(partie);
			String commande = this.vue.lireCommande("Commande : ");

			if (commande.equalsIgnoreCase("stop"))
			{
				this.vue.afficherMessage("Partie abandonnée.");
				return;
			}

			if (commande.equalsIgnoreCase("aide"))
			{
				List<Position> chemin = new Solveur().resoudre(labyrinthe);
				this.vue.afficherChemin(chemin);
				continue;
			}

			Direction direction = interpreterDirection(commande);
			if (direction == null)
			{
				this.vue.afficherMessage("Commande non reconnue.");
				continue;
			}

			if (!partie.jouerCoup(direction))
				this.vue.afficherMessage("Déplacement impossible : un mur bloque le passage.");
		}

		this.vue.afficherPartie(partie);
		this.vue.afficherMessage("Bravo, vous avez atteint la sortie !");

		String nom = this.vue.lireCommande("Entrez votre nom pour enregistrer le score : ");
		Score score = partie.construireScore(nom);
		enregistrerScore(score);
	}

	/**
	 * Ajoute une ligne au fichier de scores (une ligne par score, au
	 * format {@code "nom;temps;coups"}).
	 *
	 * @param score score à enregistrer
	 */
	private void enregistrerScore(Score score)
	{
		try (PrintWriter writer = new PrintWriter(new FileWriter(this.cheminScores, true)))
		{
			writer.println(score.toString());
		}
		catch (IOException e)
		{
			this.vue.afficherMessage("Impossible d'enregistrer le score : " + e.getMessage());
		}
	}

	/**
	 * Lit l'ensemble des scores enregistrés dans le fichier de scores.
	 *
	 * @return la liste des scores, vide si le fichier n'existe pas
	 *         encore ou est illisible
	 */
	private List<Score> chargerScores()
	{
		List<Score> scores = new ArrayList<>();

		try (BufferedReader reader = new BufferedReader(new FileReader(this.cheminScores)))
		{
			String ligne;
			while ((ligne = reader.readLine()) != null)
			{
				if (!ligne.isBlank())
					scores.add(Score.depuisLigne(ligne));
			}
		}
		catch (IOException e)
		{
			/* Fichier absent ou illisible : aucun score existant, ce n'est pas une erreur bloquante. */
		}

		return scores;
	}

	/**
	 * Demande à l'utilisateur la taille du labyrinthe souhaitée,
	 * en imposant une taille minimale raisonnable.
	 *
	 * @return la taille validée (nombre de lignes = nombre de colonnes)
	 */
	private int lireTaille()
	{
		while (true)
		{
			String saisie = this.vue.lireCommande("Taille du labyrinthe (ex: 10) : ");
			try
			{
				int taille = Integer.parseInt(saisie);
				if (taille >= 3) return taille;
				this.vue.afficherMessage("La taille doit être d'au moins 3.");
			}
			catch (NumberFormatException e)
			{
				this.vue.afficherMessage("Veuillez saisir un nombre entier.");
			}
		}
	}

	/**
	 * Traduit une commande saisie par l'utilisateur en direction.
	 *
	 * @param commande commande saisie (z/s/q/d, insensible à la casse)
	 * @return la direction correspondante, ou {@code null} si la
	 *         commande n'est pas reconnue
	 */
	private Direction interpreterDirection(String commande)
	{
		switch (commande.toLowerCase())
		{
			case "z": return Direction.NORD;
			case "s": return Direction.SUD ;
			case "q": return Direction.OUEST;
			case "d": return Direction.EST ;
			default : return null;
		}
	}
}
