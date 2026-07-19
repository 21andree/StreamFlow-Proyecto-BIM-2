package com.streamflow.vista;

import java.awt.CardLayout;
import java.awt.GridLayout;

import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTextField;
import javax.swing.border.EmptyBorder;

import com.streamflow.modelo.Contenido;
import com.streamflow.modelo.Documental;
import com.streamflow.modelo.Genero;
import com.streamflow.modelo.Pelicula;
import com.streamflow.modelo.Serie;

/**
 * Formulario reutilizable para crear o editar un contenido.
 *
 * <p>Muestra los campos comunes y, según el "Tipo" elegido, muestra u oculta
 * los campos específicos (director / temporadas y episodios / tema y narrador)
 * usando un {@link CardLayout}. Así, agregar un tipo nuevo mañana se reduce a
 * añadir una tarjeta más, sin reescribir el formulario (OCP en la vista).</p>
 */
public class FormularioContenido extends JPanel {

    private final JComboBox<String> comboTipo =
            new JComboBox<>(new String[] {"Película", "Serie", "Documental"});
    private final JComboBox<Genero> comboGenero = new JComboBox<>(Genero.values());

    private final JTextField campoTitulo = new JTextField();
    private final JTextField campoAnio = new JTextField();
    private final JTextField campoDuracion = new JTextField();
    private final JTextField campoSinopsis = new JTextField();

    // Campos específicos por tipo.
    private final JTextField campoDirector = new JTextField();
    private final JTextField campoTemporadas = new JTextField();
    private final JTextField campoEpisodios = new JTextField();
    private final JTextField campoTema = new JTextField();
    private final JTextField campoNarrador = new JTextField();

    private final CardLayout cardLayout = new CardLayout();
    private final JPanel panelEspecificos = new JPanel();

    public FormularioContenido() {
        setLayout(new GridLayout(0, 2, 8, 8));
        setBorder(new EmptyBorder(10, 10, 10, 10));

        // Campos comunes.
        agregarFila("Tipo:", comboTipo);
        agregarFila("Título:", campoTitulo);
        agregarFila("Género:", comboGenero);
        agregarFila("Año:", campoAnio);
        agregarFila("Duración (min):", campoDuracion);
        agregarFila("Sinopsis:", campoSinopsis);

        // Panel con las tarjetas de campos específicos.
        panelEspecificos.setLayout(cardLayout);
        panelEspecificos.add(fila("Director:", campoDirector), Pelicula.TIPO);
        panelEspecificos.add(filaDoble("Temporadas:", campoTemporadas,
                "Episodios:", campoEpisodios), Serie.TIPO);
        panelEspecificos.add(filaDoble("Tema:", campoTema,
                "Narrador:", campoNarrador), Documental.TIPO);

        add(new JLabel("Datos específicos:"));
        add(panelEspecificos);

        // Al cambiar el tipo, se muestra la tarjeta correspondiente.
        comboTipo.addActionListener(e -> mostrarTarjetaSegunTipo());
        mostrarTarjetaSegunTipo();
    }

    private void mostrarTarjetaSegunTipo() {
        cardLayout.show(panelEspecificos, tipoSeleccionado());
    }

    /** Devuelve la constante de tipo ("PELICULA"/"SERIE"/"DOCUMENTAL"). */
    private String tipoSeleccionado() {
        return switch (comboTipo.getSelectedIndex()) {
            case 1 -> Serie.TIPO;
            case 2 -> Documental.TIPO;
            default -> Pelicula.TIPO;
        };
    }

    /**
     * Construye el objeto Contenido a partir de los campos, validando entradas.
     *
     * @param id 0 para un contenido nuevo, o el id existente al editar.
     * @throws IllegalArgumentException si algún campo obligatorio está vacío o
     *         un número es inválido (el llamador muestra el mensaje al usuario).
     */
    public Contenido construir(int id) {
        String titulo = requerido(campoTitulo, "título");
        Genero genero = (Genero) comboGenero.getSelectedItem();
        int anio = entero(campoAnio, "año");
        int duracion = entero(campoDuracion, "duración");
        String sinopsis = campoSinopsis.getText().trim();

        return switch (tipoSeleccionado()) {
            case Serie.TIPO -> new Serie(id, titulo, genero, anio, duracion, sinopsis,
                    entero(campoTemporadas, "temporadas"), entero(campoEpisodios, "episodios"));
            case Documental.TIPO -> new Documental(id, titulo, genero, anio, duracion, sinopsis,
                    requerido(campoTema, "tema"), requerido(campoNarrador, "narrador"));
            default -> new Pelicula(id, titulo, genero, anio, duracion, sinopsis,
                    requerido(campoDirector, "director"));
        };
    }

    /** Rellena el formulario con los datos de un contenido (para editar). */
    public void cargar(Contenido c) {
        campoTitulo.setText(c.getTitulo());
        comboGenero.setSelectedItem(c.getGenero());
        campoAnio.setText(String.valueOf(c.getAnioPublicacion()));
        campoDuracion.setText(String.valueOf(c.getDuracionMinutos()));
        campoSinopsis.setText(c.getSinopsis());

        if (c instanceof Pelicula p) {
            comboTipo.setSelectedIndex(0);
            campoDirector.setText(p.getDirector());
        } else if (c instanceof Serie s) {
            comboTipo.setSelectedIndex(1);
            campoTemporadas.setText(String.valueOf(s.getNumeroTemporadas()));
            campoEpisodios.setText(String.valueOf(s.getNumeroEpisodios()));
        } else if (c instanceof Documental d) {
            comboTipo.setSelectedIndex(2);
            campoTema.setText(d.getTema());
            campoNarrador.setText(d.getNarrador());
        }
    }

    /** Bloquea el cambio de tipo (útil al editar, para no re-mapear columnas). */
    public void bloquearTipo(boolean bloqueado) {
        comboTipo.setEnabled(!bloqueado);
    }

    /** Deja todos los campos vacíos. */
    public void limpiar() {
        for (JTextField campo : new JTextField[] {campoTitulo, campoAnio, campoDuracion,
                campoSinopsis, campoDirector, campoTemporadas, campoEpisodios,
                campoTema, campoNarrador}) {
            campo.setText("");
        }
        comboTipo.setSelectedIndex(0);
        comboGenero.setSelectedIndex(0);
    }

    // ===================================================================
    //  APOYOS DE CONSTRUCCIÓN Y VALIDACIÓN
    // ===================================================================

    private void agregarFila(String etiqueta, java.awt.Component campo) {
        add(new JLabel(etiqueta));
        add(campo);
    }

    private JPanel fila(String etiqueta, JTextField campo) {
        JPanel p = new JPanel(new GridLayout(1, 2, 8, 8));
        p.add(new JLabel(etiqueta));
        p.add(campo);
        return p;
    }

    private JPanel filaDoble(String et1, JTextField c1, String et2, JTextField c2) {
        JPanel p = new JPanel(new GridLayout(2, 2, 8, 8));
        p.add(new JLabel(et1));
        p.add(c1);
        p.add(new JLabel(et2));
        p.add(c2);
        return p;
    }

    private String requerido(JTextField campo, String nombre) {
        String valor = campo.getText().trim();
        if (valor.isEmpty()) {
            throw new IllegalArgumentException("El campo '" + nombre + "' es obligatorio.");
        }
        return valor;
    }

    private int entero(JTextField campo, String nombre) {
        try {
            return Integer.parseInt(campo.getText().trim());
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("El campo '" + nombre + "' debe ser un número entero.");
        }
    }
}
