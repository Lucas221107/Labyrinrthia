package jeu.metier;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Queue;

/**
 * Calcule le plus court chemin entre l'entrée et la sortie d'un
 * labyrinthe grâce à un parcours en largeur (BFS), adapté puisque
 * toutes les arêtes du graphe des cellules ont un poids identique.
 *
 * @author Groupe X
 * @version 1.0
 */
public class Solveur
{
	/**
	 * Calcule le plus court chemin entre l'entrée et la sortie du
	 * labyrinthe donné.
	 *
	 * @param labyrinthe labyrinthe à résoudre
	 * @return la liste ordonnée des positions du chemin (entrée incluse
	 *         en premier, sortie incluse en dernier), ou une liste vide
	 *         si aucun chemin n'existe
	 */
	public List<Position> resoudre(Labyrinthe labyrinthe)
	{
		Position depart = labyrinthe.getEntree();
		Position arrivee = labyrinthe.getSortie();

		Map<Position, Position> predecesseurs = new HashMap<>();
		Queue<Position> aTraiter = new ArrayDeque<>();

		predecesseurs.put(depart, null);
		aTraiter.add(depart);

		while (!aTraiter.isEmpty())
		{
			Position courante = aTraiter.poll();

			if (courante.equals(arrivee))
				return reconstruireChemin(predecesseurs, arrivee);

			for (Direction direction : Direction.values())
			{
				if (!labyrinthe.peutSeDeplacer(courante, direction)) continue;

				Position voisine = courante.voisine(direction);
				if (predecesseurs.containsKey(voisine)) continue;

				predecesseurs.put(voisine, courante);
				aTraiter.add(voisine);
			}
		}

		return new ArrayList<>();
	}

	/**
	 * Reconstruit le chemin depuis la table des prédécesseurs calculée
	 * par le BFS.
	 *
	 * @param predecesseurs table associant chaque position visitée à
	 *                       la position depuis laquelle elle a été
	 *                       atteinte
	 * @param arrivee        position d'arrivée du chemin
	 * @return le chemin reconstruit, dans l'ordre entrée -> sortie
	 */
	private List<Position> reconstruireChemin(Map<Position, Position> predecesseurs, Position arrivee)
	{
		List<Position> chemin = new ArrayList<>();
		Position courante = arrivee;

		while (courante != null)
		{
			chemin.add(courante);
			courante = predecesseurs.get(courante);
		}

		Collections.reverse(chemin);
		return chemin;
	}
}
