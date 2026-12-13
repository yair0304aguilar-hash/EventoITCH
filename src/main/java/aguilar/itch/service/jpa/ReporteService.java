package aguilar.itch.service.jpa;

import java.awt.Color;
import java.io.ByteArrayOutputStream;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.lowagie.text.Document;
import com.lowagie.text.Element;
import com.lowagie.text.Font;
import com.lowagie.text.FontFactory;
import com.lowagie.text.Image;
import com.lowagie.text.PageSize;
import com.lowagie.text.Paragraph;
import com.lowagie.text.Phrase;
import com.lowagie.text.pdf.ColumnText;
import com.lowagie.text.pdf.PdfContentByte;
import com.lowagie.text.pdf.PdfPCell;
import com.lowagie.text.pdf.PdfPTable;
import com.lowagie.text.pdf.PdfPageEventHelper;
import com.lowagie.text.pdf.PdfTemplate;
import com.lowagie.text.pdf.PdfWriter;

import aguilar.itch.model.Agenda;
import aguilar.itch.model.Asistencia;
import aguilar.itch.model.Inscripcion;
import aguilar.itch.model.Reporte;
import aguilar.itch.repositorio.AsistenciaRepository;
import aguilar.itch.repositorio.InscripcionRepository;
import aguilar.itch.repositorio.ReporteRepository;
import aguilar.itch.repositorio.agendaRepository;
import aguilar.itch.service.IReporteService;

@Service
public class ReporteService implements IReporteService {

	@Autowired
	private ReporteRepository reporteRepo;

	@Autowired
	private AsistenciaRepository asistenciaRepo;

	@Autowired
	private InscripcionRepository inscripcionRepo;

	@Autowired
	private agendaRepository repoAgenda;

	@Override
	public List<Reporte> buscarTodos() {
		return reporteRepo.findAll();
	}

	@Override
	@Transactional
	public void sincronizarFaltasDeInscritos() {
		List<Inscripcion> inscritos = inscripcionRepo.findByEstado("INSCRITO");
		LocalDate hoy = LocalDate.now();

		for (Inscripcion ins : inscritos) {
			if (ins.getId() == null || ins.getEvento() == null) {
				continue;
			}

			List<Agenda> agendas = repoAgenda.findAll().stream()
					.filter(ag -> ag.getEvento() != null && ag.getEvento().getId().equals(ins.getEvento().getId()))
					.toList();

			if (agendas.isEmpty()) {
				if (!asistenciaRepo.existsByInscripcionId(ins.getId())) {
					crearRegistroFalta(ins,
							ins.getFechaInscripcion() != null ? ins.getFechaInscripcion() : LocalDateTime.now());
				}
				continue;
			}

			
			for (Agenda ag : agendas) {
				if (ag.getFechaInicio() == null || ag.getFechaFin() == null) {
					continue;
				}
				LocalDate limiteDia = ag.getFechaFin().isBefore(hoy) ? ag.getFechaFin() : hoy;

				for (LocalDate dia = ag.getFechaInicio(); !dia.isAfter(limiteDia); dia = dia.plusDays(1)) {
					LocalDateTime inicioDia = dia.atStartOfDay();
					LocalDateTime finDia = dia.atTime(23, 59, 59);

					if (!asistenciaRepo.existsByInscripcionIdAndFechaHoraEntradaBetween(ins.getId(), inicioDia,
							finDia)) {
						LocalDateTime marcaTiempo = LocalDateTime.of(dia,
								ag.getHoraFin() != null ? ag.getHoraFin() : java.time.LocalTime.of(23, 59));
						crearRegistroFalta(ins, marcaTiempo);
					}
				}
			}
		}
	}

	private void crearRegistroFalta(Inscripcion ins, LocalDateTime fechaHora) {
		Asistencia falta = new Asistencia();
		falta.setInscripcion(ins);
		falta.setEvento(ins.getEvento());
		falta.setUsuario(ins.getUsuario());
		if (ins.getUsuario() != null) {
			falta.setEstudiante(ins.getUsuario().getNombreCompleto());
		}
		falta.setAsistio(false);
		falta.setMetodoValidacion("SIN_REGISTRO");
		falta.setFechaHoraEntrada(fechaHora);
		asistenciaRepo.save(falta);
	}

