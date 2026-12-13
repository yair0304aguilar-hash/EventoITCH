package aguilar.itch.repositorio;

import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import aguilar.itch.model.Usuario;

public interface UsuarioRepository extends JpaRepository<Usuario, Integer> {
	List<Usuario> findByEstado(Integer estado);

	List<Usuario> findByTipoUsuarioNombreIgnoreCaseAndEstado(String nombreTipo, Integer estado);

	Optional<Usuario> findByNumeroControlIgnoreCase(String numeroControl);

	Optional<Usuario> findByEmailIgnoreCase(String email);

	List<Usuario> findByEstadoAndNombreContainingIgnoreCaseOrEstadoAndApellidosContainingIgnoreCaseOrEstadoAndNumeroControlContainingIgnoreCase(
			Integer e1, String nombre, Integer e2, String apellidos, Integer e3, String numeroControl);
}