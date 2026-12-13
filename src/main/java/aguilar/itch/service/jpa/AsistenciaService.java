package aguilar.itch.service.jpa;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import aguilar.itch.model.Agenda;
import aguilar.itch.model.Asistencia;
import aguilar.itch.model.Inscripcion;
import aguilar.itch.model.Usuario;
import aguilar.itch.repositorio.AsistenciaRepository;
import aguilar.itch.repositorio.agendaRepository;
import aguilar.itch.service.IAsistenciaService;
import aguilar.itch.service.IInscripcionService;

@Service
public class AsistenciaService implements IAsistenciaService {

	@Autowired
	private AsistenciaRepository repoAsistencia;

	@Autowired
	private IInscripcionService inscripcionService;

	@Autowired
	private agendaRepository repoAgenda;

	private boolean esUsuarioAdmin() {
		Authentication auth = SecurityContextHolder.getContext().getAuthentication();
		return auth != null && auth.getAuthorities().stream().anyMatch(a -> a.getAuthority().equals("ADMINISTRADOR"));
	}

	@Override
	public List<Asistencia> buscarTodas() {
		return repoAsistencia.findAllByOrderByFechaHoraEntradaDesc();
	}

	@Override
	public Asistencia buscarPorId(Integer id) {
		Optional<Asistencia> optional = repoAsistencia.findById(id);
		return optional.orElse(null);
	}

	@Override
	@Transactional
	public String registrarAsistencia(Asistencia asistencia) {
		boolean esAdmin = esUsuarioAdmin();

		if (asistencia.getId() == null) {
			Inscripcion inscripcion = inscripcionService.buscarPorId(asistencia.getInscripcion().getId());
			if (inscripcion == null) {
				return "ERROR: La inscripción seleccionada no existe.";
			}

			if (!"INSCRITO".equals(inscripcion.getEstado())) {
				return "ERROR: El participante no tiene estado INSCRITO (estado actual: " + inscripcion.getEstado()
						+ ").";
			}

			String validacionHorario = validarVentanaAsistencia(inscripcion.getEvento().getId(), esAdmin);
			if (!"OK".equals(validacionHorario)) {
				return validacionHorario;
			}

			Usuario usuarioInscrito = inscripcion.getUsuario();
			String nombreParticipante = (usuarioInscrito != null) ? usuarioInscrito.getNombreCompleto()
					: "Participante";

			LocalDateTime inicioHoy = LocalDate.now().atStartOfDay();
			LocalDateTime finHoy = LocalDate.now().atTime(23, 59, 59);

			Optional<Asistencia> registroHoyOpt = repoAsistencia
					.findFirstByInscripcionIdAndFechaHoraEntradaBetween(inscripcion.getId(), inicioHoy, finHoy);

			if (registroHoyOpt.isPresent()) {
				Asistencia registroHoy = registroHoyOpt.get();
				// Si ya tenía asistencia confirmada hoy, bloquear duplicado
				if (Boolean.TRUE.equals(registroHoy.getAsistio())) {
					return "ERROR: Este participante ya registró su asistencia el día de hoy.";
				}
				// Si tenía falta automática hoy, actualizarla a asistencia confirmada
				registroHoy.setAsistio(asistencia.getAsistio() != null ? asistencia.getAsistio() : true);
				registroHoy.setMetodoValidacion(
						asistencia.getMetodoValidacion() != null ? asistencia.getMetodoValidacion() : "QR");
				registroHoy.setFechaHoraEntrada(LocalDateTime.now());
				registroHoy.setUsuario(usuarioInscrito);
				registroHoy.setEstudiante(nombreParticipante);
				repoAsistencia.save(registroHoy);
				return "OK: Asistencia registrada correctamente para " + nombreParticipante + ".";
			}

			asistencia.setInscripcion(inscripcion);
			asistencia.setEvento(inscripcion.getEvento());
			asistencia.setEstudiante(nombreParticipante);
			asistencia.setUsuario(usuarioInscrito);
			asistencia.setFechaHoraEntrada(LocalDateTime.now());
			if (asistencia.getAsistio() == null) {
				asistencia.setAsistio(true);
			}

			repoAsistencia.save(asistencia);
			return "OK: Asistencia registrada correctamente para " + nombreParticipante + ".";
		} else {
			if (!esAdmin) {
				return "ERROR: Solo el Administrador tiene permiso para editar registros de asistencia.";
			}

			Asistencia existente = buscarPorId(asistencia.getId());
			if (existente != null) {
				existente.setMetodoValidacion(asistencia.getMetodoValidacion());
				existente.setAsistio(asistencia.getAsistio() != null ? asistencia.getAsistio() : false);
				repoAsistencia.save(existente);
			}
			return "OK: Registro de asistencia actualizado correctamente por el Administrador.";
		}
	}

	public String validarVentanaAsistencia(Integer eventoId, boolean esAdmin) {
		if (esAdmin) {
			return "OK";
		}

		LocalDate hoy = LocalDate.now();
		LocalTime ahora = LocalTime.now();

		List<Agenda> agendasHoy = repoAgenda
				.findByEventoIdAndFechaInicioLessThanEqualAndFechaFinGreaterThanEqual(eventoId, hoy, hoy);

		if (agendasHoy.isEmpty()) {
			return "ERROR: Solo se puede tomar asistencia en la fecha programada del evento (día actual).";
		}

		Agenda agendaActual = agendasHoy.get(0);
		LocalTime apertura = agendaActual.getHoraInicio().minusMinutes(30);
		LocalTime cierre = agendaActual.getHoraFin();

		if (ahora.isBefore(apertura)) {
			return "ERROR: El pase de asistencia aún no está abierto. Inicia a las " + apertura + " (30 min antes).";
		}

		if (ahora.isAfter(cierre)) {
			return "ERROR: El pase de asistencia ya cerró porque el evento finalizó a las " + cierre + ".";
		}

		return "OK";
	}

	@Override
	public void eliminar(Integer id) {
		repoAsistencia.deleteById(id);
	}

	@Override
	public List<Asistencia> buscarPorTexto(String query) {
		return repoAsistencia.findByUsuarioNombreContainingIgnoreCaseOrEventoTituloContainingIgnoreCase(query, query);
	}

	@Override
	public List<Asistencia> buscarPorMetodo(String metodo) {
		return repoAsistencia.findByMetodoValidacion(metodo);
	}
}