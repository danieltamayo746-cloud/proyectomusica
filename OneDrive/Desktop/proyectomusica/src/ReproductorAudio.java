import javazoom.jl.player.Player;
import java.io.BufferedInputStream;
import java.io.FileInputStream;

public class ReproductorAudio {
    private static Player playerActual = null;

    public static void reproducir(String nombreArchivo) {
        detener();
        try {
            FileInputStream fis = new FileInputStream(nombreArchivo);
            BufferedInputStream bis = new BufferedInputStream(fis);
            playerActual = new Player(bis);

            Thread hilo = new Thread(() -> {
                try {
                    playerActual.play();
                } catch (Exception e) {
                    System.err.println("Error al reproducir: " + e.getMessage());
                }
            });
            hilo.start();
        } catch (Exception e) {
            System.err.println("No se pudo abrir el archivo de audio: " + nombreArchivo);
            System.err.println("Error: " + e.getMessage());
        }
    }

    public static void detener() {
        if (playerActual != null) {
            playerActual.close();
            playerActual = null;
        }
    }
}