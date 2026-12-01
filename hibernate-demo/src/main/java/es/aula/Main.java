package es.aula;

import java.math.BigDecimal;
import java.util.Comparator;

import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityManagerFactory;
import jakarta.persistence.Persistence;
import java.util.List;

public class Main {

        // aulaPU es el nombre de la unidad de persistencia,
        // sakila es el nombre de la base de datos o esquema
        public static void main(String[] args) {
                try (EntityManagerFactory emf = Persistence.createEntityManagerFactory("aulaPU");
                                EntityManager em = emf.createEntityManager()) {
                        Object nombreBD = em
                                        .createNativeQuery("SELECT DATABASE()")
                                        .getSingleResult();
                        System.out.println("Conexión correcta.");
                        System.out.println("Base de datos: " + nombreBD);

                        // Consulta películas EJ 2-3

                        List<Integer> idiomas = List.of(1, 2);

                        String consulta23 = "SELECT f FROM Film f "
                                        + "WHERE f.title LIKE 'B%' "
                                        + "AND f.rentalRate BETWEEN :min AND :max "
                                        + "AND f.languageId IN :idiomas "
                                        + "ORDER BY f.title ASC, f.filmId ASC";

                        for (int desplazamiento : List.of(0, 5)) {
                                System.out.println("--- Desplazamiento " + desplazamiento + " ---");
                                em.createQuery(consulta23, Film.class)
                                                .setParameter("min", new BigDecimal("0.99"))
                                                .setParameter("max", new BigDecimal("2.99"))
                                                .setParameter("idiomas", idiomas)
                                                .setFirstResult(desplazamiento)
                                                .setMaxResults(5)
                                                .getResultList()
                                                .forEach(p -> System.out.println(
                                                                p.getFilmId() + " | " + p.getTitle() + " | "
                                                                                + p.getRentalRate() + " | "
                                                                                + p.getLanguageId()));
                        }

                        // CONSULTA EJERCICIO 4

                        String consulta4 = "SELECT l.name, COUNT(f.film_id), MAX(f.rental_rate) "
                                        + "FROM film f "
                                        + "INNER JOIN language l ON f.language_id = l.language_id "
                                        + "GROUP BY l.language_id, l.name "
                                        + "HAVING COUNT(f.film_id) >= 2 "
                                        + "ORDER BY COUNT(f.film_id) DESC, l.name ASC";

                        @SuppressWarnings("unchecked")
                        List<Object[]> filas = em.createNativeQuery(consulta4).getResultList();

                        for (Object[] fila : filas) {
                                System.out.println(fila[0] + " | Total: " + fila[1] + " | Tarifa max: " + fila[2]);
                        }

                        // clave primaria compuesta de film_actor formada por actor_id y film_id
                        // Un actor puede actuar en muchas peliculas, pero no puede repetirse el mismo
                        // actor y pelicula
                        // relacion N:M , relacion muchos a muchos
                        // ordena actores por actor_id

                        List<Actor> actores = em
                                        .createQuery("from Actor a order by a.actorId", Actor.class)
                                        .getResultList();

                        System.out.println("=== LISTADO DE ACTORES ===");
                        for (Actor actor : actores) {
                                System.out.println(actor.getActorId() + " | " + actor.getFirstName() + " | "
                                                + actor.getLastName());
                        }
                        // devuelve número total de actores
                        System.out.println("\n\n\nTotal de actores: " + actores.size() + "\n\n\n");
                        System.out.println();

                        // selecciona el actor_id , que debe ser 1 , de la tabla film_actor y hace un
                        // join con tabla film,
                        // sacando el film_id y titulo relacionado con ese actor

                        // Aquí se busca un ID existente
                        Actor actorPrueba = em.find(Actor.class, 1);
                        if (actorPrueba != null) {
                                System.out.println("=== PELÍCULAS DE " + actorPrueba.getFirstName() + " "
                                                + actorPrueba.getLastName() + " (ID: " + actorPrueba.getActorId()
                                                + ") ===");

                                List<String> titulosOrdenados = actorPrueba.getFilms().stream()
                                                .map(Film::getTitle)
                                                .sorted(Comparator.naturalOrder())
                                                .toList();

                                for (String titulo : titulosOrdenados) {
                                        System.out.println("- " + titulo);
                                }

                                // número de películas en las que participo
                                System.out.println("Total de películas del actor: " +
                                                titulosOrdenados.size());

                        } else {
                                System.out.println("No se encontró ningún actor con ID 1.");

                        }

                        // Aquí se busca un ID inexistente
                        Integer idInexistente = 510;
                        Actor actorNoExiste = em.find(Actor.class, idInexistente);
                        System.out.println("ID " + idInexistente + " -> "
                                        + (actorNoExiste != null ? actorNoExiste.getFirstName() : "null (no existe)"));

                        // ALTA
                        jakarta.persistence.EntityTransaction tx = em.getTransaction();
                        tx.begin();

                        Integer idAlta = 201; // Ajusta este ID si ya existe en tu tabla actor
                        Actor nuevoActor = new Actor();
                        nuevoActor.setActorId(idAlta);
                        nuevoActor.setFirstName("ELENA");
                        nuevoActor.setLastName("GARCIA");
                        nuevoActor.setLastUpdate(java.time.LocalDateTime.now());

                        em.persist(nuevoActor);
                        tx.commit();

                        System.out.println("=== ALTA CONFIRMADA ===");
                        System.out.println("ID del alta: " + nuevoActor.getActorId()
                                        + " | " + nuevoActor.getFirstName()
                                        + " | " + nuevoActor.getLastName());

                        // SETTER CONFIRMADO
                        tx.begin();
                        Actor actorEditado = em.find(Actor.class, idAlta);
                        actorEditado.setLastName("GARCIA LOPEZ");
                        actorEditado.setLastUpdate(java.time.LocalDateTime.now());
                        tx.commit();

                        em.clear();
                        Actor actorTrasCommit = em.find(Actor.class, idAlta);
                        System.out.println("=== SETTER CONFIRMADO ===");
                        System.out.println(actorTrasCommit.getActorId()
                                        + " | " + actorTrasCommit.getFirstName()
                                        + " | " + actorTrasCommit.getLastName());

                        // PRUEBA CON ROLLBACK
                        tx.begin();
                        Actor actorRollback = em.find(Actor.class, idAlta);
                        String apellidoPrevio = actorRollback.getLastName();
                        actorRollback.setLastName("VALOR TEMPORAL ROLLBACK");
                        System.out.println("=== PRUEBA CON ROLLBACK ===");
                        System.out.println("Antes de rollback: " + actorRollback.getLastName()
                                        + " (anterior: " + apellidoPrevio + ")");
                        tx.rollback();

                        em.clear();
                        Actor actorTrasRollback = em.find(Actor.class, idAlta);
                        System.out.println("Después de rollback: " + actorTrasRollback.getActorId()
                                        + " | " + actorTrasRollback.getFirstName()
                                        + " | " + actorTrasRollback.getLastName());

                        // UPDATE HQL
                        tx.begin();
                        int filasActualizadas = em.createQuery(
                                        "UPDATE Film f SET f.rentalRate = :tarifa WHERE f.filmId = :id")
                                        .setParameter("tarifa", new BigDecimal("4.99"))
                                        .setParameter("id", 1)
                                        .executeUpdate();
                        tx.commit();

                        em.clear();
                        Film filmTrasUpdate = em.find(Film.class, 1);
                        System.out.println("=== UPDATE HQL ===");
                        System.out.println("Filas afectadas: " + filasActualizadas);
                        if (filmTrasUpdate != null) {
                                System.out.println(filmTrasUpdate.getFilmId()
                                                + " | " + filmTrasUpdate.getTitle()
                                                + " | " + filmTrasUpdate.getRentalRate());
                        }
                }

        }
}

// SALIDA CONSOLA
// Conexión correcta.
// Base de datos: sakila