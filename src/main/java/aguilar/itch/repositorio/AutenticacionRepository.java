package aguilar.itch.repositorio;

import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import aguilar.itch.model.Autenticacion;

public interface AutenticacionRepository extends JpaRepository<Autenticacion, Integer> {
	Optional<Autenticacion> findByUsernameIgnoreCase(String username);

	Optional<Autenticacion> findByUsuarioId(Integer usuarioId);

	boolean existsByUsernameIgnoreCase(String username);
}