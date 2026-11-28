package cl.techstore;
import jakarta.persistence.*; import jakarta.validation.constraints.*; import java.math.BigDecimal;
@Entity public class Producto {
@Id @GeneratedValue(strategy=GenerationType.IDENTITY) public Long id;
@Column(unique=true,nullable=false) @NotBlank public String codigo;
@NotBlank public String nombre;
@Column(length=2000) public String descripcion;
@NotNull @DecimalMin("0.01") public BigDecimal precio;
@Min(0) public int stock;
@Min(0) public int stockCritico;
@NotBlank @Column(name="categoria",nullable=false) public String categoria;
@ManyToOne @JoinColumn(name="categoria",insertable=false,updatable=false) @com.fasterxml.jackson.annotation.JsonIgnore public Categoria categoriaRelacion;
public String imagen; public boolean oferta;
@NotNull @DecimalMin("0") public BigDecimal precioOferta=BigDecimal.ZERO;
@Version @com.fasterxml.jackson.annotation.JsonIgnore public Long version;
}
