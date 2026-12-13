package aguilar.itch.service.jpa;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Lazy;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import aguilar.itch.model.Eventos;
import aguilar.itch.model.Inscripcion;
import aguilar.itch.model.Usuario;
import aguilar.itch.repositorio.InscripcionRepository;
import aguilar.itch.repositorio.agendaRepository;
import aguilar.itch.service.ICodigoQRService;
import aguilar.itch.service.IEventosService;
import aguilar.itch.service.IInscripcionService;
import aguilar.itch.service.INotificacionService;
import aguilar.itch.service.IUsuarioService;

@Service
public class InscripcionService implements IInscripcionService {

	@Autowired
	private InscripcionRepository repoInscripcion;

	@Autowired
	private IEventosService eventosService;

	@Autowired
	private IUsuarioService usuarioService;

	@Autowired
	@Lazy
	private ICodigoQRService qrService;

	@Autowired
	private agendaRepository repoAgenda;

	@Autowired
	private INotificacionService notificacionService;

	@Override
	public List<Inscripcion> buscarTodas() {
		return repoInscripcion.findAll();
	}

	@Override
	public Inscripcion buscarPorId(Integer id) {
		Optional<Inscripcion> optional = repoInscripcion.findById(id);
		return optional.orElse(null);
	}

	@Override
	@Transactional
	public String registrarInscripcion(Inscripcion inscripcion) {
		Eventos evento = eventosService.buscarPorId(inscripcion.getEvento().getId());
		if (evento == null) {
			return "ERROR: El evento seleccionado no existe.";
		}

		if (inscripcion.getUsuario() == null || inscripcion.getUsuario().getId() == null) {
			return "ERROR: Debes seleccionar un participante válido.";
		}

		Usuario usuario = usuarioService.buscarPorId(inscripcion.getUsuario().getId());
		if (usuario == null) {
			return "ERROR: El participante seleccionado no existe.";
		}

		if ("CANCELADO".equals(evento.getEstado()) || "FINALIZADO".equals(evento.getEstado())) {
			return "ERROR: No es posible inscribirse porque el evento está " + evento.getEstado() + ".";
		}

		if (!repoAgenda.existsByEventoId(evento.getId())) {
			return "ERROR: Este evento aún no tiene una agenda (fecha y horario) programada.";
		}

		boolean tieneAgendaVigente = repoAgenda.existsByEventoIdAndFechaFinGreaterThanEqual(evento.getId(),
				LocalDate.now());

		if (!tieneAgendaVigente) {
			return "ERROR: No es posible inscribirse porque la fecha del evento ya finalizó.";
		}

		if (inscripcion.getId() == null) {
			boolean yaRegistrado = repoInscripcion.findAll().stream()
					.anyMatch(i -> i.getEvento() != null && evento.getId().equals(i.getEvento().getId())
							&& i.getUsuario() != null && usuario.getId().equals(i.getUsuario().getId())
							&& !"CANCELADO".equals(i.getEstado()));
			if (yaRegistrado) {
				return "ERROR: El estudiante ya tiene un registro activo o en espera para este evento.";
			}

			inscripcion.setUsuario(usuario);
			inscripcion.setFechaInscripcion(LocalDateTime.now());
			inscripcion.setEvento(evento);

			int limiteCupos = evento.getCupoMaximo();
			long inscritosActuales = repoInscripcion.countByEventoIdAndEstado(evento.getId(), "INSCRITO");

			if (inscritosActuales < limiteCupos) {
				inscripcion.setEstado("INSCRITO");
				Inscripcion guardada = repoInscripcion.save(inscripcion);
				qrService.generarQRParaInscripcion(guardada);

				notificacionService.enviarAlertaAutomatica(usuario.getNombreCompleto(),
						"Inscripción confirmada: " + evento.getTitulo(),
						"Tu lugar está confirmado y tu código QR ya fue generado.", "SISTEMA");
				return "OK: Inscripción confirmada y Código QR generado (" + (inscritosActuales + 1) + "/" + limiteCupos
						+ " cupos ocupados).";
			} else {
				inscripcion.setEstado("EN_LISTA_ESPERA");
				repoInscripcion.save(inscripcion);
				notificacionService.enviarAlertaAutomatica(usuario.getNombreCompleto(),
						"En lista de espera: " + evento.getTitulo(),
						"Los cupos están llenos. Te avisaremos si se libera un lugar.", "SISTEMA");

				return "ESPERA: Cupos llenos (" + limiteCupos + "/" + limiteCupos
						+ "). El estudiante fue agregado a la LISTA DE ESPERA.";
			}
		} else {
			Inscripcion existente = buscarPorId(inscripcion.getId());
			if (existente != null) {
				String estadoAnterior = existente.getEstado();
				existente.setUsuario(usuario);
				existente.setEvento(evento);

				if ("INSCRITO".equals(estadoAnterior) && "CANCELADO".equals(inscripcion.getEstado())) {
					existente.setEstado("CANCELADO");
					repoInscripcion.save(existente);
					qrService.eliminarPorInscripcionId(existente.getId());

					String promovido = promoverSiguienteEnEspera(evento.getId());
					return "OK: Inscripción cancelada." + promovido;
				}

				if (!"INSCRITO".equals(estadoAnterior) && "INSCRITO".equals(inscripcion.getEstado())) {
					long inscritosActuales = repoInscripcion.countByEventoIdAndEstado(evento.getId(), "INSCRITO");
					if (inscritosActuales >= evento.getCupoMaximo()) {
						return "ERROR: No se puede cambiar a INSCRITO porque los cupos ya están llenos.";
					}
				}

				existente.setEstado(inscripcion.getEstado());
				Inscripcion actualizada = repoInscripcion.save(existente);

				if ("INSCRITO".equals(actualizada.getEstado())) {
					qrService.generarQRParaInscripcion(actualizada);
				} else {
					qrService.eliminarPorInscripcionId(actualizada.getId());
				}
			}
			return "OK: Registro de inscripción actualizado correctamente.";
		}
	}

