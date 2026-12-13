package aguilar.itch.service.jpa;

import java.util.List;
import java.util.Optional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import aguilar.itch.model.Usuario;
import aguilar.itch.repositorio.UsuarioRepository;
import aguilar.itch.service.IUsuarioService;

@Service
public class UsuarioService implements IUsuarioService {

	@Autowired
	private UsuarioRepository repoUsuario;

	@Override
	public List<Usuario> buscarTodos() {
		return repoUsuario.findAll();
	}

	@Override
	public List<Usuario> buscarActivos() {
		return repoUsuario.findByEstado(1);
	}

	@Override
	public List<Usuario> buscarEstudiantesActivos() {
		return repoUsuario.findByTipoUsuarioNombreIgnoreCaseAndEstado("ESTUDIANTE", 1);
	}

	@Override
	public Usuario buscarPorId(Integer id) {
		return repoUsuario.findById(id).orElse(null);
	}

	@Override
	@Transactional
	public String guardar(Usuario usuario) {
		String controlLimpio = usuario.getNumeroControl().trim().toUpperCase();
		String emailLimpio = usuario.getEmail().trim().toLowerCase();

		Optional<Usuario> porControl = repoUsuario.findByNumeroControlIgnoreCase(controlLimpio);
		if (porControl.isPresent() && (usuario.getId() == null || !porControl.get().getId().equals(usuario.getId()))) {
			Usuario db = porControl.get();
			// Reactivación si estaba inactivo 
			if (db.getEstado() == 0 && usuario.getId() == null) {
				db.setNombre(usuario.getNombre().trim());
				db.setApellidos(usuario.getApellidos().trim());
				db.setEmail(emailLimpio);
				db.setTelefono(usuario.getTelefono());
				db.setTipoUsuario(usuario.getTipoUsuario());
				if (usuario.getFotografia() != null) db.setFotografia(usuario.getFotografia());
				db.setEstado(1);
				repoUsuario.save(db);
				usuario.setId(db.getId());
				return "OK: El usuario estaba inactivo y fue reactivado correctamente.";
			}
			return "ERROR: El Número de Control o RFC ya está registrado.";
		}

		Optional<Usuario> porEmail = repoUsuario.findByEmailIgnoreCase(emailLimpio);
		if (porEmail.isPresent() && (usuario.getId() == null || !porEmail.get().getId().equals(usuario.getId()))) {
			return "ERROR: El correo electrónico ya está registrado.";
		}

		usuario.setNombre(usuario.getNombre().trim());
		usuario.setApellidos(usuario.getApellidos().trim());
		usuario.setNumeroControl(controlLimpio);
		usuario.setEmail(emailLimpio);
		if (usuario.getEstado() == null) {
			usuario.setEstado(1);
		}

		repoUsuario.save(usuario);
		return "OK: Usuario guardado correctamente.";
	}

	@Override
	@Transactional
	public void eliminarLogico(Integer id) {
		Usuario u = buscarPorId(id);
		if (u != null) {
			u.setEstado(0);
			repoUsuario.save(u);
		}
	}

	@Override
	public List<Usuario> buscarPorTexto(String query) {
		return repoUsuario
				.findByEstadoAndNombreContainingIgnoreCaseOrEstadoAndApellidosContainingIgnoreCaseOrEstadoAndNumeroControlContainingIgnoreCase(
						1, query, 1, query, 1, query);
	}
}