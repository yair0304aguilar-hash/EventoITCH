package aguilar.itch.service;

import java.util.List;
import aguilar.itch.model.Usuario;

public interface IUsuarioService {
	List<Usuario> buscarTodos();

	List<Usuario> buscarActivos();

	List<Usuario> buscarEstudiantesActivos();

	Usuario buscarPorId(Integer id);

	String guardar(Usuario usuario);

	void eliminarLogico(Integer id);

	List<Usuario> buscarPorTexto(String query);
}