package jeu.metier;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Random;

/**
 * Génère un labyrinthe parfait (un unique chemin entre deux cellules
 * quelconques, aucune boucle) à l'aide d'un algorithme de parcours en
 * profondeur avec retour sur trace (backtracking récursif itératif).
 *
 * @author Groupe X
 * @version 1.0
 */
public class GenerateurLabyrinthe
{
	/** Générateur de nombres aléatoires. */
	private Random hasard;

	/**
	 * Construit un générateur avec une graine aléatoire.
	 */
	public GenerateurLabyrinthe()
	{
		this.hasard = new Random();
	}

	/**
	 * Construit un générateur avec une graine fixée (utile pour les
	 * tests unitaires reproductibles).
	 *
	 * @param graine graine du générateur aléatoire
	 */
	public GenerateurLabyrinthe(long graine)
	{
		this.hasard = new Random(graine);
	}

	/**
	 * Génère un nouveau labyrinthe parfait de la taille indiquée.
	 *
	 * @param nbLignes   nombre de lignes
	 * @param nbColonnes nombre de colonnes
	 * @return le labyrinthe généré
	 */
	public Labyrinthe generer(int nbLignes, int nbColonnes)
	{
		Labyrinthe labyrinthe = new Labyrinthe(nbLignes, nbColonnes);

		List<Position> pile = new ArrayList<>();
		Position depart = new Position(0, 0);
		labyrinthe.getCellule(depart).marquerVisitee();
		pile.add(depart);

		while (!pile.isEmpty())
		{
			Position courante = pile.get(pile.size() - 1);
			List<Direction> directions = directionsMelangees();

			Position suivante = null;
			Direction directionChoisie = null;

			for (Direction direction : directions)
			{
				Position voisine = courante.voisine(direction);
				if (labyrinthe.contient(voisine) && !labyrinthe.getCellule(voisine).estVisitee())
				{
					suivante = voisine;
					directionChoisie = direction;
					break;
				}
			}

			if (suivante != null)
			{
				labyrinthe.relier(courante, directionChoisie);
				labyrinthe.getCellule(suivante).marquerVisitee();
				pile.add(suivante);
			}
			else
			{
				pile.remove(pile.size() - 1);
			}
		}

		return labyrinthe;
	}

	/**
	 * Retourne la liste des quatre directions dans un ordre aléatoire.
	 *
	 * @return les directions mélangées
	 */
	private List<Direction> directionsMelangees()
	{
		List<Direction> directions = new ArrayList<>();
		Collections.addAll(directions, Direction.values());
		Collections.shuffle(directions, this.hasard);
		return directions;
	}
}
