package cl.techstore;
import jakarta.persistence.*; import java.math.BigDecimal; import java.time.Instant; import java.util.*;
@Entity public class Orden {
@Id @GeneratedValue(strategy=GenerationType.IDENTITY) public Long id;
@ManyToOne(optional=false) @com.fasterxml.jackson.annotation.JsonIgnore public Usuario usuario;
public String fecha=Instant.now().toString(); public String estado="Pendiente";
public BigDecimal total=BigDecimal.ZERO;
@ElementCollection(fetch=FetchType.EAGER) @CollectionTable(name="orden_cliente") @MapKeyColumn(name="campo") @Column(name="valor") public Map<String,String> cliente=new HashMap<>();
@ElementCollection(fetch=FetchType.EAGER) @CollectionTable(name="orden_direccion") @MapKeyColumn(name="campo") @Column(name="valor") public Map<String,String> direccion=new HashMap<>();
@OneToMany(cascade=CascadeType.ALL,fetch=FetchType.EAGER) @JoinColumn(name="orden_id") public List<DetalleOrden> items=new ArrayList<>();
}
