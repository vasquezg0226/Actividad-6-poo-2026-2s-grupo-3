import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.SwingUtilities;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.StandardOpenOption;
import java.util.ArrayList;
import java.util.List;

/**
 * Actividad 6 - POO: Agenda de contactos con interfaz gráfica (Swing)
 * y archivo de texto (CRUD).
 *
 * Todo el programa está en este único archivo (Main.java) para evitar
 * problemas de configuración del proyecto: contiene las clases
 * Contacto, GestorArchivo, VentanaContactos y Main.
 */
public class Main {

    public static void main(String[] args) {
        SwingUtilities.invokeLater(new Runnable() {
            @Override
            public void run() {
                GestorArchivo gestor = new GestorArchivo("contactos.txt");
                new VentanaContactos(gestor).setVisible(true);
            }
        });
    }
}

/**
 * Entidad que representa un contacto (nombre y teléfono).
 * En el archivo de texto se guarda como una línea: nombre;telefono
 */
class Contacto {

    public static final String SEPARADOR = ";";

    private String nombre;
    private String telefono;

    public Contacto(String nombre, String telefono) {
        this.nombre = nombre.trim();
        this.telefono = telefono.trim();
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre.trim();
    }

    public String getTelefono() {
        return telefono;
    }

    public void setTelefono(String telefono) {
        this.telefono = telefono.trim();
    }

    /** Convierte el contacto a una línea de texto para el archivo. */
    public String aLinea() {
        return nombre + SEPARADOR + telefono;
    }

    /** Crea un contacto desde una línea del archivo; devuelve null si la línea es inválida. */
    public static Contacto deLinea(String linea) {
        if (linea == null || linea.trim().isEmpty()) {
            return null;
        }
        String[] partes = linea.split(SEPARADOR, 2);
        if (partes.length != 2) {
            return null;
        }
        return new Contacto(partes[0], partes[1]);
    }

    @Override
    public String toString() {
        return nombre + " - " + telefono;
    }
}

/**
 * Se encarga de toda la lectura y escritura del archivo de texto (CRUD).
 * Cada contacto ocupa una línea con el formato: nombre;telefono
 */
class GestorArchivo {

    private final File archivo;

    public GestorArchivo(String ruta) {
        this.archivo = new File(ruta);
    }

    public String getRuta() {
        return archivo.getAbsolutePath();
    }

    // ---------- CREATE ----------
    /** Agrega un contacto al final del archivo. Falla si el nombre ya existe. */
    public void crear(Contacto contacto) throws IOException {
        if (buscar(contacto.getNombre()) != null) {
            throw new IllegalArgumentException(
                    "Ya existe un contacto llamado \"" + contacto.getNombre() + "\".");
        }
        BufferedWriter bw = Files.newBufferedWriter(archivo.toPath(), StandardCharsets.UTF_8,
                StandardOpenOption.CREATE, StandardOpenOption.APPEND);
        try {
            bw.write(contacto.aLinea());
            bw.newLine();
        } finally {
            bw.close();
        }
    }

    // ---------- READ ----------
    /** Lee todos los contactos del archivo. Si el archivo no existe devuelve una lista vacía. */
    public List<Contacto> leerTodos() throws IOException {
        List<Contacto> contactos = new ArrayList<Contacto>();
        if (!archivo.exists()) {
            return contactos;
        }
        BufferedReader br = Files.newBufferedReader(archivo.toPath(), StandardCharsets.UTF_8);
        try {
            String linea;
            while ((linea = br.readLine()) != null) {
                Contacto c = Contacto.deLinea(linea);
                if (c != null) {
                    contactos.add(c);
                }
            }
        } finally {
            br.close();
        }
        return contactos;
    }

    /** Busca un contacto por nombre (sin distinguir mayúsculas). Devuelve null si no existe. */
    public Contacto buscar(String nombre) throws IOException {
        for (Contacto c : leerTodos()) {
            if (c.getNombre().equalsIgnoreCase(nombre.trim())) {
                return c;
            }
        }
        return null;
    }

