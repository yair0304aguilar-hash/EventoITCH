package aguilar.itch.model;

import java.time.LocalDateTime;

import org.springframework.format.annotation.DateTimeFormat;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.Lob;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;

@Entity
@Table(name = "codigo_qr")
public class CodigoQR {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Integer id;

	@OneToOne
	@JoinColumn(name = "id_inscripcion", nullable = false, unique = true)
	private Inscripcion inscripcion;

	@Column(nullable = false, unique = true, length = 255)
	private String codigoHash;

	@Lob
	@Column(columnDefinition = "TEXT")
	private String qrImagenBase64Url;

	@DateTimeFormat(pattern = "yyyy-MM-dd'T'HH:mm")
	private LocalDateTime fechaGeneracion = LocalDateTime.now();

	@DateTimeFormat(pattern = "yyyy-MM-dd'T'HH:mm")
	private LocalDateTime fechaExpiracion;

	@Column(nullable = false)
	private Boolean fueUsado = false;

	public Integer getId() {
		return id;
	}

	public void setId(Integer id) {
		this.id = id;
	}

	public Inscripcion getInscripcion() {
		return inscripcion;
	}

	public void setInscripcion(Inscripcion inscripcion) {
		this.inscripcion = inscripcion;
	}

	public String getCodigoHash() {
		return codigoHash;
	}

	public void setCodigoHash(String codigoHash) {
		this.codigoHash = codigoHash;
	}

	public String getQrImagenBase64Url() {
		return qrImagenBase64Url;
	}

	public void setQrImagenBase64Url(String qrImagenBase64Url) {
		this.qrImagenBase64Url = qrImagenBase64Url;
	}

	public LocalDateTime getFechaGeneracion() {
		return fechaGeneracion;
	}

	public void setFechaGeneracion(LocalDateTime fechaGeneracion) {
		this.fechaGeneracion = fechaGeneracion;
	}

	public LocalDateTime getFechaExpiracion() {
		return fechaExpiracion;
	}

	public void setFechaExpiracion(LocalDateTime fechaExpiracion) {
		this.fechaExpiracion = fechaExpiracion;
	}

	public Boolean getFueUsado() {
		return fueUsado;
	}

	public void setFueUsado(Boolean fueUsado) {
		this.fueUsado = fueUsado;
	}
}