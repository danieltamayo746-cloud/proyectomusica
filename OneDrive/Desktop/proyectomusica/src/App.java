import javax.swing.SwingUtilities;

public class App {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            FrmMusiteca ventana = new FrmMusiteca();
            ventana.setVisible(true);
            ventana.cargarDatos();
        });
    }
}