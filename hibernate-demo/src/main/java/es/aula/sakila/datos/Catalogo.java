package es.aula.sakila.datos;

import es.aula.sakila.datos.Datos.*;
import java.util.List;

public interface Catalogo extends AutoCloseable {
    List<Opcion> listarCategorias();
    List<Fila> buscar(Integer categoriaId);
    Detalle cargar(int peliculaId);
    void guardar(Cambios cambios);

    @Override
    default void close() {}
}