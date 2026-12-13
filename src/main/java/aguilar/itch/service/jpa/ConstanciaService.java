package aguilar.itch.service.jpa;

import java.awt.Color;
import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
import java.util.Base64;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.google.zxing.BarcodeFormat;
import com.google.zxing.client.j2se.MatrixToImageWriter;
import com.google.zxing.common.BitMatrix;
import com.google.zxing.qrcode.QRCodeWriter;
import com.lowagie.text.Chunk;
import com.lowagie.text.Document;
import com.lowagie.text.Element;
import com.lowagie.text.Font;
import com.lowagie.text.Image;
import com.lowagie.text.PageSize;
import com.lowagie.text.Paragraph;
import com.lowagie.text.Phrase;
import com.lowagie.text.Rectangle;
import com.lowagie.text.pdf.PdfPCell;
import com.lowagie.text.pdf.PdfPTable;
import com.lowagie.text.pdf.PdfWriter;

import aguilar.itch.model.Agenda;
import aguilar.itch.model.Constancia;
import aguilar.itch.model.Eventos;
import aguilar.itch.model.Usuario;
import aguilar.itch.repositorio.AsistenciaRepository;
import aguilar.itch.repositorio.ConstanciaRepository;
import aguilar.itch.repositorio.UsuarioRepository;
import aguilar.itch.repositorio.agendaRepository;
import aguilar.itch.repositorio.eventoRepository;
import aguilar.itch.service.IConstanciaService;

@Service
public class ConstanciaService implements IConstanciaService {

	@Autowired
	private ConstanciaRepository repoConstancia;

	@Autowired
	private UsuarioRepository repoUsuario;

	@Autowired
	private eventoRepository repoEventos;

	@Autowired
	private agendaRepository repoAgenda;

	@Autowired
	private AsistenciaRepository repoAsistencia;

	@Override
	public List<Constancia> buscarTodas() {
		return repoConstancia.findAll();
	}

	@Override
	public List<Constancia> buscarPorUsuario(Integer usuarioId) {
		return repoConstancia.findByEstudianteIdOrderByFechaEmisionDesc(usuarioId);
	}

	@Override
	public Constancia buscarPorId(Integer id) {
		return repoConstancia.findById(id).orElse(null);
	}

	@Override
	public double calcularPorcentajeAsistencia(Integer usuarioId, Integer eventoId) {
		List<aguilar.itch.model.Asistencia> registrosUsuario = repoAsistencia.findAll().stream()
				.filter(a -> a.getUsuario() != null && a.getUsuario().getId().equals(usuarioId))
				.filter(a -> a.getEvento() != null && a.getEvento().getId().equals(eventoId)).toList();

		long totalSesiones = registrosUsuario.size();
		long asistenciasConfirmadas = registrosUsuario.stream().filter(a -> Boolean.TRUE.equals(a.getAsistio()))
				.count();

	
		if (totalSesiones == 0) {
			List<Agenda> agendas = repoAgenda.findByEventoId(eventoId);
			for (Agenda ag : agendas) {
				if (!"CANCELADO".equalsIgnoreCase(ag.getEstadoDisponibilidad())) {
					if (ag.getFechaInicio() != null && ag.getFechaFin() != null) {
						long dias = ChronoUnit.DAYS.between(ag.getFechaInicio(), ag.getFechaFin()) + 1;
						totalSesiones += Math.max(dias, 1);
					} else {
						totalSesiones += 1;
					}
				}
			}
		}

		if (totalSesiones == 0) {
			return 0.0;
		}

		double porcentaje = (asistenciasConfirmadas * 100.0) / totalSesiones;
		return Math.min(100.0, Math.round(porcentaje * 10.0) / 10.0);
	}

	@Override
	public Map<String, Object> evaluarElegibilidad(Integer usuarioId, Integer eventoId) {
		Map<String, Object> resultado = new HashMap<>();
		Eventos evento = repoEventos.findById(eventoId).orElse(null);
		if (evento == null) {
			resultado.put("cumple", false);
			resultado.put("porcentajeReal", 0.0);
			resultado.put("porcentajeRequerido", 100);
			return resultado;
		}

		int requerido = (evento.getPorcentajeAsistenciaMinimo() != null) ? evento.getPorcentajeAsistenciaMinimo() : 80;
		double real = calcularPorcentajeAsistencia(usuarioId, eventoId);

		resultado.put("cumple", real >= requerido);
		resultado.put("porcentajeReal", real);
		resultado.put("porcentajeRequerido", requerido);
		return resultado;
	}

