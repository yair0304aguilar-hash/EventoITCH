package aguilar.itch.service;

import java.util.List;

import aguilar.itch.model.CodigoQR;
import aguilar.itch.model.Inscripcion;

public interface ICodigoQRService {
	List<CodigoQR> buscarTodos();

	CodigoQR buscarPorId(Integer id);

	String generarQR(CodigoQR codigoQR);

	String validarYUsarQR(String codigoHash);

	void eliminar(Integer id);

	List<CodigoQR> buscarPorTexto(String query);

	List<CodigoQR> buscarPorEstadoUso(Boolean fueUsado);

	void generarQRParaInscripcion(Inscripcion inscripcion);

	void eliminarPorInscripcionId(Integer inscripcionId);
}