		private int contarInscritosReales(Integer eventoId) {
		List<Inscripcion> inscritos = inscripcionRepo.findByEstado("INSCRITO");
		if (eventoId == null) {
			return inscritos.size();
		}
		return (int) inscritos.stream().filter(i -> i.getEvento() != null && eventoId.equals(i.getEvento().getId()))
				.count();
	}

	private Integer detectarEventoUnico(List<Asistencia> registros) {
		List<Integer> eventosDistintos = registros.stream()
				.filter(a -> a.getEvento() != null && a.getEvento().getId() != null).map(a -> a.getEvento().getId())
				.distinct().toList();
		return (eventosDistintos.size() == 1) ? eventosDistintos.get(0) : null;
	}

	@Override
	@Transactional
	public List<Asistencia> consultarAsistencias(Integer eventoId, LocalDate fechaExacta, LocalDate fechaInicio,
			LocalDate fechaFin) {

		sincronizarFaltasDeInscritos();

		List<Asistencia> todas = asistenciaRepo.findAll();
		List<Asistencia> filtradas = new ArrayList<>();

		for (Asistencia a : todas) {
			if (eventoId != null && (a.getInscripcion() == null || a.getInscripcion().getEvento() == null
					|| !eventoId.equals(a.getInscripcion().getEvento().getId()))) {
				continue;
			}
			LocalDate fechaReg = (a.getFechaHoraEntrada() != null) ? a.getFechaHoraEntrada().toLocalDate() : null;
			if (fechaExacta != null && (fechaReg == null || !fechaReg.equals(fechaExacta))) {
				continue;
			}
			if (fechaInicio != null && (fechaReg == null || fechaReg.isBefore(fechaInicio))) {
				continue;
			}
			if (fechaFin != null && (fechaReg == null || fechaReg.isAfter(fechaFin))) {
				continue;
			}
			filtradas.add(a);
		}
		return filtradas;
	}

	@Override
	public Map<String, Object> construirMetricasGrafica(List<Asistencia> registros) {
		Map<String, Object> metricas = new HashMap<>();

		Integer eventoUnicoId = detectarEventoUnico(registros);
		int totalInscritos = contarInscritosReales(eventoUnicoId);

		long totalPresentes = registros.stream().filter(a -> Boolean.TRUE.equals(a.getAsistio())).count();
		long totalAusentes = registros.size() - totalPresentes;

		Map<String, Long> presentesPorEvento = new LinkedHashMap<>();
		Map<String, Long> ausentesPorEvento = new LinkedHashMap<>();

		for (Asistencia a : registros) {
			String titulo = (a.getInscripcion() != null && a.getInscripcion().getEvento() != null)
					? a.getInscripcion().getEvento().getTitulo()
					: (a.getEvento() != null ? a.getEvento().getTitulo() : "Sin evento");

			presentesPorEvento.putIfAbsent(titulo, 0L);
			ausentesPorEvento.putIfAbsent(titulo, 0L);

			if (Boolean.TRUE.equals(a.getAsistio())) {
				presentesPorEvento.put(titulo, presentesPorEvento.get(titulo) + 1L);
			} else {
				ausentesPorEvento.put(titulo, ausentesPorEvento.get(titulo) + 1L);
			}
		}

		metricas.put("totalRegistros", totalInscritos);
		metricas.put("totalPresentes", totalPresentes);
		metricas.put("totalAusentes", totalAusentes);
		metricas.put("etiquetas", new ArrayList<>(presentesPorEvento.keySet()));
		metricas.put("presentes", new ArrayList<>(presentesPorEvento.values()));
		metricas.put("ausentes", new ArrayList<>(ausentesPorEvento.values()));
		return metricas;
	}

	@Override
	public Reporte registrarHistorialReporte(String tipoReporte, String parametrosFiltro, String datosResumen) {
		Reporte rep = new Reporte();
		rep.setTipoReporte(tipoReporte);
		rep.setParametrosFiltro(parametrosFiltro);
		rep.setDatosResumen(datosResumen);
		rep.setFechaGeneracion(LocalDateTime.now());
		return reporteRepo.save(rep);
	}

