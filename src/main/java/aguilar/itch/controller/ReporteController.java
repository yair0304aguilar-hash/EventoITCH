package aguilar.itch.controller;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

import aguilar.itch.model.Asistencia;
import aguilar.itch.model.Eventos;
import aguilar.itch.repositorio.eventoRepository;
import aguilar.itch.service.IReporteService;

@Controller
@RequestMapping("/reportes")
public class ReporteController {

	@Autowired
	private IReporteService reporteService;

	@Autowired
	private eventoRepository repoEventos;

	@GetMapping("/listaReportes")
	public String mostrarReportes(@RequestParam(name = "eventoId", required = false) Integer eventoId,
			@RequestParam(name = "fechaExacta", required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fechaExacta,
			@RequestParam(name = "fechaInicio", required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fechaInicio,
			@RequestParam(name = "fechaFin", required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fechaFin,
			@RequestParam(name = "verPdf", defaultValue = "false") boolean verPdf, Model model) {

		List<Asistencia> resultados = reporteService.consultarAsistencias(eventoId, fechaExacta, fechaInicio, fechaFin);
		Map<String, Object> metricas = reporteService.construirMetricasGrafica(resultados);

		model.addAttribute("eventos", repoEventos.findAll());
		model.addAttribute("resultados", resultados);
		model.addAttribute("metricas", metricas);
		model.addAttribute("historialReportes", reporteService.buscarTodos());

		// Conservar filtros seleccionados en la vista y en las URLs del PDF
		model.addAttribute("eventoIdSeleccionado", eventoId);
		model.addAttribute("fechaExactaSeleccionada", fechaExacta);
		model.addAttribute("fechaInicioSeleccionada", fechaInicio);
		model.addAttribute("fechaFinSeleccionada", fechaFin);
		model.addAttribute("verPdf", verPdf);

		return "reportes/listaReportes";
	}

	@GetMapping("/pdf")
	public ResponseEntity<byte[]> generarPdf(@RequestParam(name = "eventoId", required = false) Integer eventoId,
			@RequestParam(name = "fechaExacta", required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fechaExacta,
			@RequestParam(name = "fechaInicio", required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fechaInicio,
			@RequestParam(name = "fechaFin", required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fechaFin,
			@RequestParam(name = "descargar", defaultValue = "true") boolean descargar) throws Exception {

		List<Asistencia> resultados = reporteService.consultarAsistencias(eventoId, fechaExacta, fechaInicio, fechaFin);

		// Construir descripción legible del filtro aplicado
		StringBuilder filtroDesc = new StringBuilder();
		if (eventoId != null) {
			Eventos ev = repoEventos.findById(eventoId).orElse(null);
			filtroDesc.append("Evento: ").append(ev != null ? ev.getTitulo() : eventoId).append(" | ");
		} else {
			filtroDesc.append("Todos los eventos | ");
		}

		if (fechaExacta != null) {
			filtroDesc.append("Día específico: ").append(fechaExacta);
		} else if (fechaInicio != null && fechaFin != null) {
			filtroDesc.append("Rango: ").append(fechaInicio).append(" al ").append(fechaFin);
		} else if (fechaInicio != null) {
			filtroDesc.append("Desde: ").append(fechaInicio);
		} else {
			filtroDesc.append("Todas las fechas");
		}

		Authentication auth = SecurityContextHolder.getContext().getAuthentication();
		String usuarioActual = (auth != null) ? auth.getName() : "Sistema";

		// Guardar registro en tabla reportes cuando se descarga o genera
		if (descargar) {
			reporteService.registrarHistorialReporte(eventoId != null ? "ESTUDIANTES_EVENTO" : "ASISTENCIA_GENERAL",
					filtroDesc.toString(), "Total registros: " + resultados.size());
		}

		byte[] pdfBytes = reporteService.generarPdfReporte(resultados, filtroDesc.toString(), usuarioActual);

		HttpHeaders headers = new HttpHeaders();
		headers.setContentType(MediaType.APPLICATION_PDF);
		String disposicion = descargar ? "attachment" : "inline";
		headers.add(HttpHeaders.CONTENT_DISPOSITION, disposicion + "; filename=Reporte_EventoITCH.pdf");

		return new ResponseEntity<>(pdfBytes, headers, HttpStatus.OK);
	}
}