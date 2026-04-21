import javax.swing.*;
import javax.swing.filechooser.FileNameExtensionFilter;
import java.awt.*;
import java.awt.event.*;
import java.io.*;

public class BlockNotas extends JFrame {
    private JTextArea areaTexto;
    private JFileChooser selectorArchivos;
    private File archivoActual;
    private JLabel estadoLabel;

    public BlockNotas() {
        setTitle("Block de Notas");
        setSize(800, 600);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        // Crear área de texto
        areaTexto = new JTextArea();
        areaTexto.setFont(new Font("Monospaced", Font.PLAIN, 14));
        JScrollPane scrollPane = new JScrollPane(areaTexto);
        add(scrollPane, BorderLayout.CENTER);

        // Barra de estado
        estadoLabel = new JLabel("Listo");
        add(estadoLabel, BorderLayout.SOUTH);

        // Configurar selector de archivos
        selectorArchivos = new JFileChooser();
        FileNameExtensionFilter filtro = new FileNameExtensionFilter("Archivos de texto (*.txt)", "txt");
        selectorArchivos.setFileFilter(filtro);

        // Crear menú
        crearMenu();

        // Crear barra de herramientas
        crearBarraHerramientas();

        // Actualizar contador al escribir
        areaTexto.addKeyListener(new KeyAdapter() {
            @Override
            public void keyReleased(KeyEvent e) {
                actualizarContador();
            }
        });

        actualizarContador();
    }

    private void crearMenu() {
        JMenuBar barraMenu = new JMenuBar();

        // Menú Archivo
        JMenu menuArchivo = new JMenu("Archivo");

        JMenuItem itemNuevo = new JMenuItem("Nuevo");
        itemNuevo.addActionListener(e -> nuevoArchivo());
        menuArchivo.add(itemNuevo);

        JMenuItem itemAbrir = new JMenuItem("Abrir");
        itemAbrir.addActionListener(e -> abrirArchivo());
        menuArchivo.add(itemAbrir);

        JMenuItem itemGuardar = new JMenuItem("Guardar");
        itemGuardar.addActionListener(e -> guardarArchivo());
        menuArchivo.add(itemGuardar);

        JMenuItem itemGuardarComo = new JMenuItem("Guardar Como");
        itemGuardarComo.addActionListener(e -> guardarComo());
        menuArchivo.add(itemGuardarComo);

        menuArchivo.addSeparator();

        JMenuItem itemSalir = new JMenuItem("Salir");
        itemSalir.addActionListener(e -> System.exit(0));
        menuArchivo.add(itemSalir);

        // Menú Editar
        JMenu menuEditar = new JMenu("Editar");

        JMenuItem itemBuscarReemplazar = new JMenuItem("Buscar y Reemplazar");
        itemBuscarReemplazar.addActionListener(e -> buscarReemplazar());
        menuEditar.add(itemBuscarReemplazar);

        menuEditar.addSeparator();

        JMenuItem itemCortar = new JMenuItem("Cortar");
        itemCortar.addActionListener(e -> areaTexto.cut());
        menuEditar.add(itemCortar);

        JMenuItem itemCopiar = new JMenuItem("Copiar");
        itemCopiar.addActionListener(e -> areaTexto.copy());
        menuEditar.add(itemCopiar);

        JMenuItem itemPegar = new JMenuItem("Pegar");
        itemPegar.addActionListener(e -> areaTexto.paste());
        menuEditar.add(itemPegar);

        // Menú Formato
        JMenu menuFormato = new JMenu("Formato");

        JMenuItem itemFuente = new JMenuItem("Cambiar Fuente");
        itemFuente.addActionListener(e -> cambiarFuente());
        menuFormato.add(itemFuente);

        JMenu menuTamanio = new JMenu("Tamaño de Fuente");
        int[] tamanios = {10, 12, 14, 16, 18, 20, 24, 28, 32, 36};
        for (int tamanio : tamanios) {
            JMenuItem itemTamanio = new JMenuItem(tamanio + "px");
            itemTamanio.addActionListener(e -> cambiarTamanio(tamanio));
            menuTamanio.add(itemTamanio);
        }
        menuFormato.add(menuTamanio);

        // Menú Ver
        JMenu menuVer = new JMenu("Ver");

        JMenuItem itemContador = new JMenuItem("Mostrar Contador");
        itemContador.addActionListener(e -> mostrarContadorDialogo());
        menuVer.add(itemContador);

        barraMenu.add(menuArchivo);
        barraMenu.add(menuEditar);
        barraMenu.add(menuFormato);
        barraMenu.add(menuVer);

        setJMenuBar(barraMenu);
    }

