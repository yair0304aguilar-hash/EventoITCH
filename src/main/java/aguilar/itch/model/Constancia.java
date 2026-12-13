package aguilar.itch.model;

import java.time.LocalDateTime;
import jakarta.persistence.*;

@Entity
@Table(name = "constancias")
public class Constancia {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Integer id;

	@ManyToOne
	@JoinColumn(name = "usuario_id", nullable = false)
	private Usuario estudiante;

	@ManyToOne
	@JoinColumn(name = "evento_id", nullable = false)
	private Eventos evento;

	@Column(nullable = false, unique = true, length = 60)
	private String folioUnico;

	@Column(nullable = false)
	private LocalDateTime fechaEmision;

	@Column(length = 255)
	private String urlDocumentoPDF;

	@Column(length = 80)
	private String plantillaUsada;

	public Integer getId() {
		return id;
	}

	public void setId(Integer id) {
		this.id = id;
	}

	public Usuario getEstudiante() {
		return estudiante;
	}

	public void setEstudiante(Usuario estudiante) {
		this.estudiante = estudiante;
	}

	public Eventos getEvento() {
		return evento;
	}

	public void setEvento(Eventos evento) {
		this.evento = evento;
	}

	public String getFolioUnico() {
		return folioUnico;
	}

	public void setFolioUnico(String folioUnico) {
		this.folioUnico = folioUnico;
	}

	public LocalDateTime getFechaEmision() {
		return fechaEmision;
	}

	public void setFechaEmision(LocalDateTime fechaEmision) {
		this.fechaEmision = fechaEmision;
	}

	public String getUrlDocumentoPDF() {
		return urlDocumentoPDF;
	}

	public void setUrlDocumentoPDF(String urlDocumentoPDF) {
		this.urlDocumentoPDF = urlDocumentoPDF;
	}

	public String getPlantillaUsada() {
		return plantillaUsada;
	}

	public void setPlantillaUsada(String plantillaUsada) {
		this.plantillaUsada = plantillaUsada;
	}
}