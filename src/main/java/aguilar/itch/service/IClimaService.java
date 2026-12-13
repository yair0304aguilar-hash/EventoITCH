package aguilar.itch.service;

import java.util.List;
import aguilar.itch.model.Clima;

public interface IClimaService {
	List<Clima> buscarTodos();

	Clima buscarPorId(Integer id);

	Clima consultarPronosticoEvento(Integer eventoId, String ciudad, Double latitud, Double longitud);

	String tomarDecisionRiesgo(Integer climaId, String decision, Integer nuevoEspacioId);

	void eliminar(Integer id);
}