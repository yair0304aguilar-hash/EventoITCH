package aguilar.itch.service;

import java.util.List;
import aguilar.itch.model.TipoUsuario;

public interface ITipoUsuarioService {
	List<TipoUsuario> buscarTodos();

	List<TipoUsuario> buscarActivos();

	TipoUsuario buscarPorId(Integer id);

	TipoUsuario buscarPorNombre(String nombre);

	String guardar(TipoUsuario tipoUsuario);

	void eliminarLogico(Integer id);
}