	@Override
	@Transactional
	public Constancia emitirSiCumple(Integer usuarioId, Integer eventoId) {
		Optional<Constancia> existente = repoConstancia.findByEstudianteIdAndEventoId(usuarioId, eventoId);
		if (existente.isPresent()) {
			return existente.get();
		}

		Map<String, Object> eval = evaluarElegibilidad(usuarioId, eventoId);
		if (!Boolean.TRUE.equals(eval.get("cumple"))) {
			return null;
		}

		Usuario usuario = repoUsuario.findById(usuarioId).orElse(null);
		Eventos evento = repoEventos.findById(eventoId).orElse(null);
		if (usuario == null || evento == null) {
			return null;
		}

		String folio = "EV-ITCH-" + LocalDate.now().getYear() + "-"
				+ String.format("%04d", (int) (repoConstancia.count() + 1)) + "-"
				+ UUID.randomUUID().toString().substring(0, 4).toUpperCase();

		Constancia nueva = new Constancia();
		nueva.setEstudiante(usuario);
		nueva.setEvento(evento);
		nueva.setFolioUnico(folio);
		nueva.setFechaEmision(LocalDateTime.now());
		nueva.setPlantillaUsada("OFICIAL_ITCH_2026");
		nueva.setUrlDocumentoPDF("/constancias/pdf/" + eventoId);

		return repoConstancia.save(nueva);
	}

