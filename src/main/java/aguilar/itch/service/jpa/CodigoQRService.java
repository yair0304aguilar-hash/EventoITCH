package aguilar.itch.service.jpa;

import java.io.ByteArrayOutputStream;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Base64;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.google.zxing.BarcodeFormat;
import com.google.zxing.client.j2se.MatrixToImageWriter;
import com.google.zxing.common.BitMatrix;
import com.google.zxing.qrcode.QRCodeWriter;

import aguilar.itch.model.Agenda;
import aguilar.itch.model.Asistencia;
import aguilar.itch.model.CodigoQR;
import aguilar.itch.model.Inscripcion;
import aguilar.itch.repositorio.CodigoQRRepository;
import aguilar.itch.repositorio.agendaRepository;
import aguilar.itch.service.IAsistenciaService;
import aguilar.itch.service.ICodigoQRService;
import aguilar.itch.service.IInscripcionService;

@Service
public class CodigoQRService implements ICodigoQRService {

	@Autowired
	private CodigoQRRepository repoQR;

	@Autowired
	private IInscripcionService inscripcionService;

	@Autowired
	private IAsistenciaService asistenciaService;

	@Autowired
	private agendaRepository repoAgenda;

	@Override
	public List<CodigoQR> buscarTodos() {
		return repoQR.findAll();
	}

	@Override
	public CodigoQR buscarPorId(Integer id) {
		Optional<CodigoQR> optional = repoQR.findById(id);
		return optional.orElse(null);
	}

	private String obtenerNombreParticipante(Inscripcion inscripcion) {
		if (inscripcion != null && inscripcion.getUsuario() != null) {
			return inscripcion.getUsuario().getNombreCompleto();
		}
		return "Participante";
	}

	@Override
	@Transactional
	public String generarQR(CodigoQR codigoQR) {
		Inscripcion inscripcion = inscripcionService.buscarPorId(codigoQR.getInscripcion().getId());
		if (inscripcion == null) {
			return "ERROR: La inscripción seleccionada no existe.";
		}

		if (!"INSCRITO".equals(inscripcion.getEstado())) {
			return "ERROR: Solo se pueden generar códigos QR para inscripciones confirmadas (INSCRITO).";
		}

		if (codigoQR.getId() == null) {
			if (repoQR.existsByInscripcionId(inscripcion.getId())) {
				return "ERROR: Ya existe un código QR generado para esta inscripción.";
			}

			try {
				String nombreParticipante = obtenerNombreParticipante(inscripcion);
				String semilla = inscripcion.getId() + "-" + nombreParticipante + "-" + UUID.randomUUID();
				String hash = generarHashSHA256(semilla);
				String imagenBase64 = generarImagenQRBase64(hash, 250, 250);

				codigoQR.setInscripcion(inscripcion);
				codigoQR.setCodigoHash(hash);
				codigoQR.setQrImagenBase64Url(imagenBase64);
				codigoQR.setFechaGeneracion(LocalDateTime.now());

				if (codigoQR.getFechaExpiracion() == null) {
					Agenda agendaEvento = repoAgenda
							.findFirstByEventoIdOrderByFechaFinDescHoraFinDesc(inscripcion.getEvento().getId());
					if (agendaEvento != null && agendaEvento.getFechaFin() != null
							&& agendaEvento.getHoraFin() != null) {
						codigoQR.setFechaExpiracion(
								LocalDateTime.of(agendaEvento.getFechaFin(), agendaEvento.getHoraFin()));
					} else {
						codigoQR.setFechaExpiracion(LocalDateTime.now().plusDays(7));
					}
				}

				codigoQR.setFueUsado(false);
				repoQR.save(codigoQR);

				return "OK: Código QR generado y cifrado exitosamente para " + nombreParticipante + ".";
			} catch (Exception e) {
				return "ERROR: No se pudo generar la imagen QR (" + e.getMessage() + ").";
			}
		} else {
			CodigoQR existente = buscarPorId(codigoQR.getId());
			if (existente != null) {
				if (codigoQR.getFechaExpiracion() != null) {
					existente.setFechaExpiracion(codigoQR.getFechaExpiracion());
				}
				existente.setFueUsado(codigoQR.getFueUsado() != null ? codigoQR.getFueUsado() : false);
				repoQR.save(existente);
			}
			return "OK: Código QR actualizado correctamente.";
		}
	}