    private void crearBarraHerramientas() {
        JToolBar barraHerramientas = new JToolBar();

        JButton btnNuevo = new JButton("Nuevo");
        btnNuevo.addActionListener(e -> nuevoArchivo());
        barraHerramientas.add(btnNuevo);

        JButton btnAbrir = new JButton("Abrir");
        btnAbrir.addActionListener(e -> abrirArchivo());
        barraHerramientas.add(btnAbrir);

        JButton btnGuardar = new JButton("Guardar");
        btnGuardar.addActionListener(e -> guardarArchivo());
        barraHerramientas.add(btnGuardar);

        barraHerramientas.addSeparator();

        JButton btnBuscar = new JButton("Buscar/Reemplazar");
        btnBuscar.addActionListener(e -> buscarReemplazar());
        barraHerramientas.add(btnBuscar);

        barraHerramientas.addSeparator();

        JButton btnContador = new JButton("Contador");
        btnContador.addActionListener(e -> mostrarContadorDialogo());
        barraHerramientas.add(btnContador);

        add(barraHerramientas, BorderLayout.NORTH);
    }

    private void nuevoArchivo() {
        if (confirmarGuardar()) {
            areaTexto.setText("");
            archivoActual = null;
            setTitle("Block de Notas - Nuevo archivo");
            actualizarContador();
        }
    }

    private void abrirArchivo() {
        if (confirmarGuardar()) {
            if (selectorArchivos.showOpenDialog(this) == JFileChooser.APPROVE_OPTION) {
                archivoActual = selectorArchivos.getSelectedFile();
                try (BufferedReader reader = new BufferedReader(new FileReader(archivoActual))) {
                    areaTexto.setText("");
                    String linea;
                    while ((linea = reader.readLine()) != null) {
                        areaTexto.append(linea + "\n");
                    }
                    setTitle("Block de Notas - " + archivoActual.getName());
                    actualizarContador();
                    estadoLabel.setText("Archivo abierto: " + archivoActual.getName());
                } catch (IOException e) {
                    JOptionPane.showMessageDialog(this, "Error al abrir el archivo: " + e.getMessage());
                }
            }
        }
    }

    private void guardarArchivo() {
        if (archivoActual == null) {
            guardarComo();
        } else {
            try (BufferedWriter writer = new BufferedWriter(new FileWriter(archivoActual))) {
                writer.write(areaTexto.getText());
                estadoLabel.setText("Archivo guardado: " + archivoActual.getName());
            } catch (IOException e) {
                JOptionPane.showMessageDialog(this, "Error al guardar el archivo: " + e.getMessage());
            }
        }
    }

    private void guardarComo() {
        if (selectorArchivos.showSaveDialog(this) == JFileChooser.APPROVE_OPTION) {
            archivoActual = selectorArchivos.getSelectedFile();
            if (!archivoActual.getName().endsWith(".txt")) {
                archivoActual = new File(archivoActual.getAbsolutePath() + ".txt");
            }
            guardarArchivo();
            setTitle("Block de Notas - " + archivoActual.getName());
        }
    }

    private boolean confirmarGuardar() {
        if (!areaTexto.getText().isEmpty()) {
            int respuesta = JOptionPane.showConfirmDialog(this,
                    "¿Deseas guardar los cambios antes de continuar?",
                    "Guardar cambios",
                    JOptionPane.YES_NO_CANCEL_OPTION);

            if (respuesta == JOptionPane.YES_OPTION) {
                guardarArchivo();
                return true;
            } else if (respuesta == JOptionPane.NO_OPTION) {
                return true;
            } else {
                return false;
            }
        }
        return true;
    }

