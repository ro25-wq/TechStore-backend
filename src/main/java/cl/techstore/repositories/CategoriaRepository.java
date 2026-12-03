package cl.techstore.repositories;
import cl.techstore.entities.Categoria;

import org.springframework.data.jpa.repository.JpaRepository;
public interface CategoriaRepository extends JpaRepository<Categoria,String> {}
