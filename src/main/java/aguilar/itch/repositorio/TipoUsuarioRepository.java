package aguilar.itch.repositorio;

import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import aguilar.itch.model.TipoUsuario;

public interface TipoUsuarioRepository extends JpaRepository<TipoUsuario, Integer> {
	List<TipoUsuario> findByEstatus(Integer estatus);

	Optional<TipoUsuario> findByNombreIgnoreCase(String nombre);
}