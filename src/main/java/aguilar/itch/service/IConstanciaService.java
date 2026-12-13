package aguilar.itch.service;

import java.util.List;
import java.util.Map;
import aguilar.itch.model.Constancia;

public interface IConstanciaService {
	List<Constancia> buscarTodas();

	List<Constancia> buscarPorUsuario(Integer usuarioId);

	Constancia buscarPorId(Integer id);

	double calcularPorcentajeAsistencia(Integer usuarioId, Integer eventoId);

	Map<String, Object> evaluarElegibilidad(Integer usuarioId, Integer eventoId);

	Constancia emitirSiCumple(Integer usuarioId, Integer eventoId);

	byte[] generarPdfBytes(Constancia constancia) throws Exception;
}