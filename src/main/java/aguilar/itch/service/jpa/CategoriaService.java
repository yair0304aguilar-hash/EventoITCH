package aguilar.itch.service.jpa;

import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import aguilar.itch.repositorio.categoriaRepository;
import aguilar.itch.service.ICategoriaService;
import aguilar.itch.model.Categoria;

@Service
public class CategoriaService implements ICategoriaService {

	@Autowired
	private categoriaRepository repoCategoria;

	@Override
	public List<Categoria> buscarTodasCategoria() {
		return repoCategoria.findAll();
	}

	@Override
	public Categoria buscarCategoriaPorId(Integer idCategoria) {
		Optional<Categoria> optional = repoCategoria.findById(idCategoria);
		if (optional.isPresent())
			return optional.get();
		return null;
	}

	@Override
	public void guardarCategoria(Categoria categoria) {
		repoCategoria.save(categoria);
	}

	@Override
	public void eliminarCategoria(Integer idCategoria) {
		repoCategoria.deleteById(idCategoria);
	}

	@Override
	public List<Categoria> buscarPorNombre(String nombre) {
		return repoCategoria.findByNombreContaining(nombre);
	}

	@Override
	public List<Categoria> buscarPorLetra(String prefijo) {
		return repoCategoria.findByNombreStartingWith(prefijo);
	}

	@Override
	public List<Categoria> buscarPorIdONombre(String query) {
		try {
			Integer id = Integer.parseInt(query);
			Categoria categoria = buscarCategoriaPorId(id);
			if (categoria != null) {
				return List.of(categoria);
			}
			return List.of();

		} catch (NumberFormatException e) {
			return repoCategoria.findByNombreContaining(query);
		}
	}
}