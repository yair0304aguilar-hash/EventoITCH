package aguilar.itch.repositorio;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import aguilar.itch.model.Categoria;

public interface categoriaRepository extends JpaRepository<Categoria, Integer> {

	List<Categoria> findByNombreStartingWith(String prefijo);

	List<Categoria> findByNombreContaining(String consulta);
}