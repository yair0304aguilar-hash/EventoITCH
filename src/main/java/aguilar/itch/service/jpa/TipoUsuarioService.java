package aguilar.itch.service.jpa;

import java.util.List;
import java.util.Optional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import aguilar.itch.model.TipoUsuario;
import aguilar.itch.repositorio.TipoUsuarioRepository;
import aguilar.itch.service.ITipoUsuarioService;

@Service
public class TipoUsuarioService implements ITipoUsuarioService {

	@Autowired
	private TipoUsuarioRepository repoTipo;

	@Override
	public List<TipoUsuario> buscarTodos() {
		return repoTipo.findAll();
	}

	@Override
	public List<TipoUsuario> buscarActivos() {
		return repoTipo.findByEstatus(1);
	}

	@Override
	public TipoUsuario buscarPorId(Integer id) {
		return repoTipo.findById(id).orElse(null);
	}

	@Override
	public TipoUsuario buscarPorNombre(String nombre) {
		return repoTipo.findByNombreIgnoreCase(nombre).orElse(null);
	}

	@Override
	@Transactional
	public String guardar(TipoUsuario tipoUsuario) {
		String nombreLimpio = tipoUsuario.getNombre().trim().toUpperCase();
		Optional<TipoUsuario> existente = repoTipo.findByNombreIgnoreCase(nombreLimpio);

		// Reactivación automática si estaba inactivo
		if (existente.isPresent() && tipoUsuario.getId() == null) {
			TipoUsuario db = existente.get();
			if (db.getEstatus() == 0) {
				db.setEstatus(1);
				db.setDescripcion(tipoUsuario.getDescripcion());
				repoTipo.save(db);
				return "OK: El tipo de usuario ya existía inactivo y fue reactivado.";
			}
			return "ERROR: Ya existe un tipo de usuario activo con ese nombre.";
		}

		tipoUsuario.setNombre(nombreLimpio);
		if (tipoUsuario.getEstatus() == null) {
			tipoUsuario.setEstatus(1);
		}
		repoTipo.save(tipoUsuario);
		return "OK: Tipo de usuario guardado correctamente.";
	}

	@Override
	@Transactional
	public void eliminarLogico(Integer id) {
		TipoUsuario tipo = buscarPorId(id);
		if (tipo != null) {
			tipo.setEstatus(0);
			repoTipo.save(tipo);
		}
	}
}