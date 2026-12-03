package cl.techstore.entities;
import jakarta.persistence.*; import java.math.BigDecimal;
@Entity public class DetalleOrden {
@Id @GeneratedValue(strategy=GenerationType.IDENTITY) @com.fasterxml.jackson.annotation.JsonIgnore public Long detalleId;
@ManyToOne(optional=false) @com.fasterxml.jackson.annotation.JsonIgnore public Producto producto;
public Long id; public String nombre,imagen; public int cantidad; public BigDecimal precio;
}
