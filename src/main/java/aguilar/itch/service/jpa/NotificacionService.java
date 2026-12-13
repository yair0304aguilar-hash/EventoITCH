package aguilar.itch.service.jpa;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import aguilar.itch.model.Inscripcion;
import aguilar.itch.model.Notificacion;
import aguilar.itch.repositorio.InscripcionRepository;
import aguilar.itch.repositorio.NotificacionRepository;
import aguilar.itch.service.INotificacionService;

@Service
public class NotificacionService implements INotificacionService {

	@Autowired
	private NotificacionRepository repoNotificacion;

	@Autowired
	private InscripcionRepository repoInscripcion;

	@Override
	public List<Notificacion> buscarTodas() {
		return repoNotificacion.findAllByOrderByFechaEnvioDesc();
	}

	@Override
	public Notificacion buscarPorId(Integer id) {
		Optional<Notificacion> optional = repoNotificacion.findById(id);
		return optional.orElse(null);
	}

	@Override
	@Transactional
	public String guardarNotificacion(Notificacion notificacion) {
		if (notificacion.getUsuario() == null || notificacion.getUsuario().trim().isEmpty()) {
			return "ERROR: Debes especificar el destinatario (usuario/correo).";
		}

		if (notificacion.getId() == null) {
			notificacion.setUsuario(notificacion.getUsuario().trim());
			notificacion.setFechaEnvio(LocalDateTime.now());
			if (notificacion.getLeido() == null) {
				notificacion.setLeido(false);
			}
			if (notificacion.getTipo() == null || notificacion.getTipo().isEmpty()) {
				notificacion.setTipo("SISTEMA");
			}

			repoNotificacion.save(notificacion);

			if ("EMAIL".equals(notificacion.getTipo())) {
				procesarEnvioEmailSimuladoOReal(notificacion);
				return "OK: Notificación registrada y enviada por EMAIL a " + notificacion.getUsuario() + ".";
			}

			return "OK: Notificación del SISTEMA registrada para " + notificacion.getUsuario() + ".";
		} else {
			Notificacion existente = buscarPorId(notificacion.getId());
			if (existente != null) {
				existente.setUsuario(notificacion.getUsuario().trim());
				existente.setTitulo(notificacion.getTitulo());
				existente.setMensaje(notificacion.getMensaje());
				existente.setTipo(notificacion.getTipo());
				existente.setLeido(notificacion.getLeido() != null ? notificacion.getLeido() : false);
				repoNotificacion.save(existente);
			}
			return "OK: Notificación actualizada correctamente.";
		}
	}

	@Override
	@Transactional
	public void enviarAlertaAutomatica(String usuario, String titulo, String mensaje, String tipo) {
		if (usuario == null || usuario.trim().isEmpty()) {
			return;
		}
		Notificacion notif = new Notificacion();
		notif.setUsuario(usuario.trim());
		notif.setTitulo(titulo);
		notif.setMensaje(mensaje);
		notif.setTipo(tipo != null ? tipo : "SISTEMA");
		notif.setFechaEnvio(LocalDateTime.now());
		notif.setLeido(false);

		repoNotificacion.save(notif);

		if ("EMAIL".equals(notif.getTipo())) {
			procesarEnvioEmailSimuladoOReal(notif);
		}
	}

	@Override
	@Transactional
	public int notificarInscritosEvento(Integer eventoId, String titulo, String mensaje, String tipo) {
		List<Inscripcion> inscripciones = repoInscripcion.findAll();
		int enviados = 0;

		for (Inscripcion ins : inscripciones) {
			if (ins.getEvento() != null && ins.getEvento().getId().equals(eventoId)
					&& !"CANCELADO".equals(ins.getEstado()) && ins.getUsuario() != null) {
				enviarAlertaAutomatica(ins.getUsuario().getNombreCompleto(), titulo, mensaje, tipo);
				enviados++;
			}
		}
		return enviados;
	}

	@Override
	@Transactional
	public String marcarComoLeida(Integer id) {
		Notificacion notif = buscarPorId(id);
		if (notif == null) {
			return "ERROR: No se encontró la notificación.";
		}
		notif.setLeido(true);
		repoNotificacion.save(notif);
		return "OK: Notificación marcada como leída.";
	}

	@Override
	@Transactional
	public void eliminar(Integer id) {
		repoNotificacion.deleteById(id);
	}

	@Override
	public List<Notificacion> buscarPorTexto(String query) {
		return repoNotificacion.findByUsuarioContainingIgnoreCaseOrTituloContainingIgnoreCase(query, query);
	}

	@Override
	public List<Notificacion> buscarPorTipo(String tipo) {
		return repoNotificacion.findByTipo(tipo);
	}

	@Override
	public long contarNoLeidas() {
		return repoNotificacion.countByLeidoFalse();
	}

	private void procesarEnvioEmailSimuladoOReal(Notificacion notif) {
		System.out.println("[EMAIL DISPATCH] Para: " + notif.getUsuario() + " | Asunto: " + notif.getTitulo()
				+ " | Mensaje: " + notif.getMensaje());
	}
}