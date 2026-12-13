package aguilar.itch.model;

import java.time.LocalDateTime;
import org.springframework.format.annotation.DateTimeFormat;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

@Entity
@Table(name = "Asistencia")
public class Asistencia {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Integer id;

	// Relación con Inscripción
	@ManyToOne
	@JoinColumn(name = "inscripcion_id")
	private Inscripcion inscripcion;

	// Relación con Evento
	@ManyToOne
	@JoinColumn(name = "evento_id")
	private Eventos evento;

	// Relación con Usuario
	@ManyToOne
	@JoinColumn(name = "usuario_id")
	private Usuario usuario;

	@Column(name = "estudiante")
	private String estudiante;

	@Column(name = "fechaHoraEntrada")
	@DateTimeFormat(pattern = "yyyy-MM-dd'T'HH:mm")
	private LocalDateTime fechaHoraEntrada = LocalDateTime.now();
	
	@Column(name = "metodoValidacion")
	private String metodoValidacion; // QR, MANUAL

	@Column(name = "asistio")
	private Boolean asistio;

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

	public Eventos getEvento() {
		return evento;
	}

	public void setEvento(Eventos evento) {
		this.evento = evento;
	}

	public Usuario getUsuario() {
		return usuario;
	}

	public void setUsuario(Usuario usuario) {
		this.usuario = usuario;
	}

	public String getEstudiante() {
		return estudiante;
	}

	public void setEstudiante(String estudiante) {
		this.estudiante = estudiante;
	}

	public LocalDateTime getFechaHoraEntrada() {
		return fechaHoraEntrada;
	}

	public void setFechaHoraEntrada(LocalDateTime fechaHoraEntrada) {
		this.fechaHoraEntrada = fechaHoraEntrada;
	}

	public String getMetodoValidacion() {
		return metodoValidacion;
	}

	public void setMetodoValidacion(String metodoValidacion) {
		this.metodoValidacion = metodoValidacion;
	}

	public Boolean getAsistio() {
		return asistio;
	}

	public void setAsistio(Boolean asistio) {
		this.asistio = asistio;
	}

	@Override
	public String toString() {
		return "Asistencia [id=" + id + ", inscripcion=" + inscripcion + ", evento=" + evento + ", usuario=" + usuario
				+ ", estudiante=" + estudiante + ", fechaHoraEntrada=" + fechaHoraEntrada + ", metodoValidacion="
				+ metodoValidacion + ", asistio=" + asistio + "]";
	}
}