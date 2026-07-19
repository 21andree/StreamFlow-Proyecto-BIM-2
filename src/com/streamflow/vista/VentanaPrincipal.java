package com.streamflow.vista;

import java.awt.BorderLayout;

import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JTabbedPane;
import javax.swing.SwingConstants;
import javax.swing.border.EmptyBorder;

import com.streamflow.controlador.ContenidoController;
import com.streamflow.controlador.RecomendacionController;
import com.streamflow.controlador.UsuarioController;

/**
 * Ventana principal: el "Panel de Administrador StreamFlow".
 *
 * <p>Un {@link JTabbedPane} con tres pestañas (Usuarios, Contenidos,
 * Recomendaciones). Al cambiar de pestaña se refrescan los datos, para que los
 * cambios hechos en una se reflejen en las otras.</p>
 */
public class VentanaPrincipal extends JFrame {

    private final PanelUsuarios panelUsuarios;
    private final PanelContenidos panelContenidos;
    private final PanelRecomendaciones panelRecomendaciones;

    public VentanaPrincipal(UsuarioController usuarioController,
                            ContenidoController contenidoController,
                            RecomendacionController recomendacionController) {
        super("StreamFlow — Panel de Administrador");

        this.panelUsuarios = new PanelUsuarios(usuarioController);
        this.panelContenidos = new PanelContenidos(contenidoController);
        this.panelRecomendaciones = new PanelRecomendaciones(recomendacionController);

        JLabel titulo = new JLabel("🎬  StreamFlow  —  Panel de Administrador", SwingConstants.CENTER);
        titulo.setFont(titulo.getFont().deriveFont(java.awt.Font.BOLD, 20f));
        titulo.setBorder(new EmptyBorder(12, 12, 12, 12));

        JTabbedPane pestanas = new JTabbedPane();
        pestanas.addTab("👤 Usuarios", panelUsuarios);
        pestanas.addTab("🎬 Contenidos", panelContenidos);
        pestanas.addTab("⭐ Recomendaciones", panelRecomendaciones);

        // Al entrar a una pestaña, refrescamos sus datos.
        pestanas.addChangeListener(e -> refrescarPestanaActiva(pestanas.getSelectedIndex()));

        add(titulo, BorderLayout.NORTH);
        add(pestanas, BorderLayout.CENTER);

        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(920, 600);
        setLocationRelativeTo(null); // centrar en pantalla
    }

    private void refrescarPestanaActiva(int indice) {
        switch (indice) {
            case 0 -> panelUsuarios.refrescar();
            case 1 -> panelContenidos.refrescar();
            case 2 -> panelRecomendaciones.recargarUsuarios();
            default -> { /* nada */ }
        }
    }
}
