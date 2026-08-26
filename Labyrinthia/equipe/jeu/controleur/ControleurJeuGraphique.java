package jeu.controleur;

import java.io.BufferedReader;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;
import java.util.ArrayList;
import java.util.List;

import javax.swing.Timer;

import jeu.ihm.VueGraphique;
import jeu.metier.Direction;
import jeu.metier.GenerateurLabyrinthe;
import jeu.metier.Labyrinthe;
import jeu.metier.Partie;
import jeu.metier.Position;
import jeu.metier.Score;
import jeu.metier.Solveur;

/**
 * Orchestre le déroulement d'une partie pour la vue graphique : relie
 * les actions de l'utilisateur (clavier, boutons) au modèle, et
 * commande les mises à jour de l'affichage. Ne contient aucune règle
 * de jeu, celles-ci restant dans la couche {@code metier}.
 *
 * @author Groupe X
 * @version 1.0
 */
public class ControleurJeuGraphique
{
	/** Vue graphique pilotée par ce contrôleur. */
	private VueGraphique vue;

	/** Chemin du fichier dans lequel sont enregistrés les scores. */
	private String cheminScores;

	/** Partie actuellement en cours, ou {@code null} si aucune. */
	private Partie partie;

	/** Minuteur Swing rafraîchissant l'affichage du temps écoulé. */
	private Timer minuteur;

	/**
	 * Construit le contrôleur et relie les callbacks de la vue.
	 *
	 * @param vue          vue graphique à piloter
	 * @param cheminScores chemin du fichier de sauvegarde des scores
	 */
	public ControleurJeuGraphique(VueGraphique vue, String cheminScores)
	{
		this.vue          = vue         ;
		this.cheminScores = cheminScores;

		this.vue.surDeplacement(this::deplacer);
		this.vue.surNouvellePartie(this::nouvellePartie);
		this.vue.surAide(this::afficherAide);
		this.vue.surScores(() -> this.vue.afficherScores(chargerScores()));

		this.minuteur = new Timer(1000, e -> {
			if (this.partie != null && !this.partie.estTerminee())
				this.vue.afficherPartie(this.partie);
		});
		this.minuteur.start();
	}

	/**
	 * Démarre une nouvelle partie : demande la taille à l'utilisateur,
	 * génère un nouveau labyrinthe, et affiche la partie.
	 */
	private void nouvellePartie()
	{
		int taille = this.vue.demanderTaille();
		if (taille < 0) return;

		Labyrinthe labyrinthe = new GenerateurLabyrinthe().generer(taille, taille);
		this.partie = new Partie(labyrinthe);

		this.vue.afficherPartie(this.partie);
	}

	/**
	 * Traite une demande de déplacement du joueur dans une direction
	 * donnée, et gère la fin de partie le cas échéant.
	 *
	 * @param direction direction du déplacement demandé
	 */
	private void deplacer(Direction direction)
	{
		if (this.partie == null || this.partie.estTerminee()) return;

		this.partie.jouerCoup(direction);
		this.vue.afficherPartie(this.partie);

		if (this.partie.estTerminee())
			terminerPartie();
	}

	/**
	 * Gère la fin de partie : félicite le joueur et propose
	 * l'enregistrement de son score.
	 */
	private void terminerPartie()
	{
		this.vue.afficherMessage("Bravo, vous avez atteint la sortie !");

		String nom = this.vue.demanderNom();
		if (nom == null) return;

		Score score = this.partie.construireScore(nom);
		enregistrerScore(score);
	}

	/**
	 * Calcule et affiche le chemin le plus court de la partie en cours.
	 */
	private void afficherAide()
	{
		if (this.partie == null)
		{
			this.vue.afficherMessage("Démarrez d'abord une partie.");
			return;
		}

		List<Position> chemin = new Solveur().resoudre(this.partie.getLabyrinthe());
		this.vue.afficherChemin(chemin);
	}

	/* - - - - - - - - - - - - - */
	/* Persistance des scores    */
	/* - - - - - - - - - - - - - */

	/**
	 * Ajoute une ligne au fichier de scores.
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
}
