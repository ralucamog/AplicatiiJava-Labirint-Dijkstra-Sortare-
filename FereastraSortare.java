import java.awt.*;
import java.awt.image.BufferedImage;
import java.util.Random;
import javax.swing.*;

/**
 * Demonstrarea metodei DIVIDE ET IMPERA prin algoritmul QuickSort.
 * Complexitate medie: O(n log n).
 * Complexitate worst-case: O(n^2).
 */
public class FereastraSortare extends JFrame {
    private int[] valori;
    private static final int NUMAR_ELEMENTE = 12; 
    private PanouDesenare panou;
    
    // Variabile pentru vizualizare (ce elemente sunt comparate în momentul curent)
    private int indexRosu = -1; // Elementul pivot sau cel mutat
    private int indexVerde = -1; // Elementul comparat

    public FereastraSortare() {
        setTitle("Vizualizare QuickSort (Divide et Impera)");
        seteazaIconita();
        setSize(800, 400);
        setLocationRelativeTo(null);
        
        // Initializare array cu valori random între 1 și 99
        valori = new int[NUMAR_ELEMENTE];
        Random rand = new Random();
        for (int i = 0; i < NUMAR_ELEMENTE; i++) valori[i] = rand.nextInt(99) + 1; 

        panou = new PanouDesenare();
        add(panou, BorderLayout.CENTER);

        JButton startBtn = new JButton("Start Sortare");
        add(startBtn, BorderLayout.SOUTH);

        startBtn.addActionListener(e -> {
            // Rulăm algoritmul pe un THREAD SEPARAT.
            // Dacă am rula pe thread-ul principal (UI), fereastra ar îngheța până la finalul sortării.
            new Thread(() -> {
                quickSort(0, NUMAR_ELEMENTE - 1);
                // Curățăm culorile la final
                indexRosu = -1; indexVerde = -1; panou.repaint();
                JOptionPane.showMessageDialog(null, "Sortare Completă!");
            }).start();
        });
    }

    /**
     * Algoritmul recursiv QuickSort.
     * Pasul DIVIDE: Împarte lista în două sub-liste bazate pe pivot.
     * Pasul IMPERA: Sortează recursiv sub-listele.
     */
    private void quickSort(int low, int high) {
        if (low < high) {
            // Obținem indexul de partiționare (locul unde pivotul este așezat final)
            int pi = partition(low, high);

            // Apel recursiv pentru partea stângă și dreaptă
            quickSort(low, pi - 1);
            quickSort(pi + 1, high);
        }
    }

    /**
     * Funcția de partiționare.
     * Alege ultimul element ca pivot și mută elementele mai mici în stânga lui.
     */
    private int partition(int low, int high) {
        int pivot = valori[high];
        int i = (low - 1); // Indexul elementului mai mic
        
        for (int j = low; j < high; j++) {
            // Vizualizare: colorăm elementele comparate
            indexRosu = high; indexVerde = j; panou.repaint();
            try { Thread.sleep(900); } catch (Exception e) {} // Pauză pentru animație

            // Dacă elementul curent e mai mic decât pivotul
            if (valori[j] < pivot) {
                i++;
                swap(i, j);
            }
        }
        // Mutăm pivotul la locul său corect
        swap(i + 1, high);
        return i + 1;
    }

    // Funcție auxiliară pentru interschimbare și actualizare grafică
    private void swap(int a, int b) {
        indexRosu = a; indexVerde = b; panou.repaint();
        int temp = valori[a]; valori[a] = valori[b]; valori[b] = temp;
        try { Thread.sleep(600); } catch (Exception e) {}
    }

    private void seteazaIconita() {
        BufferedImage image = new BufferedImage(64, 64, BufferedImage.TYPE_INT_ARGB);
        Graphics g = image.getGraphics();
        g.setColor(Color.BLUE);
        g.fillRect(0, 0, 64, 64);
        g.setColor(Color.WHITE);
        g.setFont(new Font("Arial", Font.BOLD, 40));
        g.drawString("S", 18, 45);
        g.dispose();
        setIconImage(image);
    }

    // Clasă internă responsabilă de desenarea array-ului
    private class PanouDesenare extends JPanel {
        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g); // Curăță ecranul
            g.setFont(new Font("Arial", Font.BOLD, 24));
            
            // Calcule pentru centrarea desenului
            int latimeCasuta = 50; int spatiu = 10;
            int startX = (getWidth() - (NUMAR_ELEMENTE * (latimeCasuta + spatiu))) / 2;
            int startY = getHeight() / 2 - 25;

            for (int i = 0; i < NUMAR_ELEMENTE; i++) {
                int x = startX + i * (latimeCasuta + spatiu);
                
                // Logică de colorare condiționată
                if (i == indexRosu) g.setColor(Color.RED);
                else if (i == indexVerde) g.setColor(Color.GREEN);
                else g.setColor(Color.LIGHT_GRAY);
                
                g.fillRect(x, startY, latimeCasuta, latimeCasuta);
                g.setColor(Color.BLACK);
                g.drawRect(x, startY, latimeCasuta, latimeCasuta);
                
                // Centrare text în pătrat
                String text = String.valueOf(valori[i]);
                FontMetrics fm = g.getFontMetrics();
                g.drawString(text, x + (latimeCasuta - fm.stringWidth(text))/2, startY + (latimeCasuta - fm.getHeight())/2 + fm.getAscent());
            }
        }
    }
}