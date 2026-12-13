package aguilar.itch.service.jpa;

import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import aguilar.itch.repositorio.espacioRepository;
import aguilar.itch.service.IEspacioService;
import aguilar.itch.model.Espacio;

@Service
public class EspacioService implements IEspacioService {

	@Autowired
	private espacioRepository repoEspacio;

	@Override
	public List<Espacio> buscarTodos() {
		return repoEspacio.findAll();
	}

	@Override
	public Espacio buscarPorId(Integer idEspacio) {
		Optional<Espacio> optional = repoEspacio.findById(idEspacio);
		if (optional.isPresent()) {
			return optional.get();
		}
		return null;
	}

	@Override
	public void guardar(Espacio espacio) {
		repoEspacio.save(espacio);
	}

	@Override
	public void eliminar(Integer idEspacio) {
		repoEspacio.deleteById(idEspacio);
	}

	@Override
	public List<Espacio> buscarPorNombre(String nombre) {
		return repoEspacio.findByNombreContaining(nombre);
	}
}