	@Override
	public byte[] generarPdfBytes(Constancia constancia) throws Exception {
		Usuario participante = constancia.getEstudiante();
		Eventos evento = constancia.getEvento();
		Agenda agenda = repoAgenda.findFirstByEventoIdOrderByFechaInicioAscHoraInicioAsc(evento.getId());
		double porcentaje = calcularPorcentajeAsistencia(participante.getId(), evento.getId());

		ByteArrayOutputStream baos = new ByteArrayOutputStream();
		Document document = new Document(PageSize.LETTER, 50, 50, 35, 35);
		PdfWriter.getInstance(document, baos);
		document.open();

		// Fuentes institucionales
		Font fontInst = new Font(Font.HELVETICA, 9, Font.BOLD, new Color(30, 41, 59));
		Font fontSub = new Font(Font.HELVETICA, 8, Font.NORMAL, new Color(71, 85, 105));
		Font fontMetaBold = new Font(Font.HELVETICA, 9, Font.BOLD, Color.BLACK);
		Font fontMeta = new Font(Font.HELVETICA, 9, Font.NORMAL, Color.BLACK);
		Font fontBody = new Font(Font.HELVETICA, 11, Font.NORMAL, Color.BLACK);
		Font fontBodyBold = new Font(Font.HELVETICA, 11, Font.BOLD, Color.BLACK);
		Font fontNombre = new Font(Font.HELVETICA, 13, Font.BOLD, new Color(15, 23, 42));
		Font fontLema = new Font(Font.HELVETICA, 9, Font.ITALIC, new Color(71, 85, 105));
		Font fontFooter = new Font(Font.HELVETICA, 7, Font.NORMAL, new Color(100, 116, 139));
		Font fontHash = new Font(Font.COURIER, 6, Font.NORMAL, new Color(100, 116, 139));

		Image imgSuperior = cargarBanner("static/images/constancia/logo_posterior", 512f, 65f);
		if (imgSuperior != null) {
			imgSuperior.setAlignment(Element.ALIGN_CENTER);
			document.add(imgSuperior);
		} else {
			Paragraph pFallbackSup = new Paragraph(
					"EDUCACIÓN — TECNOLÓGICO NACIONAL DE MÉXICO\nINSTITUTO TECNOLÓGICO DE CHILPANCINGO", fontInst);
			pFallbackSup.setAlignment(Element.ALIGN_CENTER);
			document.add(pFallbackSup);
		}
		document.add(new Paragraph(" "));

		PdfPTable metaTable = new PdfPTable(2);
		metaTable.setWidthPercentage(58);
		metaTable.setHorizontalAlignment(Element.ALIGN_RIGHT);
		metaTable.setWidths(new float[] { 38f, 62f });

		agregarFilaMeta(metaTable, "DEPENDENCIA:", "GESTIÓN DE EVENTOS ITCH", fontMetaBold, fontMeta);
		agregarFilaMeta(metaTable, "FOLIO:", constancia.getFolioUnico(), fontMetaBold, fontMeta);
		agregarFilaMeta(metaTable, "EXPEDIENTE:", participante.getNumeroControl(), fontMetaBold, fontMeta);
		agregarFilaMeta(metaTable, "ASUNTO:", "CONSTANCIA DE PARTICIPACIÓN", fontMetaBold, fontMetaBold);

		document.add(metaTable);
		document.add(new Paragraph("\n"));

		Paragraph pDestinatario = new Paragraph("A QUIEN CORRESPONDA:", fontBodyBold);
		pDestinatario.setSpacingAfter(14);
		document.add(pDestinatario);

		String rolTexto = (participante.getTipoUsuario() != null)
				? participante.getTipoUsuario().getNombre().toLowerCase()
				: "participante";

		Paragraph pIntro = new Paragraph();
		pIntro.setAlignment(Element.ALIGN_JUSTIFIED);
		pIntro.setLeading(18f);
		pIntro.add(new Chunk(
				"La Coordinación de Eventos Institucionales del Instituto Tecnológico de Chilpancingo con clave de centro de trabajo ",
				fontBody));
		pIntro.add(new Chunk("12DIT0002E", fontBodyBold));
		pIntro.add(new Chunk(", hace constar que el(la) C.", fontBody));
		document.add(pIntro);

		// Nombre completo del participante
		Paragraph pNombre = new Paragraph(participante.getNombreCompleto().toUpperCase(), fontNombre);
		pNombre.setAlignment(Element.ALIGN_CENTER);
		pNombre.setSpacingBefore(14);
		pNombre.setSpacingAfter(14);
		document.add(pNombre);

		// Detalles del evento
		DateTimeFormatter fmtFecha = DateTimeFormatter.ofPattern("dd 'de' MMMM 'de' yyyy",
				Locale.forLanguageTag("es-MX"));
		String textoFechas = "en las fechas programadas";
		if (agenda != null && agenda.getFechaInicio() != null) {
			if (agenda.getFechaFin() != null && !agenda.getFechaFin().equals(agenda.getFechaInicio())) {
				textoFechas = "del " + agenda.getFechaInicio().format(fmtFecha) + " al "
						+ agenda.getFechaFin().format(fmtFecha);
			} else {
				textoFechas = "el día " + agenda.getFechaInicio().format(fmtFecha);
			}
		}

		String nombreEspacio = (evento.getEspacio() != null) ? evento.getEspacio().getNombre()
				: "las instalaciones del Instituto";
		String nombreCategoria = (evento.getCategoria() != null) ? evento.getCategoria().getNombre()
				: "Académico / Institucional";

		Paragraph pEvento = new Paragraph();
		pEvento.setAlignment(Element.ALIGN_JUSTIFIED);
		pEvento.setLeading(18f);
		pEvento.add(new Chunk("con matrícula / identificador ", fontBody));
		pEvento.add(new Chunk(participante.getNumeroControl(), fontBodyBold));
		pEvento.add(new Chunk(" y calidad de ", fontBody));
		pEvento.add(new Chunk(rolTexto.toUpperCase(), fontBodyBold));
		pEvento.add(new Chunk(", participó satisfactoriamente en el evento ", fontBody));
		pEvento.add(new Chunk("\"" + evento.getTitulo().toUpperCase() + "\"", fontBodyBold));
		pEvento.add(new Chunk(" (Categoría: " + nombreCategoria + "), realizado en ", fontBody));
		pEvento.add(new Chunk(nombreEspacio, fontBodyBold));
		pEvento.add(new Chunk(" " + textoFechas + ", acreditando un ", fontBody));
		pEvento.add(new Chunk(porcentaje + "% de asistencia", fontBodyBold));
		pEvento.add(new Chunk(" conforme a los criterios establecidos para dicho evento.", fontBody));
		pEvento.setSpacingAfter(14);
		document.add(pEvento);

		String fechaHoyTexto = LocalDate.now().format(fmtFecha);
		Paragraph pCierre = new Paragraph();
		pCierre.setAlignment(Element.ALIGN_JUSTIFIED);
		pCierre.setLeading(18f);
		pCierre.add(new Chunk(
				"A petición del interesado(a) y para los fines académicos y curriculares a que haya lugar, se extiende la presente en la ciudad de Chilpancingo, Guerrero a ",
				fontBody));
		pCierre.add(new Chunk(fechaHoyTexto + ".", fontBodyBold));
		pCierre.setSpacingAfter(24);
		document.add(pCierre);

		Paragraph pAtte = new Paragraph("A T E N T A M E N T E", fontBodyBold);
		pAtte.setSpacingAfter(2);
		document.add(pAtte);

		Paragraph pLema = new Paragraph("\"Crear Tecnología es Forjar Libertad\"", fontLema);
		pLema.setSpacingAfter(32);
		document.add(pLema);

		Paragraph pFirma = new Paragraph("COORDINACIÓN DE EVENTOS INSTITUCIONALES\n", fontBodyBold);
		pFirma.add(new Chunk("INSTITUTO TECNOLÓGICO DE CHILPANCINGO", fontSub));
		pFirma.setSpacingAfter(18);
		document.add(pFirma);

		PdfPTable qrTable = new PdfPTable(2);
		qrTable.setWidthPercentage(100);
		qrTable.setWidths(new float[] { 18f, 82f });

		String contenidoQR = "CONSTANCIA-ITCH|FOLIO:" + constancia.getFolioUnico() + "|ID:"
				+ participante.getNumeroControl() + "|EVENTO:" + evento.getTitulo() + "|ASISTENCIA:" + porcentaje + "%";

		Image qrImg = generarImagenQR(contenidoQR, 75, 75);
		PdfPCell cellQr = new PdfPCell();
		cellQr.setBorder(Rectangle.NO_BORDER);
		if (qrImg != null) {
			cellQr.addElement(qrImg);
		}
		qrTable.addCell(cellQr);

		String cadenaDigital = Base64.getEncoder().encodeToString(contenidoQR.getBytes());
		PdfPCell cellHash = new PdfPCell();
		cellHash.setBorder(Rectangle.NO_BORDER);
		cellHash.setVerticalAlignment(Element.ALIGN_MIDDLE);
		Paragraph pSello = new Paragraph("Cadena de Verificación Digital EventoITCH:\n", fontMetaBold);
		pSello.add(new Chunk(cadenaDigital, fontHash));
		cellHash.addElement(pSello);
		qrTable.addCell(cellHash);

		document.add(qrTable);
		document.add(new Paragraph(" "));

		Image imgInferior = cargarBanner("static/images/constancia/logo_inferior", 512f, 65f);
		if (imgInferior != null) {
			imgInferior.setAlignment(Element.ALIGN_CENTER);
			document.add(imgInferior);
		} else {
			Paragraph pDir = new Paragraph(
					"Av. José Francisco Ruiz Massieu No. 5, Colonia Villa Moderna, Chilpancingo de los Bravo, Guerrero. México.\n"
							+ "Tel. (747) 45 4 1300, Ext. 1331 | http://chilpancingo.tecnm.mx/",
					fontFooter);
			pDir.setAlignment(Element.ALIGN_CENTER);
			document.add(pDir);
		}

		document.close();
		return baos.toByteArray();
	}

