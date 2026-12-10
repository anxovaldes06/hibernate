package es.aula.sakila.modelo;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.util.HashSet;
import java.util.Set;

@Entity
@Table(name = "film")
public class Pelicula {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "film_id", columnDefinition = "SMALLINT UNSIGNED")
    private Integer id;

    @Column(name = "title", nullable = false, length = 128)
    private String titulo;

    @Column(name = "description", columnDefinition = "TEXT")
    private String descripcion;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "language_id", nullable = false)
    private Idioma idioma;

    @Column(name = "rental_duration", nullable = false, columnDefinition = "TINYINT UNSIGNED")
    private Integer duracionAlquiler;

    @Column(name = "rental_rate", nullable = false, precision = 4, scale = 2)
    private BigDecimal tarifaAlquiler;

    @Column(name = "length", columnDefinition = "SMALLINT UNSIGNED")
    private Integer duracionMinutos;

    @Column(name = "rating", length = 10)
    private String clasificacion;

    @ManyToMany(fetch = FetchType.LAZY)
    @JoinTable(
        name = "film_category",
        joinColumns = @JoinColumn(name = "film_id"),
        inverseJoinColumns = @JoinColumn(name = "category_id")
    )
    private Set<Categoria> categorias = new HashSet<>();

    public Pelicula() {}

    // Getters y Setters
    public Integer getId() { return id; }
    public void setId(Integer id) { this.id = id; }
    public String getTitulo() { return titulo; }
    public void setTitulo(String titulo) { this.titulo = titulo; }
    public String getDescripcion() { return descripcion; }
    public void setDescripcion(String descripcion) { this.descripcion = descripcion; }
    public Idioma getIdioma() { return idioma; }
    public void setIdioma(Idioma idioma) { this.idioma = idioma; }
    public Integer getDuracionAlquiler() { return duracionAlquiler; }
    public void setDuracionAlquiler(Integer duracionAlquiler) { this.duracionAlquiler = duracionAlquiler; }
    public BigDecimal getTarifaAlquiler() { return tarifaAlquiler; }
    public void setTarifaAlquiler(BigDecimal tarifaAlquiler) { this.tarifaAlquiler = tarifaAlquiler; }
    public Integer getDuracionMinutos() { return duracionMinutos; }
    public void setDuracionMinutos(Integer duracionMinutos) { this.duracionMinutos = duracionMinutos; }
    public String getClasificacion() { return clasificacion; }
    public void setClasificacion(String clasificacion) { this.clasificacion = clasificacion; }
    public Set<Categoria> getCategorias() { return categorias; }
    public void setCategorias(Set<Categoria> categorias) { this.categorias = categorias; }
}