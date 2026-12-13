package aguilar.itch.model;

import java.time.LocalDateTime;
import jakarta.persistence.*;

@Entity
@Table(name = "reportes")
public class Reporte {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Integer id;

	@Column(nullable = false, length = 80)
	private String tipoReporte;

	@Column(length = 255)
	private String parametrosFiltro;

	@Column(nullable = false)
	private LocalDateTime fechaGeneracion;

	@Column(columnDefinition = "TEXT")
	private String datosResumen;

	public Integer getId() {
		return id;
	}

	public void setId(Integer id) {
		this.id = id;
	}

	public String getTipoReporte() {
		return tipoReporte;
	}

	public void setTipoReporte(String tipoReporte) {
		this.tipoReporte = tipoReporte;
	}

	public String getParametrosFiltro() {
		return parametrosFiltro;
	}

	public void setParametrosFiltro(String parametrosFiltro) {
		this.parametrosFiltro = parametrosFiltro;
	}

	public LocalDateTime getFechaGeneracion() {
		return fechaGeneracion;
	}

	public void setFechaGeneracion(LocalDateTime fechaGeneracion) {
		this.fechaGeneracion = fechaGeneracion;
	}

	public String getDatosResumen() {
		return datosResumen;
	}

	public void setDatosResumen(String datosResumen) {
		this.datosResumen = datosResumen;
	}
}