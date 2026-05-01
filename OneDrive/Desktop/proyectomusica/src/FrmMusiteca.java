import javax.swing.*;
import javax.swing.tree.DefaultMutableTreeNode;
import javax.swing.tree.DefaultTreeCellRenderer;
import javax.swing.tree.DefaultTreeModel;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.File;
import java.util.List;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import entidades.Artista;
import entidades.Cancion;

public class FrmMusiteca extends JFrame {
    private JTree arbol;
    private DefaultTreeCellRenderer renderer;
    private JLabel lblFoto;
    private JLabel lblInfo;
    private List<Artista> artistas;
    private ImageIcon iconoCarpeta;
    private ImageIcon iconoNota;

    public FrmMusiteca() {
        setTitle("Musiteca - Gestion de Musica");
        setSize(900, 600);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        inicializarComponentes();
        configurarArbol();
    }

    private void inicializarComponentes() {
        ImageIcon iconoMusica = new ImageIcon("src/iconos/musica.png");
        JButton btnReproducir = new JButton(iconoMusica);
        btnReproducir.setToolTipText("Reproducir cancion");
        btnReproducir.setFocusPainted(false);

        JToolBar tbMusiteca = new JToolBar();
        tbMusiteca.add(btnReproducir);
        add(tbMusiteca, BorderLayout.NORTH);

        ImageIcon imgCarpeta = crearIconoCarpeta();
        ImageIcon imgNota = crearIconoNota();

        this.iconoCarpeta = imgCarpeta;
        this.iconoNota = imgNota;

        DefaultMutableTreeNode raiz = new DefaultMutableTreeNode("Artistas");
        arbol = new JTree(raiz);

        renderer = new DefaultTreeCellRenderer() {
            @Override
            public Component getTreeCellRendererComponent(JTree tree, Object value,
                    boolean sel, boolean expanded, boolean leaf, int row, boolean hasFocus) {
                Component c = super.getTreeCellRendererComponent(tree, value, sel, expanded, leaf, row, hasFocus);
                if (leaf && value != raiz) {
                    setIcon(iconoNota);
                } else if (value == raiz) {
                    setIcon(null);
                } else {
                    setIcon(iconoCarpeta);
                }
                return c;
            }
        };
        renderer.setLeafIcon(imgNota);
        renderer.setClosedIcon(imgCarpeta);
        renderer.setOpenIcon(imgCarpeta);
        arbol.setCellRenderer(renderer);

        JScrollPane panelIzquierdo = new JScrollPane(arbol);

        JPanel panelDerecho = new JPanel(new BorderLayout());
        lblFoto = new JLabel("Sin foto disponible", SwingConstants.CENTER);
        lblFoto.setPreferredSize(new Dimension(300, 300));
        lblInfo = new JLabel();
        lblInfo.setHorizontalAlignment(SwingConstants.CENTER);
        lblInfo.setVerticalAlignment(SwingConstants.TOP);
        lblInfo.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        panelDerecho.add(lblFoto, BorderLayout.CENTER);
        panelDerecho.add(lblInfo, BorderLayout.SOUTH);

        JSplitPane spMusiteca = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT, panelIzquierdo, panelDerecho);
        spMusiteca.setDividerLocation(280);
        add(spMusiteca, BorderLayout.CENTER);

        btnReproducir.addActionListener(e -> reproducirCancion());

