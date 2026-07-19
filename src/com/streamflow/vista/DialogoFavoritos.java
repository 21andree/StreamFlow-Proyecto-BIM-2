package com.streamflow.vista;

import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.GridLayout;
import java.util.List;

import javax.swing.BorderFactory;
import javax.swing.DefaultListModel;
import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextField;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;

import com.streamflow.controlador.UsuarioController;
import com.streamflow.modelo.Contenido;
import com.streamflow.modelo.Usuario;

/**
 * Diálogo para gestionar los favoritos de un usuario.
 *
 * <p>Arriba: sus favoritos actuales (mostrados con {@code obtenerDetalles()},
 * polimórfico). Abajo: un buscador con autocompletado para encontrar contenido
 * por título y agregarlo como favorito.</p>
 */
public class DialogoFavoritos extends JDialog {

    private final UsuarioController controller;
    private final Usuario usuario;

    private final DefaultListModel<Contenido> modeloFavoritos = new DefaultListModel<>();
    private final JList<Contenido> listaFavoritos = new JList<>(modeloFavoritos);

    private final DefaultListModel<Contenido> modeloResultados = new DefaultListModel<>();
    private final JList<Contenido> listaResultados = new JList<>(modeloResultados);
    private final JTextField campoBuscar = new JTextField();

    public DialogoFavoritos(java.awt.Window padre, UsuarioController controller, Usuario usuario) {
        super(padre, "Favoritos de " + usuario.getNombre(), ModalityType.APPLICATION_MODAL);
        this.controller = controller;
        this.usuario = usuario;

        setLayout(new GridLayout(2, 1, 10, 10));
        add(construirZonaFavoritos());
        add(construirZonaBuscador());

        // Muestra los detalles polimórficos de cada contenido en ambas listas.
        listaFavoritos.setCellRenderer(new RenderizadorDetalles());
        listaResultados.setCellRenderer(new RenderizadorDetalles());

        refrescarFavoritos();
        setSize(560, 480);
        setLocationRelativeTo(padre);
    }

    private JPanel construirZonaFavoritos() {
        JPanel panel = new JPanel(new BorderLayout(6, 6));
        panel.setBorder(BorderFactory.createTitledBorder("Favoritos actuales"));
        panel.add(new JScrollPane(listaFavoritos), BorderLayout.CENTER);

        JButton btnQuitar = new JButton("➖ Quitar de favoritos");
        btnQuitar.addActionListener(e -> quitar());
        panel.add(btnQuitar, BorderLayout.SOUTH);
        return panel;
    }

    private JPanel construirZonaBuscador() {
        JPanel panel = new JPanel(new BorderLayout(6, 6));
        panel.setBorder(BorderFactory.createTitledBorder("Agregar favorito (busca por título)"));

        JPanel arriba = new JPanel(new BorderLayout(6, 6));
        arriba.add(new JLabel("🔎 Escribe:"), BorderLayout.WEST);
        arriba.add(campoBuscar, BorderLayout.CENTER);
        panel.add(arriba, BorderLayout.NORTH);

        panel.add(new JScrollPane(listaResultados), BorderLayout.CENTER);

        JButton btnAgregar = new JButton("➕ Agregar a favoritos");
        btnAgregar.addActionListener(e -> agregar());
        panel.add(btnAgregar, BorderLayout.SOUTH);

        // Autocompletado en tiempo real.
        campoBuscar.getDocument().addDocumentListener(new DocumentListener() {
            @Override public void insertUpdate(DocumentEvent e) { buscar(); }
            @Override public void removeUpdate(DocumentEvent e) { buscar(); }
            @Override public void changedUpdate(DocumentEvent e) { buscar(); }
        });
        buscar(); // carga inicial con todo el catálogo
        return panel;
    }

    // ===================================================================
    //  ACCIONES
    // ===================================================================

    private void refrescarFavoritos() {
        modeloFavoritos.clear();
        for (Contenido c : controller.listarFavoritos(usuario.getId())) {
            modeloFavoritos.addElement(c);
        }
    }

    private void buscar() {
        List<Contenido> resultados = controller.buscarContenidoPorTitulo(campoBuscar.getText().trim());
        modeloResultados.clear();
        for (Contenido c : resultados) {
            modeloResultados.addElement(c);
        }
    }

    private void agregar() {
        Contenido c = listaResultados.getSelectedValue();
        if (c == null) {
            JOptionPane.showMessageDialog(this, "Selecciona un contenido de la lista de abajo.");
            return;
        }
        controller.agregarFavorito(usuario.getId(), c.getId());
        refrescarFavoritos();
    }

    private void quitar() {
        Contenido c = listaFavoritos.getSelectedValue();
        if (c == null) {
            JOptionPane.showMessageDialog(this, "Selecciona un favorito de la lista de arriba.");
            return;
        }
        controller.quitarFavorito(usuario.getId(), c.getId());
        refrescarFavoritos();
    }

    /** Renderizador que muestra cada contenido con su descripción polimórfica. */
    private static class RenderizadorDetalles extends javax.swing.DefaultListCellRenderer {
        @Override
        public Component getListCellRendererComponent(JList<?> lista, Object valor,
                int indice, boolean seleccionado, boolean foco) {
            super.getListCellRendererComponent(lista, valor, indice, seleccionado, foco);
            if (valor instanceof Contenido c) {
                setText(c.obtenerDetalles()); // polimórfico
            }
            return this;
        }
    }
}