	@Override
	@Transactional
	public String validarYUsarQR(String codigoHash) {
		if (codigoHash == null || codigoHash.trim().isEmpty()) {
			return "ERROR: Debes ingresar o escanear un código Hash válido.";
		}

		Optional<CodigoQR> optQR = repoQR.findByCodigoHash(codigoHash.trim());
		if (optQR.isEmpty()) {
			return "ERROR: Código QR inválido o no registrado en el sistema.";
		}

		CodigoQR qr = optQR.get();
		LocalDateTime ahora = LocalDateTime.now();

		if (Boolean.TRUE.equals(qr.getFueUsado())) {
			return "ERROR: Este código QR ya completó todos los días del evento o ya fue cerrado.";
		}

		if (qr.getFechaExpiracion() != null && ahora.isAfter(qr.getFechaExpiracion())) {
			qr.setFueUsado(true);
			repoQR.save(qr);
			return "ERROR: Este código QR ha expirado porque el evento ya finalizó.";
		}

		Asistencia asistencia = new Asistencia();
		asistencia.setInscripcion(qr.getInscripcion());
		asistencia.setMetodoValidacion("QR");
		asistencia.setAsistio(true);

		String resultadoAsistencia = asistenciaService.registrarAsistencia(asistencia);
		if (resultadoAsistencia.startsWith("ERROR:")) {
			return resultadoAsistencia;
		}

		boolean esUltimoDia = true;
		if (qr.getFechaExpiracion() != null) {
			LocalDate hoy = LocalDate.now();
			LocalDate fechaFinEvento = qr.getFechaExpiracion().toLocalDate();
			esUltimoDia = !hoy.isBefore(fechaFinEvento);
		}

		String nombreParticipante = obtenerNombreParticipante(qr.getInscripcion());

		if (esUltimoDia) {
			qr.setFueUsado(true);
			repoQR.save(qr);
			return "OK: Acceso verificado (Último día). Asistencia registrada para " + nombreParticipante + ".";
		} else {
			return "OK: Acceso verificado para hoy. Este mismo QR seguirá activo para los demás días del evento ("
					+ nombreParticipante + ").";
		}
	}

	private String generarHashSHA256(String texto) throws Exception {
		MessageDigest digest = MessageDigest.getInstance("SHA-256");
		byte[] encodedHash = digest.digest(texto.getBytes(StandardCharsets.UTF_8));
		StringBuilder hexString = new StringBuilder(2 * encodedHash.length);
		for (byte b : encodedHash) {
			String hex = Integer.toHexString(0xff & b);
			if (hex.length() == 1) {
				hexString.append('0');
			}
			hexString.append(hex);
		}
		return hexString.toString();
	}

	private String generarImagenQRBase64(String contenido, int ancho, int alto) throws Exception {
		QRCodeWriter qrCodeWriter = new QRCodeWriter();
		BitMatrix bitMatrix = qrCodeWriter.encode(contenido, BarcodeFormat.QR_CODE, ancho, alto);
		ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
		MatrixToImageWriter.writeToStream(bitMatrix, "PNG", outputStream);
		String base64 = Base64.getEncoder().encodeToString(outputStream.toByteArray());
		return "data:image/png;base64," + base64;
	}

	@Override
	public void eliminar(Integer id) {
		repoQR.deleteById(id);
	}

	@Override
	public List<CodigoQR> buscarPorTexto(String query) {
		String q = query.toLowerCase();
		return repoQR.findAll().stream()
				.filter(qr -> qr.getInscripcion() != null && ((qr.getInscripcion().getUsuario() != null && (qr
						.getInscripcion().getUsuario().getNombreCompleto().toLowerCase().contains(q)
						|| (qr.getInscripcion().getUsuario().getNumeroControl() != null
								&& qr.getInscripcion().getUsuario().getNumeroControl().toLowerCase().contains(q))))
						|| (qr.getInscripcion().getEvento() != null
								&& qr.getInscripcion().getEvento().getTitulo().toLowerCase().contains(q))))
				.toList();
	}

	@Override
	public List<CodigoQR> buscarPorEstadoUso(Boolean fueUsado) {
		return repoQR.findByFueUsado(fueUsado);
	}

	@Override
	@Transactional
	public void generarQRParaInscripcion(Inscripcion inscripcion) {
		if (inscripcion == null || !"INSCRITO".equals(inscripcion.getEstado())) {
			return;
		}
		if (repoQR.existsByInscripcionId(inscripcion.getId())) {
			return;
		}

		try {
			String nombreParticipante = obtenerNombreParticipante(inscripcion);
			String semilla = inscripcion.getId() + "-" + nombreParticipante + "-" + UUID.randomUUID();
			String hash = generarHashSHA256(semilla);
			String imagenBase64 = generarImagenQRBase64(hash, 250, 250);

			CodigoQR nuevoQR = new CodigoQR();
			nuevoQR.setInscripcion(inscripcion);
			nuevoQR.setCodigoHash(hash);
			nuevoQR.setQrImagenBase64Url(imagenBase64);
			nuevoQR.setFechaGeneracion(LocalDateTime.now());

			Agenda agendaEvento = repoAgenda
					.findFirstByEventoIdOrderByFechaFinDescHoraFinDesc(inscripcion.getEvento().getId());
			if (agendaEvento != null && agendaEvento.getFechaFin() != null && agendaEvento.getHoraFin() != null) {
				nuevoQR.setFechaExpiracion(LocalDateTime.of(agendaEvento.getFechaFin(), agendaEvento.getHoraFin()));
			} else {
				nuevoQR.setFechaExpiracion(LocalDateTime.now().plusDays(7));
			}

			nuevoQR.setFueUsado(false);
			repoQR.save(nuevoQR);
		} catch (Exception e) {
			System.err.println("Error al autogenerar QR: " + e.getMessage());
		}
	}

	@Override
	@Transactional
	public void eliminarPorInscripcionId(Integer inscripcionId) {
		repoQR.findByInscripcionId(inscripcionId).ifPresent(qr -> repoQR.delete(qr));
	}
}