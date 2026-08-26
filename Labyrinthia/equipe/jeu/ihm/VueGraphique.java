package jeu.ihm;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import java.util.List;
import java.util.function.Consumer;

import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.SwingUtilities;

import jeu.metier.Direction;
import jeu.metier.Partie;
import jeu.metier.Position;
import jeu.metier.Score;

/**
 * Vue graphique du jeu, basée sur Swing. Affiche le labyrinthe via un
 * {@link PanneauLabyrinthe}, des informations de partie, et des
 * boutons d'action. Cette classe ne contient aucune règle de jeu :
 * elle transmet les actions de l'utilisateur au contrôleur via des
 * callbacks, et se contente d'afficher ce qu'on lui demande d'afficher.
 *
 * @author Groupe X
 * @version 1.0
 */
public class VueGraphique extends JFrame
{
	/** Panneau de dessin du labyrinthe. */
	private PanneauLabyrinthe panneauLabyrinthe;

	/** Étiquette affichant le nombre de coups et le temps écoulé. */
	private JLabel labelInfos;

	/** Callback invoqué lorsqu'une direction de déplacement est demandée. */
	private Consumer<Direction> surDeplacement;

	/** Callback invoqué lorsqu'une nouvelle partie est demandée. */
	private Runnable surNouvellePartie;

	/** Callback invoqué lorsque l'aide (chemin solution) est demandée. */
	private Runnable surAide;

	/** Callback invoqué lorsque l'affichage des scores est demandé. */
	private Runnable surScores;

	/**
	 * Construit et affiche la fenêtre du jeu.
	 */
	public VueGraphique()
	{
		super("Labyrinthia");

		this.panneauLabyrinthe = new PanneauLabyrinthe();

		setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
		setLayout(new BorderLayout());

		add(this.panneauLabyrinthe, BorderLayout.CENTER);
		add(construirePanneauHaut(), BorderLayout.NORTH);
		add(construirePanneauBas(),  BorderLayout.SOUTH);

		configurerControlesClavier();

		pack();
		setLocationRelativeTo(null);
		setVisible(true);
	}

	/* - - - - - - - - - - - - - */
	/* Construction de l'UI      */
	/* - - - - - - - - - - - - - */

	/**
	 * Construit le panneau du haut, contenant les informations de
	 * partie (coups joués, temps écoulé).
	 *
	 * @return le panneau construit
	 */
	private JPanel construirePanneauHaut()
	{
		JPanel panneau = new JPanel(new FlowLayout(FlowLayout.CENTER));
		this.labelInfos = new JLabel("Aucune partie en cours");
		panneau.add(this.labelInfos);
		return panneau;
	}

	/**
	 * Construit le panneau du bas, contenant les boutons d'action.
	 *
	 * @return le panneau construit
	 */
	private JPanel construirePanneauBas()
	{
		JPanel panneau = new JPanel(new FlowLayout(FlowLayout.CENTER));

		JButton boutonNouvellePartie = new JButton("Nouvelle partie");
		JButton boutonAide           = new JButton("Afficher la solution");
		JButton boutonScores         = new JButton("Meilleurs scores");

		boutonNouvellePartie.addActionListener(e -> { if (this.surNouvellePartie != null) this.surNouvellePartie.run(); redonnerFocus(); });
		boutonAide          .addActionListener(e -> { if (this.surAide           != null) this.surAide.run();           redonnerFocus(); });
		boutonScores        .addActionListener(e -> { if (this.surScores         != null) this.surScores.run();         redonnerFocus(); });

		panneau.add(boutonNouvellePartie);
		panneau.add(boutonAide);
		panneau.add(boutonScores);
		return panneau;
	}

	/**
	 * Configure l'écoute du clavier (flèches directionnelles ou ZQSD)
	 * pour déplacer le joueur.
	 */
	private void configurerControlesClavier()
	{
		this.panneauLabyrinthe.setFocusable(true);
		this.panneauLabyrinthe.addKeyListener(new KeyAdapter()
		{
			@Override
			public void keyPressed(KeyEvent e)
			{
				Direction direction = traduireTouche(e.getKeyCode());
				if (direction != null && surDeplacement != null)
					surDeplacement.accept(direction);
			}
		});
	}

	/**
	 * Traduit un code touche clavier (flèches ou ZQSD) en direction.
	 *
	 * @param keyCode code de la touche pressée
	 * @return la direction correspondante, ou {@code null} si non gérée
	 */
	private Direction traduireTouche(int keyCode)
	{
		switch (keyCode)
		{
			case KeyEvent.VK_UP   :
			case KeyEvent.VK_Z    : return Direction.NORD ;
			case KeyEvent.VK_DOWN :
			case KeyEvent.VK_S    : return Direction.SUD  ;
			case KeyEvent.VK_LEFT :
			case KeyEvent.VK_Q    : return Direction.OUEST;
			case KeyEvent.VK_RIGHT:
			case KeyEvent.VK_D    : return Direction.EST  ;
			default               : return null;
		}
	}

