package jeu;

import jeu.controleur.ControleurJeu;
import jeu.ihm.VueConsole;

/**
 * Point d'entrée de l'application Labyrinthia.
 *
 * @author Groupe X
 * @version 1.0
 */
public class Main
{
	/**
	 * Démarre le jeu.
	 *
	 * @param args arguments de la ligne de commande (non utilisés)
	 */
	public static void main(String[] args)
	{
		VueConsole vue = new VueConsole();

		ControleurJeu controleur = new ControleurJeu(vue, "scores.txt");
		controleur.demarrer();
	}
}
