package aguilar.itch.model;

import java.time.LocalDate;
import java.time.LocalTime;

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
@Table(name = "Agendas")
public class Agenda {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Integer id; //

	// Relación con Evento
	@ManyToOne
	@JoinColumn(name = "evento_id")
	private Eventos evento;

	// Relación con Espacio
	@ManyToOne
	@JoinColumn(name = "espacio_id")
	private Espacio espacio;

	@Column(name = "fecha_inicio") 
	@DateTimeFormat(pattern = "yyyy-MM-dd")
	private LocalDate fechaInicio;

	@Column(name = "fecha_fin")
	@DateTimeFormat(pattern = "yyyy-MM-dd")
	private LocalDate fechaFin;

	@Column(name = "horaInicio")
	@DateTimeFormat(pattern = "HH:mm")
	private LocalTime horaInicio;

	@Column(name = "horaFin")
	@DateTimeFormat(pattern = "HH:mm")
	private LocalTime horaFin;

	@Column(name = "estadoDisponibilidad")
	private String estadoDisponibilidad;

	public Integer getId() {
		return id;
	}

	public void setId(Integer id) {
		this.id = id;
	}

	public Eventos getEvento() {
		return evento;
	}

	public void setEvento(Eventos evento) {
		this.evento = evento;
	}

	public Espacio getEspacio() {
		return espacio;
	}

	public void setEspacio(Espacio espacio) {
		this.espacio = espacio;
	}

	public LocalDate getFechaInicio() {
	    return fechaInicio;
	}

	public void setFechaInicio(LocalDate fechaInicio) {
	    this.fechaInicio = fechaInicio;
	}

	public LocalDate getFechaFin() {
	    return fechaFin;
	}

	public void setFechaFin(LocalDate fechaFin) {
	    this.fechaFin = fechaFin;
	}

	public LocalTime getHoraInicio() {
		return horaInicio;
	}

	public void setHoraInicio(LocalTime horaInicio) {
		this.horaInicio = horaInicio;
	}

	public LocalTime getHoraFin() {
		return horaFin;
	}

	public void setHoraFin(LocalTime horaFin) {
		this.horaFin = horaFin;
	}

	public String getEstadoDisponibilidad() {
		return estadoDisponibilidad;
	}

	public void setEstadoDisponibilidad(String estadoDisponibilidad) {
		this.estadoDisponibilidad = estadoDisponibilidad;
	}

	@Override
	public String toString() {
		return "Agenda [id=" + id + ", evento=" + evento + ", espacio=" + espacio + ", fechaInicio=" + fechaInicio
				+ ", fechaFin=" + fechaFin + ", horaInicio=" + horaInicio + ", horaFin=" + horaFin
				+ ", estadoDisponibilidad=" + estadoDisponibilidad + "]";
	}
}