	/** Redonne le focus clavier au panneau de jeu (après un clic sur un bouton). */
	private void redonnerFocus()
	{
		this.panneauLabyrinthe.requestFocusInWindow();
	}

	/* - - - - - - - - - - - - - */
	/* Enregistrement callbacks  */
	/* - - - - - - - - - - - - - */

	/** @param callback appelé avec la direction demandée par le joueur */
	public void surDeplacement(Consumer<Direction> callback) { this.surDeplacement = callback; }

	/** @param callback appelé lorsqu'une nouvelle partie est demandée */
	public void surNouvellePartie(Runnable callback) { this.surNouvellePartie = callback; }

	/** @param callback appelé lorsque l'aide est demandée */
	public void surAide(Runnable callback) { this.surAide = callback; }

	/** @param callback appelé lorsque l'affichage des scores est demandé */
	public void surScores(Runnable callback) { this.surScores = callback; }

	/* - - - - - - - - - - - - - */
	/* Mises à jour d'affichage  */
	/* - - - - - - - - - - - - - */

	/**
	 * Met à jour l'affichage pour refléter l'état d'une partie.
	 *
	 * @param partie partie à afficher
	 */
	public void afficherPartie(Partie partie)
	{
		this.panneauLabyrinthe.setPartie(partie);
		this.labelInfos.setText(
			"Coups : " + partie.getJoueur().getNbCoups()
			+ "   |   Temps : " + partie.getTempsEcouleSecondes() + "s");
		pack();
		redonnerFocus();
	}

	/**
	 * Affiche le chemin solution par-dessus le labyrinthe.
	 *
	 * @param chemin chemin à afficher
	 */
	public void afficherChemin(List<Position> chemin)
	{
		this.panneauLabyrinthe.setChemin(chemin);
		if (chemin.isEmpty())
			afficherMessage("Aucun chemin trouvé.");
	}

	/**
	 * Affiche la liste des meilleurs scores dans une boîte de dialogue.
	 *
	 * @param scores scores à afficher
	 */
	public void afficherScores(List<Score> scores)
	{
		StringBuilder sb = new StringBuilder();
		scores.stream()
			.sorted((a, b) -> Integer.compare(a.getNbCoups(), b.getNbCoups()))
			.limit(10)
			.forEach(s -> sb.append(s.getNom()).append(" - ")
				.append(s.getNbCoups()).append(" coups - ")
				.append(s.getTempsSecondes()).append("s\n"));

		if (sb.length() == 0) sb.append("Aucun score enregistré.");

		JOptionPane.showMessageDialog(this, sb.toString(), "Meilleurs scores", JOptionPane.INFORMATION_MESSAGE);
	}

	/**
	 * Affiche un message informatif dans une boîte de dialogue.
	 *
	 * @param message message à afficher
	 */
	public void afficherMessage(String message)
	{
		JOptionPane.showMessageDialog(this, message);
	}

	/**
	 * Demande à l'utilisateur la taille de labyrinthe souhaitée.
	 *
	 * @return la taille saisie (>= 3), ou {@code -1} si l'utilisateur a annulé
	 */
	public int demanderTaille()
	{
		while (true)
		{
			String saisie = JOptionPane.showInputDialog(this, "Taille du labyrinthe :", "10");
			if (saisie == null) return -1;

			try
			{
				int taille = Integer.parseInt(saisie.trim());
				if (taille >= 3) return taille;
				afficherMessage("La taille doit être d'au moins 3.");
			}
			catch (NumberFormatException e)
			{
				afficherMessage("Veuillez saisir un nombre entier.");
			}
		}
	}

	/**
	 * Demande à l'utilisateur son nom, pour l'enregistrement d'un score.
	 *
	 * @return le nom saisi, ou {@code null} si annulé ou vide
	 */
	public String demanderNom()
	{
		String nom = JOptionPane.showInputDialog(this, "Bravo ! Entrez votre nom :", "Score");
		return (nom == null || nom.isBlank()) ? null : nom.trim();
	}

	/**
	 * Exécute une action sur le thread d'interface graphique Swing
	 * (Event Dispatch Thread).
	 *
	 * @param action action à exécuter
	 */
	public static void surThreadGraphique(Runnable action)
	{
		SwingUtilities.invokeLater(action);
	}
}
