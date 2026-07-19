package com.streamflow.modelo;

import java.util.List;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Pruebas de POLIMORFISMO y del Principio de Sustitución de Liskov (LSP).
 *
 * <p>Se guarda una Película, una Serie y un Documental en una misma
 * {@code List<Contenido>} (referencia del tipo base) y se comprueba que, al
 * recorrer la lista, cada objeto responde con SU comportamiento específico
 * sin que el código tenga que preguntar de qué tipo es.</p>
 */
public class PolimorfismoTest {

    /** Arma una lista mixta usando la referencia del tipo base Contenido. */
    private List<Contenido> catalogoMixto() {
        return List.of(
                new Pelicula(1, "Inception", Genero.CIENCIA_FICCION, 2010, 148,
                        "Un ladrón roba secretos del subconsciente.", "Christopher Nolan"),
                new Serie(2, "Dark", Genero.DRAMA, 2017, 60, "Viajes en el tiempo.",
                        3, 26),
                new Documental(3, "Cosmos", Genero.DOCUMENTAL_NATURALEZA, 1980, 60,
                        "El universo explicado.", "astronomía", "Carl Sagan")
        );
    }

    /** reproducir() es polimórfico: cada subclase devuelve su propio texto. */
    @Test
    public void reproducirEsPolimorfico() {
        List<Contenido> catalogo = catalogoMixto();

        // Recorremos con la referencia base: no hay if/switch por tipo.
        assertTrue(catalogo.get(0).reproducir().startsWith("▶ Reproduciendo película:"));
        assertTrue(catalogo.get(1).reproducir().startsWith("▶ Reproduciendo serie:"));
        assertTrue(catalogo.get(2).reproducir().startsWith("▶ Reproduciendo documental:"));

        // Verificación del contenido exacto de un caso.
        assertEquals("▶ Reproduciendo película: Inception (2010) — 148 min",
                catalogo.get(0).reproducir());
    }

    /** obtenerDetalles() es polimórfico: cada subclase describe sus atributos propios. */
    @Test
    public void obtenerDetallesEsPolimorfico() {
        List<Contenido> catalogo = catalogoMixto();

        assertTrue(catalogo.get(0).obtenerDetalles().contains("Director: Christopher Nolan"));
        assertTrue(catalogo.get(1).obtenerDetalles().contains("Episodios: 26"));
        assertTrue(catalogo.get(2).obtenerDetalles().contains("Narrador: Carl Sagan"));
    }

    /** getTipo() identifica cada subclase para la persistencia sin usar switch. */
    @Test
    public void tipoPolimorficoParaPersistencia() {
        List<Contenido> catalogo = catalogoMixto();

        assertEquals("PELICULA", catalogo.get(0).getTipo());
        assertEquals("SERIE", catalogo.get(1).getTipo());
        assertEquals("DOCUMENTAL", catalogo.get(2).getTipo());
    }
}
