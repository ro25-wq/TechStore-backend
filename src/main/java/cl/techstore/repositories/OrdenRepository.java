package cl.techstore.repositories;
import cl.techstore.entities.Orden;

import org.springframework.data.jpa.repository.JpaRepository; import java.util.List;
public interface OrdenRepository extends JpaRepository<Orden,Long> { List<Orden> findByUsuarioRun(String run); }