	@Override
	@Transactional
	public String cancelarInscripcion(Integer idInscripcion) {
		Inscripcion inscripcion = buscarPorId(idInscripcion);
		if (inscripcion == null) {
			return "ERROR: No se encontró la inscripción.";
		}

		if ("CANCELADO".equals(inscripcion.getEstado())) {
			return "ERROR: Esta inscripción ya se encontraba cancelada.";
		}

		String nombreParticipante = (inscripcion.getUsuario() != null) ? inscripcion.getUsuario().getNombreCompleto()
				: "Participante";

		String estadoPrevio = inscripcion.getEstado();
		inscripcion.setEstado("CANCELADO");
		repoInscripcion.save(inscripcion);

		notificacionService.enviarAlertaAutomatica(nombreParticipante,
				"Inscripción cancelada: " + inscripcion.getEvento().getTitulo(), "Tu inscripción ha sido cancelada.",
				"SISTEMA");

		qrService.eliminarPorInscripcionId(inscripcion.getId());

		if ("INSCRITO".equals(estadoPrevio)) {
			String msgPromovido = promoverSiguienteEnEspera(inscripcion.getEvento().getId());
			return "Inscripción de " + nombreParticipante + " cancelada." + msgPromovido;
		}

		return "Registro en lista de espera de " + nombreParticipante + " cancelado.";
	}

	private String promoverSiguienteEnEspera(Integer eventoId) {
		Inscripcion siguiente = repoInscripcion.findFirstByEventoIdAndEstadoOrderByFechaInscripcionAscIdAsc(eventoId,
				"EN_LISTA_ESPERA");

		if (siguiente != null) {
			siguiente.setEstado("INSCRITO");
			Inscripcion promovida = repoInscripcion.save(siguiente);
			qrService.generarQRParaInscripcion(promovida);

			String nombrePromovido = (promovida.getUsuario() != null) ? promovida.getUsuario().getNombreCompleto()
					: "Participante";

			notificacionService.enviarAlertaAutomatica(nombrePromovido,
					"¡Cupo liberado en " + promovida.getEvento().getTitulo() + "!",
					"Pasaste de lista de espera a INSCRITO y se generó tu código QR.", "EMAIL");

			return " Se recorrió la fila: " + nombrePromovido
					+ " pasó de Lista de Espera a INSCRITO (y se generó su QR).";
		}
		return " No había estudiantes en lista de espera.";
	}

	@Override
	@Transactional
	public void eliminar(Integer id) {
		Inscripcion ins = buscarPorId(id);
		Integer eventoId = (ins != null && ins.getEvento() != null) ? ins.getEvento().getId() : null;
		boolean ocupabaCupo = (ins != null && "INSCRITO".equals(ins.getEstado()));

		qrService.eliminarPorInscripcionId(id);
		repoInscripcion.deleteById(id);

		if (ocupabaCupo && eventoId != null) {
			promoverSiguienteEnEspera(eventoId);
		}
	}

	@Override
	public long contarInscritosPorEvento(Integer eventoId) {
		return repoInscripcion.countByEventoIdAndEstado(eventoId, "INSCRITO");
	}

	@Override
	public List<Inscripcion> buscarPorTexto(String query) {
		String q = query.toLowerCase();
		return repoInscripcion.findAll().stream()
				.filter(i -> (i.getUsuario() != null && (i.getUsuario().getNombreCompleto().toLowerCase().contains(q)
						|| (i.getUsuario().getNumeroControl() != null
								&& i.getUsuario().getNumeroControl().toLowerCase().contains(q))))
						|| (i.getEvento() != null && i.getEvento().getTitulo().toLowerCase().contains(q)))
				.toList();
	}

