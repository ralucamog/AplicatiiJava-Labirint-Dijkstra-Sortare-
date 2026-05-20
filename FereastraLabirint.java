import java.awt.*;
import java.awt.image.BufferedImage;
import javax.swing.*;

/**
 * Demonstrarea metodei BACKTRACKING.
 * Problema: Găsirea ieșirii dintr-un labirint.
 * Concept: Explorare DFS (Depth-First Search) cu revenire la stare anterioară în caz de eșec.
 */
public class FereastraLabirint extends JFrame {
    
    // Matricea labirintului.
    // 0 = Drum Liber, 1 = Zid, 9 = Destinație (Ieșire)
    // NOTĂ: Configurația este aleasă intenționat pentru a forța Backtracking-ul
    // (există un drum fals spre dreapta).
    private int[][] labirint = {
        {0, 0, 0, 0, 0, 0, 1, 0, 0, 0},
        {0, 1, 1, 1, 1, 1, 1, 0, 1, 0},
        {0, 1, 0, 0, 0, 0, 0, 0, 1, 0},
        {0, 1, 0, 1, 1, 1, 1, 1, 1, 0},
        {0, 0, 0, 1, 0, 0, 0, 0, 0, 0},
        {1, 1, 0, 1, 0, 1, 1, 1, 1, 1},
        {0, 0, 0, 0, 0, 1, 0, 0, 0, 0},
        {0, 1, 1, 1, 1, 1, 0, 1, 1, 0},
        {0, 0, 0, 0, 0, 0, 0, 1, 9, 0},
        {1, 1, 1, 1, 1, 1, 1, 1, 1, 1}
    };

    private static final int VITEZA = 400; // Viteza animației (ms)
    private JPanel[][] celule;

    public FereastraLabirint() {
        setTitle("Backtracking - Labirint");
        seteazaIconita();
        setSize(500, 500);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());

        // Creăm o grilă grafică de 10x10 JPanel-uri
        JPanel panouGrid = new JPanel(new GridLayout(10, 10));
        celule = new JPanel[10][10];

        for (int i = 0; i < 10; i++) {
            for (int j = 0; j < 10; j++) {
                JPanel p = new JPanel();
                p.setBorder(BorderFactory.createLineBorder(Color.GRAY));
                // Inițializare culori pe baza matricei
                if (labirint[i][j] == 1) p.setBackground(Color.BLACK); // Zid
                else if (labirint[i][j] == 9) p.setBackground(Color.ORANGE); // Final
                else p.setBackground(Color.WHITE); // Drum
                celule[i][j] = p;
                panouGrid.add(p);
            }
        }
        add(panouGrid, BorderLayout.CENTER);

        JButton startBtn = new JButton("Start (Observați capcana!)");
        startBtn.addActionListener(e -> new Thread(() -> rezolvaLabirint(0, 0)).start());
        add(startBtn, BorderLayout.SOUTH);
    }

    /**
     * Funcția recursivă de Backtracking.
     * Încearcă să avanseze dintr-o poziție (row, col).
     * @return true dacă s-a găsit ieșirea, false altfel.
     */
    private boolean rezolvaLabirint(int row, int col) {
        // 1. Condiții de oprire (limite matrice)
        if (row < 0 || col < 0 || row >= 10 || col >= 10) return false;

        // 2. Succes: Am găsit ieșirea
        if (labirint[row][col] == 9) {
            colorare(row, col, Color.GREEN);
            JOptionPane.showMessageDialog(this, "Ieșire găsită!");
            return true;
        }

        // 3. Eșec: Zid sau deja vizitat (3)
        if (labirint[row][col] == 1 || labirint[row][col] == 3) return false;

        // --- PASUL DE AVANSARE ---
        labirint[row][col] = 3; // Marcăm ca vizitat
        colorare(row, col, Color.BLUE); // Desenăm omulețul
        dormi(VITEZA);

        // Ordinea direcțiilor este critică pentru demonstrație!
        // Încercăm întâi DREAPTA (unde este capcana) pentru a forța revenirea.
        if (rezolvaLabirint(row, col + 1)) return true; // Dreapta
        if (rezolvaLabirint(row + 1, col)) return true; // Jos (Corect)
        if (rezolvaLabirint(row, col - 1)) return true; // Stânga
        if (rezolvaLabirint(row - 1, col)) return true; // Sus

        // --- PASUL DE BACKTRACKING (REVENIRE) ---
        // Dacă am ajuns aici, înseamnă că nicio direcție nu e bună.
        // Ne "retragem" și marcăm drumul ca fiind greșit (Roșu).
        colorare(row, col, Color.RED); 
        dormi(VITEZA);
        
        return false;
    }

    // Actualizează interfața grafică în siguranță (thread-safe)
    private void colorare(int r, int c, Color culoare) {
        SwingUtilities.invokeLater(() -> celule[r][c].setBackground(culoare));
    }
    
    private void dormi(int ms) { try { Thread.sleep(ms); } catch (Exception e) {} }

    private void seteazaIconita() {
        BufferedImage image = new BufferedImage(64, 64, BufferedImage.TYPE_INT_ARGB);
        Graphics g = image.getGraphics();
        g.setColor(Color.ORANGE); 
        g.fillRect(0, 0, 64, 64);
        g.setColor(Color.WHITE);
        g.setFont(new Font("Arial", Font.BOLD, 40));
        g.drawString("L", 20, 45); 
        g.dispose();
        setIconImage(image);
    }
}