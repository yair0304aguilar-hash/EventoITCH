package aguilar.itch.repositorio;

import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import aguilar.itch.model.CodigoQR;

public interface CodigoQRRepository extends JpaRepository<CodigoQR, Integer> {

	boolean existsByInscripcionId(Integer inscripcionId);

	Optional<CodigoQR> findByCodigoHash(String codigoHash);

	List<CodigoQR> findByInscripcionUsuarioNombreCompletoContainingIgnoreCaseOrInscripcionEventoTituloContainingIgnoreCase(
			String nombreCompleto, String titulo);

	List<CodigoQR> findByFueUsado(Boolean fueUsado);

	Optional<CodigoQR> findByInscripcionId(Integer inscripcionId);
}