package aguilar.itch.repositorio;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import aguilar.itch.model.Espacio;

public interface espacioRepository extends JpaRepository<Espacio, Integer> {
	// Buscar que el nombre contenga la palabra
	List<Espacio> findByNombreContaining(String nombre);
}