	private static class EncabezadoYPieInstitucionalEvent extends PdfPageEventHelper {
		private Image imagenSuperior;
		private Image imagenInferior;
		private final Font fontCoord = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 9, new Color(30, 41, 59));
		private final Font fontSub = FontFactory.getFont(FontFactory.HELVETICA, 8, new Color(100, 116, 139));

		public EncabezadoYPieInstitucionalEvent() {
			imagenSuperior = cargarImagen(new String[] { "static/images/constancia/logo_posterior.png" }, 540f, 65f);
			imagenInferior = cargarImagen(new String[] { "static/images/constancia/logo_inferior.png" }, 540f, 68f);
		}

		private Image cargarImagen(String[] rutas, float maxW, float maxH) {
			for (String ruta : rutas) {
				try {
					ClassPathResource res = new ClassPathResource(ruta);
					if (res.exists()) {
						Image img = Image.getInstance(res.getURL());
						img.scaleToFit(maxW, maxH);
						return img;
					}
				} catch (Exception ignored) {
				}
			}
			return null;
		}

		@Override
		public void onEndPage(PdfWriter writer, Document document) {
			PdfContentByte cb = writer.getDirectContent();
			float centerX = (document.left() + document.right()) / 2f;
			float pageTop = document.getPageSize().getTop();

			if (imagenSuperior != null) {
				try {
					float topImgX = centerX - (imagenSuperior.getScaledWidth() / 2f);
					float topImgY = pageTop - 16f - imagenSuperior.getScaledHeight();
					imagenSuperior.setAbsolutePosition(topImgX, topImgY);
					cb.addImage(imagenSuperior);
				} catch (Exception ignored) {
				}
			}

			ColumnText.showTextAligned(cb, Element.ALIGN_CENTER,
					new Phrase("COORDINACIÓN DE EVENTOS INSTITUCIONALES", fontCoord), centerX, 94f, 0);
			ColumnText.showTextAligned(cb, Element.ALIGN_CENTER,
					new Phrase("Instituto Tecnológico de Chilpancingo — Clave 12DIT0002E", fontSub), centerX, 82f, 0);

			if (imagenInferior != null) {
				try {
					float bottomImgX = centerX - (imagenInferior.getScaledWidth() / 2f);
					imagenInferior.setAbsolutePosition(bottomImgX, 10f);
					cb.addImage(imagenInferior);
				} catch (Exception ignored) {
				}
			}
		}
	}

	@Override
	public byte[] generarPdfReporte(List<Asistencia> registros, String tituloFiltro, String usuarioGenerador)
			throws Exception {

		ByteArrayOutputStream baos = new ByteArrayOutputStream();
		Document document = new Document(PageSize.LETTER, 36, 36, 95, 118);
		PdfWriter writer = PdfWriter.getInstance(document, baos);
		writer.setPageEvent(new EncabezadoYPieInstitucionalEvent());

		document.open();

		Font fontTitulo = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 13, new Color(15, 23, 42));
		Font fontSubtitulo = FontFactory.getFont(FontFactory.HELVETICA, 8.5f, new Color(100, 116, 139));
		Font fontLabel = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 8.5f, new Color(30, 41, 59));
		Font fontValor = FontFactory.getFont(FontFactory.HELVETICA, 8.5f, new Color(51, 65, 85));

		Paragraph titulo = new Paragraph("REPORTE INSTITUCIONAL DE ASISTENCIA Y PARTICIPACIÓN", fontTitulo);
		titulo.setAlignment(Element.ALIGN_CENTER);
		document.add(titulo);

		Paragraph subtitulo = new Paragraph("Sistema de Gestión de Eventos Académicos — EventoITCH", fontSubtitulo);
		subtitulo.setAlignment(Element.ALIGN_CENTER);
		subtitulo.setSpacingAfter(12f);
		document.add(subtitulo);

		Integer eventoUnicoId = detectarEventoUnico(registros);
		int totalInscritos = contarInscritosReales(eventoUnicoId);
		int totalRegistrosDia = registros.size();
		long totalAsistieron = registros.stream().filter(a -> Boolean.TRUE.equals(a.getAsistio())).count();
		long totalFaltas = totalRegistrosDia - totalAsistieron;

		PdfPTable infoTable = new PdfPTable(2);
		infoTable.setWidthPercentage(100);
		infoTable.setSpacingAfter(12f);

		PdfPCell cellIzq = new PdfPCell();
		cellIzq.setBackgroundColor(new Color(248, 250, 252));
		cellIzq.setBorderColor(new Color(203, 213, 225));
		cellIzq.setPadding(8f);
		Phrase pCrit = new Phrase();
		pCrit.add(new Phrase("Criterio de búsqueda: ", fontLabel));
		pCrit.add(new Phrase((tituloFiltro != null ? tituloFiltro : "Todos los eventos") + "\n", fontValor));
		pCrit.add(new Phrase("Generado por: ", fontLabel));
		pCrit.add(new Phrase((usuarioGenerador != null ? usuarioGenerador : "Sistema"), fontValor));
		cellIzq.addElement(pCrit);

		PdfPCell cellDer = new PdfPCell();
		cellDer.setBackgroundColor(new Color(248, 250, 252));
		cellDer.setBorderColor(new Color(203, 213, 225));
		cellDer.setPadding(8f);
		Phrase pRes = new Phrase();
		pRes.add(new Phrase("Fecha de emisión: ", fontLabel));
		pRes.add(new Phrase(LocalDateTime.now().format(DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm")) + "\n",
				fontValor));
		pRes.add(new Phrase("Resumen: ", fontLabel));
		pRes.add(new Phrase(
				totalInscritos + " inscritos (" + totalAsistieron + " asistieron, " + totalFaltas + " faltas)",
				fontValor));
		cellDer.addElement(pRes);

		infoTable.addCell(cellIzq);
		infoTable.addCell(cellDer);
		document.add(infoTable);

		agregarGraficaBusqueda(document, writer, totalInscritos, totalRegistrosDia, (int) totalAsistieron,
				(int) totalFaltas);

		PdfPTable tabla = new PdfPTable(new float[] { 0.6f, 1.5f, 2.5f, 2.3f, 1.8f, 1.3f });
		tabla.setWidthPercentage(100);
		tabla.setHeaderRows(1);

		Font fontTh = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 8.5f, Color.WHITE);
		String[] encabezados = { "#", "Matrícula / RFC", "Estudiante / Participante", "Evento", "Fecha Registro",
				"Asistencia" };
		for (String enc : encabezados) {
			PdfPCell th = new PdfPCell(new Phrase(enc, fontTh));
			th.setBackgroundColor(new Color(15, 23, 42));
			th.setHorizontalAlignment(Element.ALIGN_CENTER);
			th.setVerticalAlignment(Element.ALIGN_MIDDLE);
			th.setPadding(6f);
			th.setBorderColor(new Color(15, 23, 42));
			tabla.addCell(th);
		}

		Font fontTd = FontFactory.getFont(FontFactory.HELVETICA, 8.5f, new Color(30, 41, 59));
		Font fontTdBold = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 8.5f, new Color(30, 41, 59));
		Font fontAsistio = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 8.5f, new Color(22, 163, 74));
		Font fontFalta = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 8.5f, new Color(220, 38, 38));

		DateTimeFormatter fmt = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");
		int idx = 1;
		for (Asistencia a : registros) {
			Color bg = (idx % 2 == 0) ? new Color(248, 250, 252) : Color.WHITE;

			String matricula = (a.getInscripcion() != null && a.getInscripcion().getUsuario() != null
					&& a.getInscripcion().getUsuario().getNumeroControl() != null)
							? a.getInscripcion().getUsuario().getNumeroControl()
							: "-";

			String participante = (a.getInscripcion() != null && a.getInscripcion().getUsuario() != null)
					? a.getInscripcion().getUsuario().getNombreCompleto()
					: "-";

			String eventoTitulo = (a.getInscripcion() != null && a.getInscripcion().getEvento() != null)
					? a.getInscripcion().getEvento().getTitulo()
					: "-";

			String fechaReg = (a.getFechaHoraEntrada() != null) ? a.getFechaHoraEntrada().format(fmt) : "-";
			boolean asistio = Boolean.TRUE.equals(a.getAsistio());

			tabla.addCell(crearCelda(String.valueOf(idx++), fontTd, Element.ALIGN_CENTER, bg));
			tabla.addCell(crearCelda(matricula, fontTdBold, Element.ALIGN_CENTER, bg));
			tabla.addCell(crearCelda(participante, fontTd, Element.ALIGN_LEFT, bg));
			tabla.addCell(crearCelda(eventoTitulo, fontTd, Element.ALIGN_LEFT, bg));
			tabla.addCell(crearCelda(fechaReg, fontTd, Element.ALIGN_CENTER, bg));
			tabla.addCell(crearCelda(asistio ? "ASISTIÓ" : "FALTA", asistio ? fontAsistio : fontFalta,
					Element.ALIGN_CENTER, bg));
		}

		document.add(tabla);
		document.close();
		return baos.toByteArray();
	}

	private void agregarGraficaBusqueda(Document document, PdfWriter writer, int totalInscritos, int totalRegistrosDia,
			int asistieron, int faltas) throws Exception {
		PdfPTable chartContainer = new PdfPTable(1);
		chartContainer.setWidthPercentage(100);
		chartContainer.setSpacingAfter(14f);

		PdfPCell cell = new PdfPCell();
		cell.setBackgroundColor(new Color(248, 250, 252));
		cell.setBorderColor(new Color(203, 213, 225));
		cell.setPadding(10f);

		Font fontChartTitle = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 9f, new Color(15, 23, 42));
		Paragraph pTitulo = new Paragraph("GRÁFICA DE RESULTADOS DE LA BÚSQUEDA", fontChartTitle);
		pTitulo.setSpacingAfter(6f);
		cell.addElement(pTitulo);

		PdfContentByte cb = writer.getDirectContent();
		PdfTemplate template = cb.createTemplate(500, 78);

		int maxVal = Math.max(Math.max(totalInscritos, totalRegistrosDia), 1);
		float maxBarWidth = 310f;

		double pctInscritos = totalInscritos > 0 ? 100.0 : 0.0;
		double pctAsis = totalRegistrosDia > 0 ? (asistieron * 100.0 / totalRegistrosDia) : 0.0;
		double pctFalta = totalRegistrosDia > 0 ? (faltas * 100.0 / totalRegistrosDia) : 0.0;

		dibujarBarra(template, 58f, "Inscritos", totalInscritos, pctInscritos, maxVal, maxBarWidth,
				new Color(37, 99, 235));
		dibujarBarra(template, 34f, "Asistieron", asistieron, pctAsis, maxVal, maxBarWidth, new Color(22, 163, 74));
		dibujarBarra(template, 10f, "Faltas", faltas, pctFalta, maxVal, maxBarWidth, new Color(220, 38, 38));

		Image chartImg = Image.getInstance(template);
		chartImg.setWidthPercentage(100);
		cell.addElement(chartImg);

		chartContainer.addCell(cell);
		document.add(chartContainer);
	}

	private void dibujarBarra(PdfTemplate tpl, float y, String etiqueta, int valor, double pct, int maxVal,
			float maxBarWidth, Color color) {
		Font fontLbl = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 8.5f, new Color(30, 41, 59));
		Font fontNum = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 8f, new Color(51, 65, 85));

		ColumnText.showTextAligned(tpl, Element.ALIGN_LEFT, new Phrase(etiqueta, fontLbl), 4f, y + 4f, 0);

		tpl.setColorFill(new Color(226, 232, 240));
		tpl.roundRectangle(72f, y, maxBarWidth, 14f, 3f);
		tpl.fill();

		float barW = (valor > 0) ? Math.max((valor * maxBarWidth) / maxVal, 6f) : 0f;
		if (barW > 0) {
			tpl.setColorFill(color);
			tpl.roundRectangle(72f, y, barW, 14f, 3f);
			tpl.fill();
		}

		String textoValor = String.format("%d (%.0f%%)", valor, pct);
		ColumnText.showTextAligned(tpl, Element.ALIGN_LEFT, new Phrase(textoValor, fontNum), 390f, y + 4f, 0);
	}

	private PdfPCell crearCelda(String texto, Font font, int alineacion, Color bg) {
		PdfPCell cell = new PdfPCell(new Phrase(texto, font));
		cell.setHorizontalAlignment(alineacion);
		cell.setVerticalAlignment(Element.ALIGN_MIDDLE);
		cell.setBackgroundColor(bg);
		cell.setBorderColor(new Color(203, 213, 225));
		cell.setPadding(5f);
		return cell;
	}
}