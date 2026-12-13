package aguilar.itch.service;

import java.util.List;
import aguilar.itch.model.Eventos;

public interface IEventosService {
	List<Eventos> buscarTodos();

	Eventos buscarPorId(Integer idEvento);

	void guardar(Eventos evento);

	void eliminar(Integer idEvento);

	List<Eventos> buscarPorMultiplesCriterios(String query);

	List<Eventos> buscarEventosConAgenda();
	
}