package aguilar.itch.repositorio;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import aguilar.itch.model.Reporte;

public interface ReporteRepository extends JpaRepository<Reporte, Integer> {
	List<Reporte> findAllByOrderByFechaGeneracionDesc();

	List<Reporte> findByTipoReporteOrderByFechaGeneracionDesc(String tipoReporte);
}