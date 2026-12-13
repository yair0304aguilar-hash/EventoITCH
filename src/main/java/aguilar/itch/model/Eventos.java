package aguilar.itch.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

@Entity
@Table(name = "Eventos")
public class Eventos {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Integer id;

	@Column(name = "titulo")
	private String titulo;

	@Column(name = "descripcion")
	private String descripcion;

	// Relación con Categoría
	@ManyToOne
	@JoinColumn(name = "categoria_id")
	private Categoria categoria;

	// Relación con Espacio
	@ManyToOne
	@JoinColumn(name = "espacio_id")
	private Espacio espacio;

	// @ManyToOne con Usuario
	@Column(name = "organizador_id")
	private int organizadorId;

	@Column(name = "cupoMaximo")
	private int cupoMaximo;

	@Column(name = "esAlAireLibre")
	private Boolean esAlAireLibre;

	@Column(name = "estado")
	private String estado;

	@Column(nullable = false)
	private Integer porcentajeAsistenciaMinimo = 80;

	public Integer getPorcentajeAsistenciaMinimo() {
		return porcentajeAsistenciaMinimo;
	}

	public void setPorcentajeAsistenciaMinimo(Integer porcentajeAsistenciaMinimo) {
		this.porcentajeAsistenciaMinimo = porcentajeAsistenciaMinimo;
	}

	public Integer getId() {
		return id;
	}

	public void setId(Integer id) {
		this.id = id;
	}

	public String getTitulo() {
		return titulo;
	}

	public void setTitulo(String titulo) {
		this.titulo = titulo;
	}

	public String getDescripcion() {
		return descripcion;
	}

	public void setDescripcion(String descripcion) {
		this.descripcion = descripcion;
	}

	public Categoria getCategoria() {
		return categoria;
	}

	public void setCategoria(Categoria categoria) {
		this.categoria = categoria;
	}

	public Espacio getEspacio() {
		return espacio;
	}

	public void setEspacio(Espacio espacio) {
		this.espacio = espacio;
	}

	public int getOrganizadorId() {
		return organizadorId;
	}

	public void setOrganizadorId(int organizadorId) {
		this.organizadorId = organizadorId;
	}

	public int getCupoMaximo() {
		return cupoMaximo;
	}

	public void setCupoMaximo(int cupoMaximo) {
		this.cupoMaximo = cupoMaximo;
	}

	public Boolean getEsAlAireLibre() {
		return esAlAireLibre;
	}

	public void setEsAlAireLibre(Boolean esAlAireLibre) {
		this.esAlAireLibre = esAlAireLibre;
	}

	public String getEstado() {
		return estado;
	}

	public void setEstado(String estado) {
		this.estado = estado;
	}

	@Override
	public String toString() {
		return "Eventos [id=" + id + ", titulo=" + titulo + ", descripcion=" + descripcion + ", categoria=" + categoria
				+ ", espacio=" + espacio + ", organizadorId=" + organizadorId + ", cupoMaximo=" + cupoMaximo
				+ ", esAlAireLibre=" + esAlAireLibre + ", estado=" + estado + "]";
	}
}