package es.aula.sakila.datos;

import es.aula.sakila.datos.Datos.Cambios;
import java.math.BigDecimal;

public class Validacion {

    public static void comprobar(Cambios c) {
        if (c == null) {
            throw new IllegalArgumentException("No se han recibido datos para guardar.");
        }
        if (c.getPeliculaId() <= 0) {
            throw new IllegalArgumentException("El identificador de la película no es válido.");
        }
        BigDecimal tarifa = c.getTarifa();
        if (tarifa == null
                || tarifa.compareTo(BigDecimal.ZERO) < 0
                || tarifa.compareTo(new BigDecimal("99.99")) > 0
                || tarifa.scale() > 2) {
            throw new IllegalArgumentException("La tarifa debe estar entre 0 y 99,99 con un máximo de 2 decimales.");
        }
        if (c.getDias() < 1 || c.getDias() > 30) {
            throw new IllegalArgumentException("La duración debe estar entre 1 y 30 días.");
        }
    }
}