        addWindowListener(new java.awt.event.WindowAdapter() {
            @Override
            public void windowClosing(java.awt.event.WindowEvent windowEvent) {
                ReproductorAudio.detener();
            }
        });
    }

    private ImageIcon crearIconoCarpeta() {
        int tamano = 20;
        BufferedImage img = new BufferedImage(tamano, tamano, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = img.createGraphics();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g.setColor(new Color(255, 200, 50));
        g.fillRoundRect(2, 4, 16, 14, 2, 2);
        g.setColor(new Color(200, 150, 0));
        g.fillRect(2, 4, 5, 14);
        g.dispose();
        return new ImageIcon(img);
    }

    private ImageIcon crearIconoNota() {
        int tamano = 20;
        BufferedImage img = new BufferedImage(tamano, tamano, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = img.createGraphics();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g.setColor(new Color(100, 100, 200));
        g.fillOval(3, 10, 8, 8);
        g.fillRect(9, 3, 2, 12);
        g.fillRect(11, 3, 6, 2);
        g.dispose();
        return new ImageIcon(img);
    }

    // Al hacer clic en una cancion se reproduce automaticamente
    private void configurarArbol() {
        arbol.addTreeSelectionListener(e -> {
            DefaultMutableTreeNode nodo = (DefaultMutableTreeNode) arbol.getLastSelectedPathComponent();
            if (nodo != null && nodo.getUserObject() != null) {
                mostrarFoto(nodo);
                mostrarInfoCancion(nodo);
                if (nodo.isLeaf()) {
                    reproducirCancion();
                }
            }
        });
    }

    public void cargarDatos() {
        try {
            ObjectMapper objectMapper = new ObjectMapper();
            File archivoJson = new File("src/datos/Musiteca.json");

            if (!archivoJson.exists()) {
                JOptionPane.showMessageDialog(this,
                    "No se encontro el archivo Musiteca.json en src/datos/",
                    "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }

            JsonNode jsonNode = objectMapper.readTree(archivoJson);
            artistas = objectMapper.readValue(
                jsonNode.get("artistas").toString(),
                objectMapper.getTypeFactory().constructCollectionType(List.class, Artista.class)
            );

            DefaultMutableTreeNode raiz = (DefaultMutableTreeNode) arbol.getModel().getRoot();
            raiz.removeAllChildren();

            for (Artista artista : artistas) {
                DefaultMutableTreeNode nodoArtista = new DefaultMutableTreeNode(artista.getNombre());
                if (artista.getCanciones() != null) {
                    for (Cancion cancion : artista.getCanciones()) {
                        DefaultMutableTreeNode nodoCancion = new DefaultMutableTreeNode(cancion.getTitulo());
                        nodoArtista.add(nodoCancion);
                    }
                }
                raiz.add(nodoArtista);
            }

            ((DefaultTreeModel) arbol.getModel()).reload();

        } catch (Exception e) {
            JOptionPane.showMessageDialog(this,
                "Error al cargar datos: " + e.getMessage(),
                "Error", JOptionPane.ERROR_MESSAGE);
            e.printStackTrace();
        }
    }

    private String obtenerCarpetaArtista(DefaultMutableTreeNode nodo) {
        DefaultMutableTreeNode padre = (DefaultMutableTreeNode) nodo.getParent();
        if (padre != null) {
            DefaultMutableTreeNode raiz = (DefaultMutableTreeNode) arbol.getModel().getRoot();
            if (padre == raiz) {
                String nombreArtista = nodo.getUserObject().toString();
                for (Artista artista : artistas) {
                    if (artista.getNombre().equals(nombreArtista)) {
                        return artista.getCarpeta();
                    }
                }
            }
            return obtenerCarpetaArtista(padre);
        }
        return null;
    }

    private void mostrarFoto(DefaultMutableTreeNode nodo) {
        String carpetaArtista = obtenerCarpetaArtista(nodo);
        if (carpetaArtista == null) {
            lblFoto.setIcon(null);
            lblFoto.setText("Sin foto disponible");
            return;
        }

        try {
            String rutaFoto = "src/artistas/" + carpetaArtista + "/";
            File dirArtista = new File(rutaFoto);

            if (dirArtista.exists() && dirArtista.isDirectory()) {
                File[] archivos = dirArtista.listFiles((dir, name) ->
                    name.toLowerCase().endsWith(".jpeg") ||
                    name.toLowerCase().endsWith(".jpg") ||
                    name.toLowerCase().endsWith(".png")
                );

                if (archivos != null && archivos.length > 0) {
                    File fotoArchivo = archivos[0];
                    ImageIcon iconoOriginal = new ImageIcon(fotoArchivo.getAbsolutePath());
                    Image imagenEscalada = iconoOriginal.getImage().getScaledInstance(
                        300, 300, Image.SCALE_SMOOTH
                    );
                    lblFoto.setIcon(new ImageIcon(imagenEscalada));
                    lblFoto.setText("");
                    return;
                }
            }

            lblFoto.setIcon(null);
            lblFoto.setText("Sin foto disponible");
        } catch (Exception e) {
            lblFoto.setIcon(null);
            lblFoto.setText("Sin foto disponible");
        }
    }

    private void mostrarInfoCancion(DefaultMutableTreeNode nodo) {
        if (!nodo.isLeaf()) {
            lblInfo.setText("<html><h2>Seleccione una cancion</h2></html>");
            return;
        }

        String tituloCancion = nodo.getUserObject().toString();

        for (Artista artista : artistas) {
            if (artista.getCanciones() != null) {
                for (Cancion cancion : artista.getCanciones()) {
                    if (cancion.getTitulo().equalsIgnoreCase(tituloCancion)) {
                        String info = String.format(
                            "<html><h2>%s</h2><p><b>Artista:</b> %s</p><p><b>Duracion:</b> %s</p><p><b>Genero:</b> %s</p></html>",
                            cancion.getTitulo(),
                            artista.getNombre(),
                            cancion.getDuracion(),
                            cancion.getGenero()
                        );
                        lblInfo.setText(info);
                        return;
                    }
                }
            }
        }
        lblInfo.setText("");
    }

    private void reproducirCancion() {
        DefaultMutableTreeNode nodo = (DefaultMutableTreeNode) arbol.getLastSelectedPathComponent();
        if (nodo == null || !nodo.isLeaf()) return;

        String tituloCancion = nodo.getUserObject().toString();
        String carpetaArtista = obtenerCarpetaArtista(nodo);

        if (carpetaArtista == null) {
            JOptionPane.showMessageDialog(this, "No se encontro el artista");
            return;
        }

        // Busca primero .mp3, si no existe busca .mpeg
        String rutaCancion = "src/artistas/" + carpetaArtista + "/" + tituloCancion + ".mp3";
        File archivoCancion = new File(rutaCancion);

        if (!archivoCancion.exists()) {
            rutaCancion = "src/artistas/" + carpetaArtista + "/" + tituloCancion + ".mpeg";
            archivoCancion = new File(rutaCancion);
        }

        if (!archivoCancion.exists()) {
            String mensaje = "No se encontro el archivo:\n"
                + "src/artistas/" + carpetaArtista + "/" + tituloCancion + ".mp3\n"
                + "src/artistas/" + carpetaArtista + "/" + tituloCancion + ".mpeg";
            JOptionPane.showMessageDialog(this, mensaje, "Archivo no encontrado", JOptionPane.WARNING_MESSAGE);
            return;
        }

        ReproductorAudio.reproducir(rutaCancion);
    }
}