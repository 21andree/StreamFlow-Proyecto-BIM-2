package com.streamflow.vista;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.util.List;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.DefaultTableModel;

import com.streamflow.controlador.ContenidoController;
import com.streamflow.modelo.Contenido;

/**
 * Pestaña "🎬 Contenidos": catálogo completo con alta, edición, borrado,
 * vista previa (polimorfismo) y buscador con autocompletado por título.
 */
public class PanelContenidos extends JPanel {

    private final ContenidoController controller;

    private final DefaultTableModel modelo = new DefaultTableModel(
            new String[] {"ID", "Tipo", "Título", "Género", "Año", "Duración"}, 0) {
        @Override
        public boolean isCellEditable(int fila, int columna) {
            return false; // la tabla es solo de lectura
        }
    };
    private final JTable tabla = new JTable(modelo);
    private final JTextField campoBuscar = new JTextField();
    private final FormularioContenido formulario = new FormularioContenido();

    /** Contenidos mostrados actualmente (misma posición que las filas de la tabla). */
    private List<Contenido> contenidosEnTabla;

    public PanelContenidos(ContenidoController controller) {
        this.controller = controller;
        setLayout(new BorderLayout(10, 10));

        add(construirZonaBusquedaYTabla(), BorderLayout.CENTER);
        add(construirZonaFormulario(), BorderLayout.EAST);

        refrescar();
    }

    // ===================================================================
    //  CONSTRUCCIÓN DE LA INTERFAZ
    // ===================================================================

    private JPanel construirZonaBusquedaYTabla() {
        JPanel panel = new JPanel(new BorderLayout(6, 6));

        JPanel arriba = new JPanel(new BorderLayout(6, 6));
        arriba.add(new JLabel("🔎 Buscar por título:"), BorderLayout.WEST);
        arriba.add(campoBuscar, BorderLayout.CENTER);
        panel.add(arriba, BorderLayout.NORTH);

        panel.add(new JScrollPane(tabla), BorderLayout.CENTER);

        JPanel botones = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JButton btnPreview = new JButton("▶ Vista previa");
        JButton btnEditar = new JButton("Editar");
        JButton btnEliminar = new JButton("Eliminar");
        botones.add(btnPreview);
        botones.add(btnEditar);
        botones.add(btnEliminar);
        panel.add(botones, BorderLayout.SOUTH);

        // Buscador con autocompletado: filtra en tiempo real mientras se escribe.
        campoBuscar.getDocument().addDocumentListener(new DocumentListener() {
            @Override public void insertUpdate(DocumentEvent e) { filtrar(); }
            @Override public void removeUpdate(DocumentEvent e) { filtrar(); }
            @Override public void changedUpdate(DocumentEvent e) { filtrar(); }
        });

        btnPreview.addActionListener(e -> vistaPrevia());
        btnEditar.addActionListener(e -> editarSeleccionado());
        btnEliminar.addActionListener(e -> eliminarSeleccionado());

        return panel;
    }

    private JPanel construirZonaFormulario() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBorder(BorderFactory.createTitledBorder("Agregar contenido"));
        panel.add(formulario, BorderLayout.CENTER);

        JButton btnAgregar = new JButton("➕ Agregar al catálogo");
        btnAgregar.addActionListener(e -> agregar());
        panel.add(btnAgregar, BorderLayout.SOUTH);

        return panel;
    }

    // ===================================================================
    //  ACCIONES
    // ===================================================================

    /** Recarga la tabla con todo el catálogo. */
    public final void refrescar() {
        mostrar(controller.listarContenidos());
    }

    /** Filtra la tabla según el texto del buscador (autocompletado). */
    private void filtrar() {
        String texto = campoBuscar.getText().trim();
        if (texto.isEmpty()) {
            refrescar();
        } else {
            mostrar(controller.buscarPorTitulo(texto));
        }
    }

    private void mostrar(List<Contenido> contenidos) {
        this.contenidosEnTabla = contenidos;
        modelo.setRowCount(0);
        for (Contenido c : contenidos) {
            modelo.addRow(new Object[] {
                    c.getId(), c.getTipo(), c.getTitulo(),
                    c.getGenero().getEtiqueta(), c.getAnioPublicacion(),
                    c.getDuracionMinutos() + " min"
            });
        }
    }

    private void agregar() {
        try {
            Contenido nuevo = formulario.construir(0);
            controller.guardar(nuevo);
            formulario.limpiar();
            campoBuscar.setText("");
            refrescar();
            JOptionPane.showMessageDialog(this, "Contenido agregado correctamente.");
        } catch (IllegalArgumentException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(),
                    "Datos incompletos", JOptionPane.WARNING_MESSAGE);
        }
    }

    private void vistaPrevia() {
        Contenido c = seleccionado();
        if (c == null) {
            return;
        }
        // Aquí se ve el polimorfismo: cada tipo devuelve su propio texto.
        JOptionPane.showMessageDialog(this, c.reproducir(),
                "Vista previa", JOptionPane.INFORMATION_MESSAGE);
    }

    private void editarSeleccionado() {
        Contenido c = seleccionado();
        if (c == null) {
            return;
        }
        FormularioContenido form = new FormularioContenido();
        form.cargar(c);
        form.bloquearTipo(true); // no se cambia el tipo al editar

        int opcion = JOptionPane.showConfirmDialog(this, form,
                "Editar contenido (ID " + c.getId() + ")",
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
        if (opcion == JOptionPane.OK_OPTION) {
            try {
                controller.actualizar(form.construir(c.getId()));
                refrescar();
            } catch (IllegalArgumentException ex) {
                JOptionPane.showMessageDialog(this, ex.getMessage(),
                        "Datos incompletos", JOptionPane.WARNING_MESSAGE);
            }
        }
    }

    private void eliminarSeleccionado() {
        Contenido c = seleccionado();
        if (c == null) {
            return;
        }
        int confirmar = JOptionPane.showConfirmDialog(this,
                "¿Eliminar \"" + c.getTitulo() + "\"?", "Confirmar",
                JOptionPane.YES_NO_OPTION);
        if (confirmar == JOptionPane.YES_OPTION) {
            controller.eliminar(c.getId());
            refrescar();
        }
    }

    /** Devuelve el contenido de la fila seleccionada, o null avisando al usuario. */
    private Contenido seleccionado() {
        int fila = tabla.getSelectedRow();
        if (fila < 0) {
            JOptionPane.showMessageDialog(this, "Selecciona primero una fila de la tabla.");
            return null;
        }
        return contenidosEnTabla.get(fila);
    }
}
