package es.aula.sakila.datos;

import es.aula.sakila.datos.Datos.*;
import es.aula.sakila.modelo.Categoria;
import es.aula.sakila.modelo.Pelicula;
import jakarta.persistence.*;

import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

public class CatalogoHibernate implements Catalogo {

    private final EntityManagerFactory emf;

    public CatalogoHibernate() {
        this.emf = Persistence.createEntityManagerFactory("sakilaPU");
    }

    @Override
    public List<Opcion> listarCategorias() {
        EntityManager em = emf.createEntityManager();
        try {
            List<Categoria> categorias = em.createQuery(
                    "SELECT c FROM Categoria c ORDER BY c.nombre ASC, c.id ASC",
                    Categoria.class)
                    .getResultList();

            return categorias.stream()
                    .map(c -> new Opcion(c.getId(), c.getNombre()))
                    .collect(Collectors.toList());
        } finally {
            em.close();
        }
    }

    @Override
    public List<Fila> buscar(Integer categoriaId) {
        EntityManager em = emf.createEntityManager();
        try {
            List<Pelicula> peliculas;
            if (categoriaId == null) {
                peliculas = em.createQuery(
                        "SELECT DISTINCT p FROM Pelicula p " +
                        "LEFT JOIN FETCH p.idioma " +
                        "ORDER BY p.titulo ASC, p.id ASC",
                        Pelicula.class)
                        .getResultList();
            } else {
                peliculas = em.createQuery(
                        "SELECT DISTINCT p FROM Pelicula p " +
                        "LEFT JOIN FETCH p.idioma " +
                        "JOIN p.categorias c " +
                        "WHERE c.id = :catId " +
                        "ORDER BY p.titulo ASC, p.id ASC",
                        Pelicula.class)
                        .setParameter("catId", categoriaId)
                        .getResultList();
            }

            return peliculas.stream()
                    .map(p -> new Fila(
                            p.getId(),
                            p.getTitulo(),
                            p.getIdioma().getNombre(),
                            p.getTarifaAlquiler()))
                    .collect(Collectors.toList());
        } finally {
            em.close();
        }
    }

    @Override
    public Detalle cargar(int peliculaId) {
        EntityManager em = emf.createEntityManager();
        try {
            List<Pelicula> resultado = em.createQuery(
                    "SELECT p FROM Pelicula p " +
                    "LEFT JOIN FETCH p.idioma " +
                    "LEFT JOIN FETCH p.categorias " +
                    "WHERE p.id = :id",
                    Pelicula.class)
                    .setParameter("id", peliculaId)
                    .getResultList();

            if (resultado.isEmpty()) {
                throw new IllegalArgumentException("No existe ninguna película con ID: " + peliculaId);
            }

            Pelicula p = resultado.get(0);
            List<Opcion> categoriasOrdenadas = p.getCategorias().stream()
                    .sorted(Comparator.comparing(Categoria::getNombre)
                            .thenComparing(Categoria::getId))
                    .map(c -> new Opcion(c.getId(), c.getNombre()))
                    .collect(Collectors.toList());

            return new Detalle(
                    p.getId(),
                    p.getTitulo(),
                    p.getIdioma().getNombre(),
                    p.getTarifaAlquiler(),
                    p.getDuracionAlquiler(),
                    categoriasOrdenadas);
        } finally {
            em.close();
        }
    }

    @Override
    public void guardar(Cambios c) {
        Validacion.comprobar(c);

        EntityManager em = emf.createEntityManager();
        EntityTransaction tx = em.getTransaction();
        try {
            tx.begin();

            Pelicula p = em.find(Pelicula.class, c.getPeliculaId());
            if (p == null) {
                throw new IllegalArgumentException("La película con ID " + c.getPeliculaId() + " no existe.");
            }

            if (c.getCategoriaId() != null) {
                Categoria cat = em.find(Categoria.class, c.getCategoriaId());
                if (cat == null) {
                    throw new IllegalArgumentException("La categoría seleccionada no existe.");
                }
                boolean yaExiste = p.getCategorias().stream()
                        .anyMatch(existente -> existente.getId().equals(cat.getId()));
                if (yaExiste) {
                    throw new IllegalArgumentException("La película ya tiene asignada la categoría '" + cat.getNombre() + "'.");
                }
                p.getCategorias().add(cat);
            }

            p.setTarifaAlquiler(c.getTarifa());
            p.setDuracionAlquiler(c.getDias());

            tx.commit();
        } catch (Exception e) {
            if (tx.isActive()) {
                tx.rollback();
            }
            throw e;
        } finally {
            em.close();
        }
    }

    @Override
    public void close() {
        if (emf != null && emf.isOpen()) {
            emf.close();
        }
    }
}