package jeu;

import jeu.controleur.ControleurJeuGraphique;
import jeu.ihm.VueGraphique;

/**
 * Point d'entrée de la version graphique (Swing) de Labyrinthia.
 *
 * @author Groupe X
 * @version 1.0
 */
public class MainGraphique
{
	/**
	 * Démarre le jeu en mode graphique.
	 *
	 * @param args arguments de la ligne de commande (non utilisés)
	 */
	public static void main(String[] args)
	{
		VueGraphique.surThreadGraphique(() -> {
			VueGraphique vue = new VueGraphique();
			new ControleurJeuGraphique(vue, "scores.txt");
		});
	}
}
