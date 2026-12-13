package aguilar.itch.service;

import java.util.List;
import aguilar.itch.model.Categoria;

public interface ICategoriaService {
	List<Categoria> buscarTodasCategoria();

	public Categoria buscarCategoriaPorId(Integer idCategoria);

	List<Categoria> buscarPorNombre(String nombre);

	List<Categoria> buscarPorLetra(String prefijo);

	void guardarCategoria(Categoria categoria);

	void eliminarCategoria(Integer idCategoria);

	List<Categoria> buscarPorIdONombre(String query);
}