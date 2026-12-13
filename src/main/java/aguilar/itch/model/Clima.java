package aguilar.itch.model;

import java.time.LocalDateTime;
import jakarta.persistence.*;

@Entity
@Table(name = "clima")
public class Clima {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Integer id;

	@ManyToOne
	@JoinColumn(name = "evento_id", nullable = false)
	private Eventos evento;

	@Column(nullable = false, length = 100)
	private String ciudad = "Chilpancingo, Guerrero";

	private Double latitud = 17.5506;

	private Double longitud = -99.5058;

	private Double temperatura;

	private Double probabilidadLluvia;

	@Column(length = 120)
	private String condicionClimatica;

	private Double velocidadViento;

	@Column(nullable = false)
	private LocalDateTime fechaConsulta;

	@Column(nullable = false)
	private Boolean alertaRiesgo = false;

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

	public String getCiudad() {
		return ciudad;
	}

	public void setCiudad(String ciudad) {
		this.ciudad = ciudad;
	}

	public Double getLatitud() {
		return latitud;
	}

	public void setLatitud(Double latitud) {
		this.latitud = latitud;
	}

	public Double getLongitud() {
		return longitud;
	}

	public void setLongitud(Double longitud) {
		this.longitud = longitud;
	}

	public Double getTemperatura() {
		return temperatura;
	}

	public void setTemperatura(Double temperatura) {
		this.temperatura = temperatura;
	}

	public Double getProbabilidadLluvia() {
		return probabilidadLluvia;
	}

	public void setProbabilidadLluvia(Double probabilidadLluvia) {
		this.probabilidadLluvia = probabilidadLluvia;
	}

	public String getCondicionClimatica() {
		return condicionClimatica;
	}

	public void setCondicionClimatica(String condicionClimatica) {
		this.condicionClimatica = condicionClimatica;
	}

	public Double getVelocidadViento() {
		return velocidadViento;
	}

	public void setVelocidadViento(Double velocidadViento) {
		this.velocidadViento = velocidadViento;
	}

	public LocalDateTime getFechaConsulta() {
		return fechaConsulta;
	}

	public void setFechaConsulta(LocalDateTime fechaConsulta) {
		this.fechaConsulta = fechaConsulta;
	}

	public Boolean getAlertaRiesgo() {
		return alertaRiesgo;
	}

	public void setAlertaRiesgo(Boolean alertaRiesgo) {
		this.alertaRiesgo = alertaRiesgo;
	}
}