	@Override
	public List<Inscripcion> buscarPorEstado(String estado) {
		return repoInscripcion.findByEstado(estado);
	}

	@Override
	@Transactional
	public String solicitarInscripcion(Integer eventoId, Integer usuarioId) {
		Eventos evento = eventosService.buscarPorId(eventoId);
		if (evento == null) {
			return "ERROR: El evento seleccionado no existe.";
		}

		Usuario usuario = usuarioService.buscarPorId(usuarioId);
		if (usuario == null) {
			return "ERROR: No se encontró el perfil del participante.";
		}

		if ("CANCELADO".equals(evento.getEstado()) || "FINALIZADO".equals(evento.getEstado())) {
			return "ERROR: No es posible solicitar inscripción porque el evento está " + evento.getEstado() + ".";
		}

		if (!repoAgenda.existsByEventoId(evento.getId())) {
			return "ERROR: Este evento aún no tiene fecha programada.";
		}

		if (!repoAgenda.existsByEventoIdAndFechaFinGreaterThanEqual(evento.getId(), LocalDate.now())) {
			return "ERROR: La fecha del evento ya finalizó.";
		}

		boolean yaRegistrado = repoInscripcion.existsByEventoIdAndUsuarioIdAndEstadoIn(evento.getId(), usuario.getId(),
				List.of("INSCRITO", "EN_LISTA_ESPERA", "SOLICITUD"));
		if (yaRegistrado) {
			return "ERROR: Ya tienes una solicitud pendiente o una inscripción activa en este evento.";
		}

		Inscripcion solicitud = new Inscripcion();
		solicitud.setUsuario(usuario);
		solicitud.setEvento(evento);
		solicitud.setFechaInscripcion(LocalDateTime.now());
		solicitud.setEstado("SOLICITUD");
		repoInscripcion.save(solicitud);

		notificacionService.enviarAlertaAutomatica(usuario.getNombreCompleto(),
				"Solicitud enviada: " + evento.getTitulo(),
				"Tu solicitud de inscripción está pendiente de aprobación por el Organizador o Administrador.",
				"SISTEMA");

		return "OK: Solicitud enviada correctamente para '" + evento.getTitulo()
				+ "'. Un organizador o administrador la revisará.";
	}

	@Override
	@Transactional
	public String aprobarSolicitud(Integer idInscripcion) {
		Inscripcion ins = buscarPorId(idInscripcion);
		if (ins == null || ins.getEvento() == null || ins.getUsuario() == null) {
			return "ERROR: No se encontró la solicitud de inscripción.";
		}

		if (!"SOLICITUD".equals(ins.getEstado())) {
			return "ERROR: Esta solicitud ya fue procesada anteriormente.";
		}

		Eventos evento = ins.getEvento();
		Usuario usuario = ins.getUsuario();
		long inscritosActuales = repoInscripcion.countByEventoIdAndEstado(evento.getId(), "INSCRITO");

		if (evento.getCupoMaximo() > 0 && inscritosActuales >= evento.getCupoMaximo()) {
			return "ERROR: No se puede aceptar la solicitud porque el evento '" + evento.getTitulo()
					+ "' ya alcanzó su cupo máximo (" + evento.getCupoMaximo() + " lugares).";
		}

		ins.setEstado("INSCRITO");
		Inscripcion aprobada = repoInscripcion.save(ins);

		qrService.generarQRParaInscripcion(aprobada);
		notificacionService.enviarAlertaAutomatica(usuario.getNombreCompleto(),
				"Solicitud aceptada: " + evento.getTitulo(),
				"Tu solicitud de inscripción fue aprobada y tu código QR ya está disponible.", "EMAIL");

		return "OK: Solicitud aceptada. " + usuario.getNombreCompleto() + " quedó inscrito en '" + evento.getTitulo()
				+ "' y se generó su código QR.";
	}

	@Override
	@Transactional
	public String rechazarSolicitud(Integer idInscripcion) {
		Inscripcion ins = buscarPorId(idInscripcion);
		if (ins == null || ins.getEvento() == null || ins.getUsuario() == null) {
			return "ERROR: No se encontró la solicitud de inscripción.";
		}

		ins.setEstado("RECHAZADO");
		repoInscripcion.save(ins);

		notificacionService.enviarAlertaAutomatica(ins.getUsuario().getNombreCompleto(),
				"Solicitud no aprobada: " + ins.getEvento().getTitulo(),
				"Tu solicitud de inscripción para este evento fue rechazada por la coordinación.", "SISTEMA");

		return "OK: Solicitud de " + ins.getUsuario().getNombreCompleto() + " rechazada correctamente.";
	}
}