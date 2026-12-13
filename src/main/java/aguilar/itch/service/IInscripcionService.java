package aguilar.itch.service;

import java.util.List;

import org.springframework.context.annotation.Lazy;

import aguilar.itch.model.Inscripcion;

@Lazy
public interface IInscripcionService {
	List<Inscripcion> buscarTodas();

	Inscripcion buscarPorId(Integer id);

	String registrarInscripcion(Inscripcion inscripcion);

	String cancelarInscripcion(Integer idInscripcion);

	void eliminar(Integer id);

	long contarInscritosPorEvento(Integer eventoId);

	List<Inscripcion> buscarPorTexto(String query);

	List<Inscripcion> buscarPorEstado(String estado);

	String solicitarInscripcion(Integer eventoId, Integer usuarioId);

	String aprobarSolicitud(Integer idInscripcion);

	String rechazarSolicitud(Integer idInscripcion);
}
