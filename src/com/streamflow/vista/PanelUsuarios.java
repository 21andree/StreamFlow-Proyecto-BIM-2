package com.streamflow.vista;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.util.List;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.SwingUtilities;
import javax.swing.table.DefaultTableModel;

import com.streamflow.controlador.UsuarioController;
import com.streamflow.dao.DAOException;
import com.streamflow.modelo.Calidad;
import com.streamflow.modelo.Usuario;

/**
 * Pestaña "👤 Usuarios": tabla con el costo mensual calculado en vivo,
 * alta de usuarios, edición, borrado, cambio de plan y acceso a favoritos.
 */
public class PanelUsuarios extends JPanel {

    private final UsuarioController controller;

    private final DefaultTableModel modelo = new DefaultTableModel(
            new String[] {"ID", "Nombre", "Email", "Plan", "Costo mensual"}, 0) {
        @Override
        public boolean isCellEditable(int fila, int columna) {
            return false;
        }
    };
    private final JTable tabla = new JTable(modelo);

    private final JTextField campoNombre = new JTextField();
    private final JTextField campoEmail = new JTextField();
    private final JComboBox<Calidad> comboPlan = new JComboBox<>(Calidad.values());

    private List<Usuario> usuariosEnTabla;

    public PanelUsuarios(UsuarioController controller) {
        this.controller = controller;
        setLayout(new BorderLayout(10, 10));
        add(construirZonaTabla(), BorderLayout.CENTER);
        add(construirZonaFormulario(), BorderLayout.EAST);
        refrescar();
    }

    private JPanel construirZonaTabla() {
        JPanel panel = new JPanel(new BorderLayout(6, 6));
        panel.add(new JScrollPane(tabla), BorderLayout.CENTER);

        JPanel botones = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JButton btnEditar = new JButton("Editar");
        JButton btnEliminar = new JButton("Eliminar");
        JButton btnCambiarPlan = new JButton("Cambiar plan");
        JButton btnFavoritos = new JButton("⭐ Favoritos");
        botones.add(btnEditar);
        botones.add(btnEliminar);
        botones.add(btnCambiarPlan);
        botones.add(btnFavoritos);
        panel.add(botones, BorderLayout.SOUTH);

        btnEditar.addActionListener(e -> editar());
        btnEliminar.addActionListener(e -> eliminar());
        btnCambiarPlan.addActionListener(e -> cambiarPlan());
        btnFavoritos.addActionListener(e -> abrirFavoritos());
        return panel;
    }

    private JPanel construirZonaFormulario() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBorder(BorderFactory.createTitledBorder("Agregar usuario"));

        JPanel campos = new JPanel(new GridLayout(0, 2, 8, 8));
        campos.add(new JLabel("Nombre:"));
        campos.add(campoNombre);
        campos.add(new JLabel("Email:"));
        campos.add(campoEmail);
        campos.add(new JLabel("Plan:"));
        campos.add(comboPlan);
        panel.add(campos, BorderLayout.CENTER);

        JButton btnAgregar = new JButton("➕ Agregar usuario");
        btnAgregar.addActionListener(e -> agregar());
        panel.add(btnAgregar, BorderLayout.SOUTH);
        return panel;
    }

    // ===================================================================
    //  ACCIONES
    // ===================================================================

    /** Recarga la tabla, recalculando el costo de cada usuario en vivo. */
    public final void refrescar() {
        usuariosEnTabla = controller.listarUsuarios();
        modelo.setRowCount(0);
        for (Usuario u : usuariosEnTabla) {
            double costo = controller.calcularCosto(u); // calculado, NO leído de la BD
            modelo.addRow(new Object[] {
                    u.getId(), u.getNombre(), u.getEmail(),
                    u.getPlan().getEtiqueta(), String.format("$%.2f", costo)
            });
        }
    }

    private void agregar() {
        String nombre = campoNombre.getText().trim();
        String email = campoEmail.getText().trim();
        if (nombre.isEmpty() || email.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Nombre y email son obligatorios.");
            return;
        }
        try {
            controller.agregar(nombre, email, (Calidad) comboPlan.getSelectedItem());
            campoNombre.setText("");
            campoEmail.setText("");
            refrescar();
        } catch (DAOException ex) {
            // Suele ocurrir si el email ya existe (es UNIQUE en la BD).
            JOptionPane.showMessageDialog(this,
                    "No se pudo agregar. ¿El email ya está registrado?",
                    "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void editar() {
        Usuario u = seleccionado();
        if (u == null) {
            return;
        }
        JTextField nombre = new JTextField(u.getNombre());
        JTextField email = new JTextField(u.getEmail());
        JPanel form = new JPanel(new GridLayout(0, 2, 8, 8));
        form.add(new JLabel("Nombre:"));
        form.add(nombre);
        form.add(new JLabel("Email:"));
        form.add(email);

        int opcion = JOptionPane.showConfirmDialog(this, form, "Editar usuario",
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
        if (opcion == JOptionPane.OK_OPTION) {
            u.setNombre(nombre.getText().trim());
            u.setEmail(email.getText().trim());
            try {
                controller.actualizar(u);
                refrescar();
            } catch (DAOException ex) {
                JOptionPane.showMessageDialog(this, "No se pudo actualizar (¿email repetido?).",
                        "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void eliminar() {
        Usuario u = seleccionado();
        if (u == null) {
            return;
        }
        int confirmar = JOptionPane.showConfirmDialog(this,
                "¿Eliminar a \"" + u.getNombre() + "\"? (se borrarán también sus favoritos)",
                "Confirmar", JOptionPane.YES_NO_OPTION);
        if (confirmar == JOptionPane.YES_OPTION) {
            controller.eliminar(u.getId());
            refrescar();
        }
    }

    private void cambiarPlan() {
        Usuario u = seleccionado();
        if (u == null) {
            return;
        }
        Calidad nuevo = (Calidad) JOptionPane.showInputDialog(this,
                "Nuevo plan para " + u.getNombre() + ":", "Cambiar plan",
                JOptionPane.QUESTION_MESSAGE, null, Calidad.values(), u.getPlan());
        if (nuevo != null) {
            controller.cambiarPlan(u, nuevo);
            refrescar(); // la columna de costo se actualiza sola
        }
    }

    private void abrirFavoritos() {
        Usuario u = seleccionado();
        if (u == null) {
            return;
        }
        java.awt.Window ventana = SwingUtilities.getWindowAncestor(this);
        new DialogoFavoritos(ventana, controller, u).setVisible(true);
    }

    private Usuario seleccionado() {
        int fila = tabla.getSelectedRow();
        if (fila < 0) {
            JOptionPane.showMessageDialog(this, "Selecciona primero un usuario de la tabla.");
            return null;
        }
        return usuariosEnTabla.get(fila);
    }
}
