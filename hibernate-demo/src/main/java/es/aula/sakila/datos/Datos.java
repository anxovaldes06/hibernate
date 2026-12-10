package es.aula.sakila.datos;

import java.math.BigDecimal;
import java.util.List;
import java.util.Objects;

public class Datos {

    public static final class Opcion {
        private final int id;
        private final String nombre;

        public Opcion(int id, String nombre) {
            this.id = id;
            this.nombre = nombre;
        }

        public int getId() { return id; }
        public String getNombre() { return nombre; }

        @Override
        public String toString() { return nombre; }

        @Override
        public boolean equals(Object o) {
            if (this == o) return true;
            if (!(o instanceof Opcion)) return false;
            Opcion opcion = (Opcion) o;
            return id == opcion.id;
        }

        @Override
        public int hashCode() { return Objects.hash(id); }
    }

    public static final class Fila {
        private final int id;
        private final String titulo;
        private final String idioma;
        private final BigDecimal tarifa;

        public Fila(int id, String titulo, String idioma, BigDecimal tarifa) {
            this.id = id;
            this.titulo = titulo;
            this.idioma = idioma;
            this.tarifa = tarifa;
        }

        public int getId() { return id; }
        public String getTitulo() { return titulo; }
        public String getIdioma() { return idioma; }
        public BigDecimal getTarifa() { return tarifa; }
    }

    public static final class Detalle {
        private final int id;
        private final String titulo;
        private final String idioma;
        private final BigDecimal tarifa;
        private final int dias;
        private final List<Opcion> categorias;

        public Detalle(int id, String titulo, String idioma, BigDecimal tarifa, int dias, List<Opcion> categorias) {
            this.id = id;
            this.titulo = titulo;
            this.idioma = idioma;
            this.tarifa = tarifa;
            this.dias = dias;
            this.categorias = categorias;
        }

        public int getId() { return id; }
        public String getTitulo() { return titulo; }
        public String getIdioma() { return idioma; }
        public BigDecimal getTarifa() { return tarifa; }
        public int getDias() { return dias; }
        public List<Opcion> getCategorias() { return categorias; }
    }

    public static final class Cambios {
        private final int peliculaId;
        private final BigDecimal tarifa;
        private final int dias;
        private final Integer categoriaId;

        public Cambios(int peliculaId, BigDecimal tarifa, int dias, Integer categoriaId) {
            this.peliculaId = peliculaId;
            this.tarifa = tarifa;
            this.dias = dias;
            this.categoriaId = categoriaId;
        }

        public int getPeliculaId() { return peliculaId; }
        public BigDecimal getTarifa() { return tarifa; }
        public int getDias() { return dias; }
        public Integer getCategoriaId() { return categoriaId; }
    }
}