    // ---------- UPDATE ----------
    /** Cambia el teléfono del contacto con ese nombre. Devuelve false si no existe. */
    public boolean actualizar(String nombre, String nuevoTelefono) throws IOException {
        List<Contacto> contactos = leerTodos();
        boolean encontrado = false;
        for (Contacto c : contactos) {
            if (c.getNombre().equalsIgnoreCase(nombre.trim())) {
                c.setTelefono(nuevoTelefono);
                encontrado = true;
            }
        }
        if (encontrado) {
            reescribir(contactos);
        }
        return encontrado;
    }

    // ---------- DELETE ----------
    /** Elimina el contacto con ese nombre. Devuelve false si no existe. */
    public boolean eliminar(String nombre) throws IOException {
        List<Contacto> contactos = leerTodos();
        boolean eliminado = false;
        for (int i = contactos.size() - 1; i >= 0; i--) {
            if (contactos.get(i).getNombre().equalsIgnoreCase(nombre.trim())) {
                contactos.remove(i);
                eliminado = true;
            }
        }
        if (eliminado) {
            reescribir(contactos);
        }
        return eliminado;
    }

    /** Sobrescribe el archivo completo con la lista recibida. */
    private void reescribir(List<Contacto> contactos) throws IOException {
        BufferedWriter bw = Files.newBufferedWriter(archivo.toPath(), StandardCharsets.UTF_8,
                StandardOpenOption.CREATE, StandardOpenOption.TRUNCATE_EXISTING);
        try {
            for (Contacto c : contactos) {
                bw.write(c.aLinea());
                bw.newLine();
            }
        } finally {
            bw.close();
        }
    }
}

/**
 * Formulario (interfaz gráfica con Swing) con los botones Create, Read, Update y Delete.
 */
@SuppressWarnings("serial")
class VentanaContactos extends JFrame {

    private final GestorArchivo gestor;

    private final JTextField txtNombre = new JTextField(20);
    private final JTextField txtTelefono = new JTextField(20);
    private final JButton btnCreate = new JButton("Create");
    private final JButton btnRead = new JButton("Read");
    private final JButton btnUpdate = new JButton("Update");
    private final JButton btnDelete = new JButton("Delete");
    private final JLabel lblEstado = new JLabel("Listo.");

    private final DefaultTableModel modeloTabla;
    private final JTable tabla;

    public VentanaContactos(GestorArchivo gestor) {
        super("Agenda de contactos - CRUD con archivo de texto");
        this.gestor = gestor;

        this.modeloTabla = new DefaultTableModel(new String[]{"Nombre", "Teléfono"}, 0) {
            @Override
            public boolean isCellEditable(int fila, int columna) {
                return false;
            }
        };
        this.tabla = new JTable(modeloTabla);

        construirInterfaz();
        configurarEventos();
        leerContactos();
    }

    private void construirInterfaz() {
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(520, 440);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout(10, 10));

        // Formulario (arriba)
        JPanel panelForm = new JPanel(new GridLayout(2, 2, 8, 8));
        panelForm.setBorder(BorderFactory.createEmptyBorder(12, 12, 0, 12));
        panelForm.add(new JLabel("Nombre:"));
        panelForm.add(txtNombre);
        panelForm.add(new JLabel("Teléfono:"));
        panelForm.add(txtTelefono);

