package aguilar.itch.service;

import java.util.List;
import aguilar.itch.model.Asistencia;

public interface IAsistenciaService {
	List<Asistencia> buscarTodas();

	Asistencia buscarPorId(Integer id);

	String registrarAsistencia(Asistencia asistencia);

	void eliminar(Integer id);

	List<Asistencia> buscarPorTexto(String query);

	List<Asistencia> buscarPorMetodo(String metodo);
}