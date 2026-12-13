package aguilar.itch.service.jpa;

import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import aguilar.itch.model.Eventos;
import aguilar.itch.repositorio.eventoRepository;
import aguilar.itch.service.IEventosService;
import aguilar.itch.service.INotificacionService;

@Service
public class EventosService implements IEventosService {

	@Autowired
	private eventoRepository repoEvento;

	@Autowired
	private INotificacionService notificacionService;

	@Override
	public List<Eventos> buscarTodos() {
		return repoEvento.findAll();
	}

	@Override
	public Eventos buscarPorId(Integer idEvento) {
		Optional<Eventos> optional = repoEvento.findById(idEvento);
		if (optional.isPresent()) {
			return optional.get();
		}
		return null;
	}

	@Override
	@Transactional
	public void guardar(Eventos evento) {
		boolean esEdicion = (evento.getId() != null);
		String estadoAnterior = null;
		Integer espacioAnteriorId = null;

		if (esEdicion) {
			Eventos anterior = buscarPorId(evento.getId());
			if (anterior != null) {
				estadoAnterior = anterior.getEstado();
				espacioAnteriorId = (anterior.getEspacio() != null) ? anterior.getEspacio().getId() : null;
			}
		}

		Eventos guardado = repoEvento.save(evento);

		if (esEdicion) {
			// Si cambia el estado del evento se notifica
			if (estadoAnterior != null && !estadoAnterior.equals(guardado.getEstado())) {
				notificacionService.notificarInscritosEvento(guardado.getId(),
						"Aviso importante: " + guardado.getTitulo(),
						"El estado del evento cambió de " + estadoAnterior + " a: " + guardado.getEstado(), "EMAIL");
			}

			// Si cambia el espacio del evento 
			Integer nuevoEspacioId = (guardado.getEspacio() != null) ? guardado.getEspacio().getId() : null;
			if (espacioAnteriorId != null && nuevoEspacioId != null && !espacioAnteriorId.equals(nuevoEspacioId)) {
				notificacionService.notificarInscritosEvento(guardado.getId(),
						"Cambio de ubicación: " + guardado.getTitulo(),
						"La sede del evento ha cambiado. Consulta los detalles actualizados en el sistema.", "EMAIL");
			}
		}
	}

	@Override
	public void eliminar(Integer idEvento) {
		repoEvento.deleteById(idEvento);
	}

	@Override
	public List<Eventos> buscarPorMultiplesCriterios(String query) {
		try {
			Integer id = Integer.parseInt(query);
			Eventos evento = buscarPorId(id);
			if (evento != null) {
				return List.of(evento);
			}
			return List.of();
		} catch (NumberFormatException e) {
			return repoEvento.findByTituloContainingOrEspacioNombreContaining(query, query);
		}
	}

	@Override
	public List<Eventos> buscarEventosConAgenda() {
		return repoEvento.findEventosConAgendaActiva();
	}
}