        // Botones
        JPanel panelBotones = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 5));
        panelBotones.add(btnCreate);
        panelBotones.add(btnRead);
        panelBotones.add(btnUpdate);
        panelBotones.add(btnDelete);

        JPanel norte = new JPanel(new BorderLayout());
        norte.add(panelForm, BorderLayout.NORTH);
        norte.add(panelBotones, BorderLayout.SOUTH);
        add(norte, BorderLayout.NORTH);

        // Tabla (centro)
        tabla.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        JScrollPane scroll = new JScrollPane(tabla);
        scroll.setBorder(BorderFactory.createEmptyBorder(0, 12, 0, 12));
        add(scroll, BorderLayout.CENTER);

        // Estado (abajo)
        lblEstado.setBorder(BorderFactory.createEmptyBorder(0, 12, 8, 12));
        add(lblEstado, BorderLayout.SOUTH);
    }

    private void configurarEventos() {
        btnCreate.addActionListener(e -> crearContacto());
        btnRead.addActionListener(e -> leerContactos());
        btnUpdate.addActionListener(e -> actualizarContacto());
        btnDelete.addActionListener(e -> eliminarContacto());

        // Al seleccionar una fila, se copian sus datos al formulario
        tabla.getSelectionModel().addListSelectionListener(e -> {
            int fila = tabla.getSelectedRow();
            if (!e.getValueIsAdjusting() && fila >= 0) {
                txtNombre.setText(modeloTabla.getValueAt(fila, 0).toString());
                txtTelefono.setText(modeloTabla.getValueAt(fila, 1).toString());
            }
        });
    }

    // ---------- CREATE ----------
    private void crearContacto() {
        if (!datosValidos(true)) {
            return;
        }
        try {
            gestor.crear(new Contacto(txtNombre.getText(), txtTelefono.getText()));
            leerContactos();
            limpiarFormulario();
            estado("Contacto creado correctamente.");
        } catch (IllegalArgumentException ex) {
            mostrarAdvertencia(ex.getMessage());
        } catch (IOException ex) {
            mostrarError(ex);
        }
    }

    // ---------- READ ----------
    private void leerContactos() {
        try {
            List<Contacto> contactos = gestor.leerTodos();
            modeloTabla.setRowCount(0);
            for (Contacto c : contactos) {
                modeloTabla.addRow(new Object[]{c.getNombre(), c.getTelefono()});
            }
            estado(contactos.size() + " contacto(s) leído(s) de " + gestor.getRuta());
        } catch (IOException ex) {
            mostrarError(ex);
        }
    }

    // ---------- UPDATE ----------
    private void actualizarContacto() {
        if (!datosValidos(true)) {
            return;
        }
        try {
            if (gestor.actualizar(txtNombre.getText(), txtTelefono.getText())) {
                leerContactos();
                limpiarFormulario();
                estado("Teléfono actualizado correctamente.");
            } else {
                mostrarAdvertencia("No existe un contacto llamado \"" + txtNombre.getText().trim() + "\".");
            }
        } catch (IOException ex) {
            mostrarError(ex);
        }
    }

    // ---------- DELETE ----------
    private void eliminarContacto() {
        if (!datosValidos(false)) {
            return;
        }
        int opcion = JOptionPane.showConfirmDialog(this,
                "¿Eliminar el contacto \"" + txtNombre.getText().trim() + "\"?",
                "Confirmar eliminación", JOptionPane.YES_NO_OPTION);
        if (opcion != JOptionPane.YES_OPTION) {
            return;
        }
        try {
            if (gestor.eliminar(txtNombre.getText())) {
                leerContactos();
                limpiarFormulario();
                estado("Contacto eliminado correctamente.");
            } else {
                mostrarAdvertencia("No existe un contacto llamado \"" + txtNombre.getText().trim() + "\".");
            }
        } catch (IOException ex) {
            mostrarError(ex);
        }
    }

    // ---------- Utilidades ----------
    /** Valida los campos. Si exigeTelefono es false solo se revisa el nombre. */
    private boolean datosValidos(boolean exigeTelefono) {
        String nombre = txtNombre.getText().trim();
        String telefono = txtTelefono.getText().trim();
        if (nombre.isEmpty()) {
            mostrarAdvertencia("El nombre no puede estar vacío.");
            return false;
        }
        if (nombre.contains(Contacto.SEPARADOR)) {
            mostrarAdvertencia("El nombre no puede contener el carácter \"" + Contacto.SEPARADOR + "\".");
            return false;
        }
        if (exigeTelefono && !telefono.matches("\\d{7,15}")) {
            mostrarAdvertencia("El teléfono debe tener solo números (entre 7 y 15 dígitos).");
            return false;
        }
        return true;
    }

    private void limpiarFormulario() {
        txtNombre.setText("");
        txtTelefono.setText("");
        tabla.clearSelection();
    }

    private void estado(String mensaje) {
        lblEstado.setText(mensaje);
    }

    private void mostrarAdvertencia(String mensaje) {
        JOptionPane.showMessageDialog(this, mensaje, "Aviso", JOptionPane.WARNING_MESSAGE);
    }

    private void mostrarError(IOException ex) {
        JOptionPane.showMessageDialog(this, "Error con el archivo: " + ex.getMessage(),
                "Error", JOptionPane.ERROR_MESSAGE);
    }
}
