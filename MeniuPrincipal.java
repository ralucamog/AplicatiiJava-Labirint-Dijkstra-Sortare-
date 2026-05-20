import java.awt.*;
import java.awt.image.BufferedImage;
import javax.swing.*;

/**
 * Clasa de intrare în aplicație.
 * Gestionează fereastra principală și navigarea către cei 3 algoritmi.
 */
public class MeniuPrincipal extends JFrame {

    public MeniuPrincipal() {
        // Configurarea ferestrei principale (Titlu, dimensiuni, poziționare)
        setTitle("Proiect Algoritmi Fundamentali");
        seteazaIconita(); // Generează dinamic iconița aplicației
        setSize(400, 300);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null); // Centrează fereastra pe ecran
        
        // Folosim GridLayout pentru a aranja butoanele unul sub altul
        setLayout(new GridLayout(4, 1, 10, 10));

        JLabel label = new JLabel("Alege Algoritmul", SwingConstants.CENTER);
        label.setFont(new Font("Arial", Font.BOLD, 20));
        add(label);

        // --- BUTON 1: DIVIDE ET IMPERA ---
        JButton btnSortare = new JButton("1. Sortare (Divide et Impera - QuickSort)");
        btnSortare.addActionListener(e -> new FereastraSortare().setVisible(true));
        add(btnSortare);

        // --- BUTON 2: BACKTRACKING ---
        JButton btnBacktracking = new JButton("2. Labirint (Backtracking)");
        btnBacktracking.addActionListener(e -> new FereastraLabirint().setVisible(true));
        add(btnBacktracking);

        // --- BUTON 3: GREEDY ---
        JButton btnGreedy = new JButton("3. Dijkstra (Greedy)");
        btnGreedy.addActionListener(e -> new FereastraDijkstra().setVisible(true));
        add(btnGreedy);
    }

    /**
     * Metoda main - Punctul de intrare în program.
     * Folosește SwingUtilities.invokeLater pentru a asigura că interfața grafică
     * este creată pe firul de execuție dedicat (Event Dispatch Thread).
     */
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new MeniuPrincipal().setVisible(true));
    }

    // Generează o iconiță simplă în memorie (litera M) pentru a evita fișierele externe.
    private void seteazaIconita() {
        BufferedImage image = new BufferedImage(64, 64, BufferedImage.TYPE_INT_ARGB);
        Graphics g = image.getGraphics();
        g.setColor(new Color(50, 50, 50)); 
        g.fillRect(0, 0, 64, 64);
        g.setColor(Color.WHITE);
        g.setFont(new Font("Arial", Font.BOLD, 40));
        g.drawString("M", 15, 45); 
        g.dispose();
        setIconImage(image);
    }
}