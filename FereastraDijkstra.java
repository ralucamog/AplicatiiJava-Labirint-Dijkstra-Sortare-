import java.awt.*;
import java.awt.image.BufferedImage;
import java.util.PriorityQueue;
import javax.swing.*;

/**
 * Demonstrarea metodei GREEDY prin Algoritmul lui Dijkstra.
 * Găsește cel mai scurt drum într-un graf (aici, o grilă cu obstacole).
 * Structură date: Coadă de Prioritate (Min-Heap) pentru alegerea nodului optim.
 */
public class FereastraDijkstra extends JFrame {
    // Harta: 0 = Liber, 1 = Zid
    private int[][] harta = {
        {0, 0, 0, 0, 1, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0},
        {0, 1, 1, 0, 1, 0, 1, 1, 1, 1, 1, 1, 1, 0, 0},
        {0, 1, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 1, 0, 0},
        {0, 1, 0, 1, 1, 1, 1, 1, 0, 1, 1, 0, 1, 0, 0},
        {0, 1, 0, 0, 0, 0, 0, 1, 0, 0, 1, 0, 0, 0, 0},
        {0, 1, 1, 1, 1, 1, 0, 1, 0, 1, 1, 1, 1, 1, 0},
        {0, 0, 0, 0, 0, 0, 0, 1, 0, 0, 0, 0, 0, 0, 0},
        {1, 1, 1, 1, 1, 1, 0, 1, 1, 1, 0, 1, 1, 1, 1},
        {0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0},
        {0, 1, 1, 1, 1, 1, 1, 0, 1, 1, 1, 1, 1, 1, 0},
        {0, 0, 0, 0, 0, 1, 0, 0, 1, 0, 0, 0, 0, 0, 0},
        {0, 1, 1, 1, 0, 1, 0, 0, 1, 0, 1, 1, 1, 1, 0},
        {0, 0, 0, 1, 0, 0, 0, 0, 0, 0, 1, 0, 0, 0, 0},
        {1, 1, 0, 1, 1, 1, 1, 1, 1, 1, 1, 0, 1, 1, 1},
        {0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0}
    };

    private static final int ROWS = 15, COLS = 15;
    private JPanel[][] celule;
    private Node[][] noduri; // Matricea logică de noduri

    public FereastraDijkstra() {
        setTitle("Dijkstra - Drumul cel mai scurt (Greedy)");
        seteazaIconita();
        setSize(600, 600);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());

        JPanel panouGrid = new JPanel(new GridLayout(ROWS, COLS));
        celule = new JPanel[ROWS][COLS];
        noduri = new Node[ROWS][COLS];

        // Inițializare Grid Grafic și Logic
        for (int i = 0; i < ROWS; i++) {
            for (int j = 0; j < COLS; j++) {
                JPanel p = new JPanel();
                p.setBorder(BorderFactory.createLineBorder(Color.LIGHT_GRAY));
                if (harta[i][j] == 1) p.setBackground(Color.BLACK);
                else p.setBackground(Color.WHITE);
                
                // Setare Start (0,0) și Final (14,14)
                if (i == 0 && j == 0) { p.setBackground(Color.GREEN); p.add(new JLabel("S")); }
                else if (i == 14 && j == 14) { p.setBackground(Color.RED); p.add(new JLabel("F")); }

                celule[i][j] = p;
                panouGrid.add(p);
                noduri[i][j] = new Node(i, j);
            }
        }
        add(panouGrid, BorderLayout.CENTER);

        JButton btnStart = new JButton("Start Dijkstra");
        btnStart.addActionListener(e -> new Thread(this::ruleazaDijkstra).start());
        add(btnStart, BorderLayout.SOUTH);
    }

    private void ruleazaDijkstra() {
        // Coada de prioritate va returna mereu nodul cu distanța MINIMĂ estimată.
        // Aceasta este esența abordării GREEDY.
        PriorityQueue<Node> coada = new PriorityQueue<>();
        
        noduri[0][0].distanta = 0;
        coada.add(noduri[0][0]);
        boolean ajuns = false;

        while (!coada.isEmpty()) {
            // Extragem nodul cel mai apropiat (Greedy step)
            Node curent = coada.poll();
            int r = curent.x, c = curent.y;

            if (r == 14 && c == 14) { ajuns = true; break; }
            if (curent.vizitat) continue;
            curent.vizitat = true;

            // Vizualizare explorare (Galben)
            if (!(r == 0 && c == 0)) coloreaza(r, c, Color.YELLOW);
            try { Thread.sleep(30); } catch (Exception e) {}

            // Explorăm vecinii (Sus, Jos, Stânga, Dreapta)
            int[] dx = {-1, 1, 0, 0}, dy = {0, 0, -1, 1};
            for (int i = 0; i < 4; i++) {
                int nr = r + dx[i], nc = c + dy[i];
                
                // Relaxarea muchiilor: Dacă găsim un drum mai scurt către vecin, actualizăm
                if (nr >= 0 && nr < ROWS && nc >= 0 && nc < COLS && harta[nr][nc] == 0) {
                    if (curent.distanta + 1 < noduri[nr][nc].distanta) {
                        noduri[nr][nc].distanta = curent.distanta + 1;
                        noduri[nr][nc].parinte = curent; // Salvăm părintele pentru reconstrucție
                        coada.add(noduri[nr][nc]);
                        
                        // Vizualizare "Frontieră" (Cyan)
                        if (!(nr == 14 && nc == 14)) coloreaza(nr, nc, Color.CYAN);
                    }
                }
            }
        }
        
        if (ajuns) reconstruiesteDrumul();
    }

    // Reconstruiește drumul mergând din părinte în părinte de la Final la Start
    private void reconstruiesteDrumul() {
        Node nod = noduri[14][14];
        while (nod.parinte != null) {
            nod = nod.parinte;
            if (nod.x == 0 && nod.y == 0) break;
            coloreaza(nod.x, nod.y, Color.BLUE); // Drumul Optim
            try { Thread.sleep(50); } catch (Exception e) {}
        }
    }

    private void coloreaza(int r, int c, Color col) { SwingUtilities.invokeLater(() -> celule[r][c].setBackground(col)); }

    private void seteazaIconita() {
        BufferedImage image = new BufferedImage(64, 64, BufferedImage.TYPE_INT_ARGB);
        Graphics g = image.getGraphics();
        g.setColor(new Color(0, 150, 0)); 
        g.fillRect(0, 0, 64, 64);
        g.setColor(Color.WHITE);
        g.setFont(new Font("Arial", Font.BOLD, 40));
        g.drawString("D", 18, 45); 
        g.dispose();
        setIconImage(image);
    }

    // Clasă internă Node implementează Comparable pentru a fi folosită în PriorityQueue
    class Node implements Comparable<Node> {
        int x, y, distanta = 999999; // Distanță infinită inițial
        boolean vizitat = false;
        Node parinte = null;
        public Node(int x, int y) { this.x = x; this.y = y; }
        
        // Comparăm nodurile în funcție de distanță (pentru Min-Heap)
        public int compareTo(Node o) { return Integer.compare(this.distanta, o.distanta); }
    }
}