package com.streamflow;

import javax.swing.JOptionPane;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;

import com.formdev.flatlaf.FlatLightLaf;

import com.streamflow.controlador.ContenidoController;
import com.streamflow.controlador.RecomendacionController;
import com.streamflow.controlador.UsuarioController;
import com.streamflow.dao.ConexionBD;
import com.streamflow.dao.ContenidoDAOSQLite;
import com.streamflow.dao.DatosEjemplo;
import com.streamflow.dao.FavoritoDAOSQLite;
import com.streamflow.dao.IContenidoDAO;
import com.streamflow.dao.IFavoritoDAO;
import com.streamflow.dao.IUsuarioDAO;
import com.streamflow.dao.UsuarioDAOSQLite;
import com.streamflow.servicio.RecomendacionService;
import com.streamflow.servicio.SuscripcionService;
import com.streamflow.vista.VentanaPrincipal;

/**
 * Punto de entrada de StreamFlow.
 *
 * <p>Es el "composition root": el único lugar donde se decide qué
 * implementaciones concretas se usan y se inyectan a las capas superiores.
 * Cambiar SQLite por otra base de datos solo tocaría este archivo.</p>
 */
public class Main {

    /** Archivo local de la base de datos (se crea solo si no existe). */
    private static final String ARCHIVO_BD = "streamflow.db";

    public static void main(String[] args) {
        // 1) Preparar la base de datos (crea tablas y siembra datos de ejemplo).
        ConexionBD conexion = ConexionBD.paraArchivo(ARCHIVO_BD);
        conexion.inicializarEsquema();

        IUsuarioDAO usuarioDAO = new UsuarioDAOSQLite(conexion);
        IContenidoDAO contenidoDAO = new ContenidoDAOSQLite(conexion);
        IFavoritoDAO favoritoDAO = new FavoritoDAOSQLite(conexion);

        new DatosEjemplo(usuarioDAO, contenidoDAO, favoritoDAO).sembrarSiVacio();

        // 2) Servicios (lógica de negocio) sobre los DAOs.
        SuscripcionService suscripcionService = new SuscripcionService(usuarioDAO);
        RecomendacionService recomendacionService =
                new RecomendacionService(favoritoDAO, contenidoDAO);

        // 3) Controladores (conectan la vista con servicios y DAOs).
        UsuarioController usuarioController = new UsuarioController(
                usuarioDAO, favoritoDAO, contenidoDAO, suscripcionService);
        ContenidoController contenidoController = new ContenidoController(contenidoDAO);
        RecomendacionController recomendacionController = new RecomendacionController(
                recomendacionService, usuarioDAO);

        // 4) Interfaz gráfica (siempre en el hilo de eventos de Swing).
        SwingUtilities.invokeLater(() -> {
            configurarApariencia();
            new VentanaPrincipal(usuarioController, contenidoController,
                    recomendacionController).setVisible(true);
        });
    }

    /**
     * Aplica el Look and Feel moderno FlatLaf. Si por algún motivo no está
     * disponible, cae en Nimbus, y si tampoco, en el aspecto por defecto.
     */
    private static void configurarApariencia() {
        try {
            UIManager.setLookAndFeel(new FlatLightLaf());
        } catch (Exception principal) {
            try {
                for (UIManager.LookAndFeelInfo info : UIManager.getInstalledLookAndFeels()) {
                    if ("Nimbus".equals(info.getName())) {
                        UIManager.setLookAndFeel(info.getClassName());
                        break;
                    }
                }
            } catch (Exception alternativo) {
                // Se queda con la apariencia por defecto; no es crítico.
                JOptionPane.showMessageDialog(null,
                        "No se pudo aplicar un tema visual; se usará el aspecto por defecto.");
            }
        }
    }
}