	private void agregarFilaMeta(PdfPTable table, String etiqueta, String valor, Font fBold, Font fNormal) {
		PdfPCell c1 = new PdfPCell(new Phrase(etiqueta, fBold));
		c1.setBorder(Rectangle.NO_BORDER);
		c1.setPadding(2);
		table.addCell(c1);

		PdfPCell c2 = new PdfPCell(new Phrase(valor, fNormal));
		c2.setBorder(Rectangle.NO_BORDER);
		c2.setPadding(2);
		table.addCell(c2);
	}

	private Image cargarBanner(String rutaSinExtension, float maxW, float maxH) {
		String[] extensiones = { ".png", ".jpg", ".jpeg" };
		for (String ext : extensiones) {
			try {
				ClassPathResource res = new ClassPathResource(rutaSinExtension + ext);
				if (res.exists()) {
					try (InputStream is = res.getInputStream()) {
						Image img = Image.getInstance(is.readAllBytes());
						img.scaleToFit(maxW, maxH);
						return img;
					}
				}
			} catch (Exception ignored) {
			}
		}
		return null;
	}

	private Image generarImagenQR(String texto, int width, int height) {
		try {
			QRCodeWriter writer = new QRCodeWriter();
			BitMatrix matrix = writer.encode(texto, BarcodeFormat.QR_CODE, width, height);
			ByteArrayOutputStream pngOut = new ByteArrayOutputStream();
			MatrixToImageWriter.writeToStream(matrix, "PNG", pngOut);
			return Image.getInstance(pngOut.toByteArray());
		} catch (Exception e) {
			return null;
		}
	}
}