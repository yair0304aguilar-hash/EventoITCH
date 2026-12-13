package aguilar.itch.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "Espacios")
public class Espacio {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Integer id;

	@Column(name = "nombre")
	private String nombre;

	@Column(name = "fotoLugar")
	private String fotoLugar;

	@Column(name = "tipo")
	private String tipo; 

	@Column(name = "capacidad")
	private int capacidad;

	@Column(name = "esAlAireLibre")
	private Boolean esAlAireLibre;

	@Column(name = "ubicacionFisica")
	private String ubicacionFisica;

	@Column(name = "estadoEspacio")
	private String estadoEspacio; // DISPONIBLE, MANTENIMIENTO

	@Column(name = "estado")
	private int estado; // 1 (ACTIVO) - 0 (INACTIVO)

	public Integer getId() {
		return id;
	}

	public void setId(Integer id) {
		this.id = id;
	}

	public String getNombre() {
		return nombre;
	}

	public void setNombre(String nombre) {
		this.nombre = nombre;
	}

	public String getFotoLugar() {
		return fotoLugar;
	}

	public void setFotoLugar(String fotoLugar) {
		this.fotoLugar = fotoLugar;
	}

	public String getTipo() {
		return tipo;
	}

	public void setTipo(String tipo) {
		this.tipo = tipo;
	}

	public int getCapacidad() {
		return capacidad;
	}

	public void setCapacidad(int capacidad) {
		this.capacidad = capacidad;
	}

	public Boolean getEsAlAireLibre() {
		return esAlAireLibre;
	}

	public void setEsAlAireLibre(Boolean esAlAireLibre) {
		this.esAlAireLibre = esAlAireLibre;
	}

	public String getUbicacionFisica() {
		return ubicacionFisica;
	}

	public void setUbicacionFisica(String ubicacionFisica) {
		this.ubicacionFisica = ubicacionFisica;
	}

	public String getEstadoEspacio() {
		return estadoEspacio;
	}

	public void setEstadoEspacio(String estadoEspacio) {
		this.estadoEspacio = estadoEspacio;
	}

	public int getEstado() {
		return estado;
	}

	public void setEstado(int estado) {
		this.estado = estado;
	}

	@Override
	public String toString() {
		return "Espacio [id=" + id + ", nombre=" + nombre + ", fotoLugar=" + fotoLugar + ", tipo=" + tipo
				+ ", capacidad=" + capacidad + ", esAlAireLibre=" + esAlAireLibre + ", ubicacionFisica="
				+ ubicacionFisica + ", estadoEspacio=" + estadoEspacio + ", estado=" + estado + "]";
	}
}