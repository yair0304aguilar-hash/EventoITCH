package aguilar.itch.service.jpa;

import java.time.LocalDateTime;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Lazy;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import aguilar.itch.model.Autenticacion;
import aguilar.itch.model.Usuario;
import aguilar.itch.repositorio.AutenticacionRepository;
import aguilar.itch.service.IAutenticacionService;

@Service
public class AutenticacionService implements IAutenticacionService {

	@Autowired
	private AutenticacionRepository repoAuth;

	@Autowired
	@Lazy
	private PasswordEncoder passwordEncoder;

	@Override
	public Autenticacion buscarPorUsername(String username) {
		return repoAuth.findByUsernameIgnoreCase(username).orElse(null);
	}

	@Override
	public Autenticacion buscarPorUsuarioId(Integer usuarioId) {
		return repoAuth.findByUsuarioId(usuarioId).orElse(null);
	}

	@Override
	@Transactional
	public String guardarCredenciales(Usuario usuario, String username, String passwordPlano) {
		String userLimpio = username.trim().toLowerCase();
		Optional<Autenticacion> existentePorUsuario = repoAuth.findByUsuarioId(usuario.getId());
		Optional<Autenticacion> existentePorUsername = repoAuth.findByUsernameIgnoreCase(userLimpio);

		if (existentePorUsername.isPresent() && (existentePorUsuario.isEmpty()
				|| !existentePorUsername.get().getId().equals(existentePorUsuario.get().getId()))) {
			return "ERROR: El nombre de usuario (username) ya está en uso.";
		}

		Autenticacion auth = existentePorUsuario.orElse(new Autenticacion());
		auth.setUsuario(usuario);
		auth.setRol(usuario.getTipoUsuario());
		auth.setUsername(userLimpio);

		if (passwordPlano != null && !passwordPlano.trim().isEmpty()) {
			auth.setPasswordHash(passwordEncoder.encode(passwordPlano.trim()));
		}

		repoAuth.save(auth);
		return "OK: Credenciales guardadas correctamente.";
	}

	@Override
	@Transactional
	public void actualizarUltimoAcceso(String username) {
		repoAuth.findByUsernameIgnoreCase(username).ifPresent(auth -> {
			auth.setUltimoAcceso(LocalDateTime.now());
			repoAuth.save(auth);
		});
	}
}