import java.awt.Graphics;
import java.awt.Rectangle;
import java.awt.Toolkit;
import java.awt.event.KeyEvent;
import java.awt.event.KeyListener;
import java.awt.event.MouseEvent;
import java.awt.event.MouseListener;
import java.util.ArrayList;
import java.util.List;
import javax.swing.JFrame;

public class Casse_Briques {

    public static void main(String[] args) {
        Fenetre f = new Fenetre();
    }

    static class Fenetre extends JFrame implements MouseListener, KeyListener {
        int px, py;
        int longueur, largeur; // "long" mot réservé en JAVA

        Raquette r;
        Balle b;
        List<Briques> lb;
        Obstacle[] obstacles = new Obstacle[3];

        boolean toucheGauche = false;
        boolean toucheDroite = false;

        // Constructeur Fenetre
        Fenetre() {
            // Initialisation des objets dans le constructeur
            this.setSize(800, 600);
            this.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

            r = new Raquette(350, 520, 100, 15);
            b = new Balle(390, 500);
            lb = new ArrayList<Briques>();

            int largBrique = 60;
            int hautBrique = 20;
            int espace = 5;
            int offsetX = 75;
            int offsetY = 50;

            obstacles[0] = new Obstacle(0, 0, 800, 20);        // Obstacle Haut
            obstacles[1] = new Obstacle(0, 20, 20, 580);       // Obstacle Gauche
            obstacles[2] = new Obstacle(780, 20, 20, 580);     // Obstacle Droite

            this.addMouseListener(this);
            this.addKeyListener(this);

            for (int i = 0; i < 30; i++) {
                int x = offsetX + (i % 10) * (largBrique + espace);
                int y = offsetY + (i / 10) * (hautBrique + espace);

                lb.add(new Briques(x, y, largBrique, hautBrique));
            }

            javax.swing.Timer timer = new javax.swing.Timer(16, e -> {
                int vitesseRaquette = 6;
                if (toucheGauche) {
                    r.x -= vitesseRaquette;
                    if (r.x < 20) r.x = 20;
                }
                if (toucheDroite) {
                    r.x += vitesseRaquette;
                    if (r.x + r.longueur > 780) r.x = 780 - r.longueur;
                }

                b.deplacer();

                Rectangle rectBalle = b.getBounds();

                // Collision Raquette
                if (rectBalle.intersects(r.getBounds())) {
                    b.Collision(r.getBounds());
                }

                // Collision Obstacles
                for (int i = 0; i < obstacles.length; i++) {
                    if (rectBalle.intersects(obstacles[i].getBounds())) {
                        b.Collision(obstacles[i].getBounds());
                        break;
                    }
                }

                // Collision Briques
                for (int i = 0; i < lb.size(); i++) {
                    Briques briq = lb.get(i);
                    if (!briq.detruite && rectBalle.intersects(briq.getBounds())) {
                        briq.detruire();
                        b.Collision(briq.getBounds());
                        break;
                    }
                }

                repaint();
            });
            timer.start();

            this.setLocationRelativeTo(null);
            this.setVisible(true);
        }

        //------------------------MouseListner-------------------------------
        @Override
        public void mouseClicked(MouseEvent e) {
            //System.out.println("Souris cliquée !");
        }

        @Override
        public void mousePressed(MouseEvent e) {
            //System.out.println("Bouton enfoncé");
        }

        @Override
        public void mouseReleased(MouseEvent e) {
            //System.out.println("Bouton relâché");
        }

        @Override
        public void mouseEntered(MouseEvent e) {
            //System.out.println("La souris est entrée dans le composant");
        }

        @Override
        public void mouseExited(MouseEvent e) {
            //System.out.println("La souris a quitté le composant");
        }

        //--------------------Keylistner-----------------------------------
        @Override
        public void keyTyped(KeyEvent e) {
            // Déclenché lorsqu'un caractère est généré (ex: 'a')
        }

        @Override
        public void keyPressed(KeyEvent e) {
            int key = e.getKeyCode();
            // Déclenché dès qu'une touche est enfoncée
            System.out.println("Touche enfoncée : " + KeyEvent.getKeyText(e.getKeyCode()));

            if (key == KeyEvent.VK_LEFT) toucheGauche = true;
            if (key == KeyEvent.VK_RIGHT) toucheDroite = true;
        }

        @Override
        public void keyReleased(KeyEvent e) {
            // Déclenché lorsque la touche est relâchée
            int key = e.getKeyCode();
            if (key == KeyEvent.VK_LEFT) toucheGauche = false;
            if (key == KeyEvent.VK_RIGHT) toucheDroite = false;
        }

        //-----------------Paint-------------------------
        @Override
        public void paint(Graphics g) {
            super.paint(g); // Efface l'écran

            // Dessiner la balle, la raquette, les 3 obstacles et les briques
            for (int i = 0; i < obstacles.length; i++) {
                obstacles[i].dessiner(g);
            }

            for (int i = 0; i < lb.size(); i++) {
                lb.get(i).dessiner(g);
            }

            b.dessiner(g);
            r.dessiner(g);

            Toolkit.getDefaultToolkit().sync();
        }
    }

    static class Raquette {
        int x, y;
        int longueur, largeur;

        // Constructeur de la raquette
        Raquette(int pos_x, int pos_y, int longueur, int largeur) {
            this.x = pos_x;
            this.y = pos_y;
            this.longueur = longueur;
            this.largeur = largeur;
        }

        void dessiner(Graphics g) {
            g.fillRect(x, y, longueur, largeur);
        }

        void deplacer() {}

        public Rectangle getBounds() {
            return new Rectangle(x, y, longueur, largeur);
        }
    }

    static class Balle {
        int x, y;
        int dx, dy;

        // Constructeur de la balle
        Balle(int x, int y) {
            this.x = x;
            this.y = y;
            this.dx = 3;
            this.dy = -3;
        }

        void dessiner(Graphics g) {
            g.fillOval(x, y, 20, 20); // 20px de diamètre par exemple
        }

        void deplacer() {
            x += dx;
            y += dy;
        }

        public void Collision(Rectangle obstacle) {
            Rectangle rectBalle = getBounds();

            if (rectBalle.y + rectBalle.height - dy <= obstacle.y || rectBalle.y - dy >= obstacle.y + obstacle.height) {
                this.dy = -this.dy;
            } else {
                this.dx = -this.dx;
            }
        }

        public Rectangle getBounds() {
            return new Rectangle(x, y, 20, 20); // Hitbox Autour du cercle
        }
    }

    static class Obstacle {
        int x, y;
        int longueur, largeur;

        Obstacle(int x, int y, int longueur, int largeur) {
            this.x = x;
            this.y = y;
            this.longueur = longueur;
            this.largeur = largeur;
        }

        void dessiner(Graphics g) {
            g.fillRect(x, y, longueur, largeur);
        }

        public Rectangle getBounds() {
            return new Rectangle(x, y, longueur, largeur);
        }
    }

    static class Briques extends Obstacle {
        boolean detruite;

        // Constructeur des briques
        Briques(int x, int y, int longueur, int largeur) {
            super(x, y, longueur, largeur); // Appelle le constructeur de Obstacle ( toujours en premier) et fait référence à la classe parente obstacle (super())
            this.detruite = false;
        }

        @Override
        void dessiner(Graphics g) {
            if (!detruite) {
                super.dessiner(g);
            }
        }

        public void detruire() {
            this.detruite = true;
        }
    }
}
