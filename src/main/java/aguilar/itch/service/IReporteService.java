package aguilar.itch.service;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

import aguilar.itch.model.Asistencia;
import aguilar.itch.model.Reporte;

public interface IReporteService {
	List<Reporte> buscarTodos();

	void sincronizarFaltasDeInscritos();

	List<Asistencia> consultarAsistencias(Integer eventoId, LocalDate fechaExacta, LocalDate fechaInicio,
			LocalDate fechaFin);

	Map<String, Object> construirMetricasGrafica(List<Asistencia> registros);

	Reporte registrarHistorialReporte(String tipoReporte, String parametrosFiltro, String datosResumen);

	byte[] generarPdfReporte(List<Asistencia> registros, String tituloFiltro, String usuarioGenerador) throws Exception;

}