    private void buscarReemplazar() {
        JDialog dialog = new JDialog(this, "Buscar y Reemplazar", true);
        dialog.setLayout(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);

        // Componentes
        JLabel lblBuscar = new JLabel("Buscar:");
        JTextField txtBuscar = new JTextField(20);
        JLabel lblReemplazar = new JLabel("Reemplazar con:");
        JTextField txtReemplazar = new JTextField(20);
        JCheckBox chkMayusculas = new JCheckBox("Coincidir mayúsculas/minúsculas");
        JButton btnBuscar = new JButton("Buscar Siguiente");
        JButton btnReemplazar = new JButton("Reemplazar");
        JButton btnReemplazarTodo = new JButton("Reemplazar Todo");
        JButton btnCerrar = new JButton("Cerrar");

        // Posicionar componentes
        gbc.gridx = 0; gbc.gridy = 0;
        dialog.add(lblBuscar, gbc);
        gbc.gridx = 1; gbc.gridy = 0;
        dialog.add(txtBuscar, gbc);

        gbc.gridx = 0; gbc.gridy = 1;
        dialog.add(lblReemplazar, gbc);
        gbc.gridx = 1; gbc.gridy = 1;
        dialog.add(txtReemplazar, gbc);

        gbc.gridx = 1; gbc.gridy = 2;
        dialog.add(chkMayusculas, gbc);

        JPanel panelBotones = new JPanel(new FlowLayout());
        panelBotones.add(btnBuscar);
        panelBotones.add(btnReemplazar);
        panelBotones.add(btnReemplazarTodo);
        panelBotones.add(btnCerrar);

        gbc.gridx = 0; gbc.gridy = 3;
        gbc.gridwidth = 2;
        dialog.add(panelBotones, gbc);

        // Acciones
        btnBuscar.addActionListener(e -> {
            String buscar = txtBuscar.getText();
            if (!buscar.isEmpty()) {
                String texto = areaTexto.getText();
                int posicion = -1;

                if (!chkMayusculas.isSelected()) {
                    posicion = texto.toLowerCase().indexOf(buscar.toLowerCase(),
                            areaTexto.getCaretPosition());
                } else {
                    posicion = texto.indexOf(buscar, areaTexto.getCaretPosition());
                }

                if (posicion >= 0) {
                    areaTexto.setCaretPosition(posicion);
                    areaTexto.select(posicion, posicion + buscar.length());
                    areaTexto.requestFocus();
                } else {
                    JOptionPane.showMessageDialog(dialog, "No se encontró más ocurrencias.");
                }
            }
        });

        btnReemplazar.addActionListener(e -> {
            String buscar = txtBuscar.getText();
            String reemplazar = txtReemplazar.getText();
            String seleccion = areaTexto.getSelectedText();

            if (seleccion != null && buscar.equals(seleccion)) {
                areaTexto.replaceSelection(reemplazar);
                actualizarContador();
            }
            btnBuscar.doClick();
        });

        btnReemplazarTodo.addActionListener(e -> {
            String buscar = txtBuscar.getText();
            String reemplazar = txtReemplazar.getText();
            String texto = areaTexto.getText();

            if (!buscar.isEmpty()) {
                String nuevoTexto;
                if (!chkMayusculas.isSelected()) {
                    nuevoTexto = texto.replaceAll("(?i)" + java.util.regex.Pattern.quote(buscar),
                            java.util.regex.Matcher.quoteReplacement(reemplazar));
                } else {
                    nuevoTexto = texto.replace(buscar, reemplazar);
                }
                areaTexto.setText(nuevoTexto);
                actualizarContador();
                JOptionPane.showMessageDialog(dialog, "Reemplazo completado.");
            }
        });

        btnCerrar.addActionListener(e -> dialog.dispose());

        dialog.pack();
        dialog.setLocationRelativeTo(this);
        dialog.setVisible(true);
    }

    private void actualizarContador() {
        String texto = areaTexto.getText();
        int caracteres = texto.length();
        int palabras = texto.trim().isEmpty() ? 0 : texto.trim().split("\\s+").length;
        estadoLabel.setText(String.format("Palabras: %d | Caracteres: %d", palabras, caracteres));
    }

    private void mostrarContadorDialogo() {
        String texto = areaTexto.getText();
        int caracteres = texto.length();
        int palabras = texto.trim().isEmpty() ? 0 : texto.trim().split("\\s+").length;
        int lineas = texto.split("\n").length;

        JOptionPane.showMessageDialog(this,
                String.format("Estadísticas del documento:\n\nPalabras: %d\nCaracteres: %d\nLíneas: %d",
                        palabras, caracteres, lineas),
                "Contador",
                JOptionPane.INFORMATION_MESSAGE);
    }

    private void cambiarFuente() {
        String[] fuentes = GraphicsEnvironment.getLocalGraphicsEnvironment()
                .getAvailableFontFamilyNames();

        String fuenteSeleccionada = (String) JOptionPane.showInputDialog(this,
                "Selecciona una fuente:",
                "Cambiar Fuente",
                JOptionPane.PLAIN_MESSAGE,
                null,
                fuentes,
                areaTexto.getFont().getFamily());

        if (fuenteSeleccionada != null) {
            Font nuevaFuente = new Font(fuenteSeleccionada,
                    areaTexto.getFont().getStyle(),
                    areaTexto.getFont().getSize());
            areaTexto.setFont(nuevaFuente);
        }
    }

    private void cambiarTamanio(int tamanio) {
        Font fuenteActual = areaTexto.getFont();
        Font nuevaFuente = new Font(fuenteActual.getFamily(),
                fuenteActual.getStyle(),
                tamanio);
        areaTexto.setFont(nuevaFuente);
        estadoLabel.setText("Tamaño de fuente cambiado a " + tamanio + "px");
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            try {
                UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
            } catch (Exception e) {
                e.printStackTrace();
            }
            new BlockNotas().setVisible(true);
        });
    }
}