package com.streamflow.vista;

import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.FlowLayout;
import java.awt.Font;
import java.util.List;
import java.util.stream.Collectors;

import javax.swing.DefaultListModel;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.border.EmptyBorder;

import com.streamflow.controlador.RecomendacionController;
import com.streamflow.modelo.Contenido;
import com.streamflow.modelo.Genero;
import com.streamflow.modelo.Usuario;

/**
 * Pestaña "⭐ Recomendaciones": elige un usuario y genera sugerencias basadas
 * en el género dominante de sus favoritos.
 */
public class PanelRecomendaciones extends JPanel {

    private final RecomendacionController controller;

    private final JComboBox<Usuario> comboUsuarios = new JComboBox<>();
    private final JLabel etiquetaGenero = new JLabel(" ");
    private final DefaultListModel<Contenido> modeloResultados = new DefaultListModel<>();
    private final JList<Contenido> listaResultados = new JList<>(modeloResultados);

    public PanelRecomendaciones(RecomendacionController controller) {
        this.controller = controller;
        setLayout(new BorderLayout(10, 10));
        setBorder(new EmptyBorder(10, 10, 10, 10));

        JPanel arriba = new JPanel(new FlowLayout(FlowLayout.LEFT));
        arriba.add(new JLabel("Usuario:"));
        arriba.add(comboUsuarios);
        JButton btnGenerar = new JButton("✨ Generar recomendaciones");
        arriba.add(btnGenerar);
        add(arriba, BorderLayout.NORTH);

        etiquetaGenero.setFont(etiquetaGenero.getFont().deriveFont(Font.BOLD, 14f));
        add(etiquetaGenero, BorderLayout.SOUTH);

        listaResultados.setCellRenderer(new RenderizadorDetalles());
        add(new JScrollPane(listaResultados), BorderLayout.CENTER);

        btnGenerar.addActionListener(e -> generar());
        recargarUsuarios();
    }

    /** Recarga el combo de usuarios (por si se agregaron nuevos en otra pestaña). */
    public final void recargarUsuarios() {
        Usuario seleccionado = (Usuario) comboUsuarios.getSelectedItem();
        comboUsuarios.removeAllItems();
        for (Usuario u : controller.listarUsuarios()) {
            comboUsuarios.addItem(u);
        }
        if (seleccionado != null) {
            // intenta mantener la selección previa por id
            for (int i = 0; i < comboUsuarios.getItemCount(); i++) {
                if (comboUsuarios.getItemAt(i).getId() == seleccionado.getId()) {
                    comboUsuarios.setSelectedIndex(i);
                    break;
                }
            }
        }
    }

    private void generar() {
        Usuario usuario = (Usuario) comboUsuarios.getSelectedItem();
        if (usuario == null) {
            JOptionPane.showMessageDialog(this, "No hay usuarios disponibles.");
            return;
        }

        List<Contenido> recomendados = controller.recomendarPara(usuario);
        modeloResultados.clear();
        for (Contenido c : recomendados) {
            modeloResultados.addElement(c);
        }

        List<Genero> dominantes = controller.generosDominantes(usuario);
        if (dominantes.isEmpty()) {
            etiquetaGenero.setText("Sin favoritos aún → mostrando los contenidos más recientes.");
        } else {
            String nombres = dominantes.stream()
                    .map(Genero::getEtiqueta)
                    .collect(Collectors.joining(", "));
            etiquetaGenero.setText("Basado en tu gusto por: " + nombres
                    + "  (" + recomendados.size() + " sugerencias)");
        }
    }

    /** Muestra cada contenido con su descripción polimórfica. */
    private static class RenderizadorDetalles extends javax.swing.DefaultListCellRenderer {
        @Override
        public Component getListCellRendererComponent(JList<?> lista, Object valor,
                int indice, boolean seleccionado, boolean foco) {
            super.getListCellRendererComponent(lista, valor, indice, seleccionado, foco);
            if (valor instanceof Contenido c) {
                setText(c.obtenerDetalles());
            }
            return this;
        }
    }
}
