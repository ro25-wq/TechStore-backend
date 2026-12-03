package cl.techstore.services;
import cl.techstore.entities.DetalleOrden;
import cl.techstore.entities.Orden;
import cl.techstore.entities.Producto;
import cl.techstore.repositories.OrdenRepository;
import cl.techstore.repositories.ProductoRepository;

import org.springframework.stereotype.Service; import org.springframework.transaction.annotation.Transactional; import org.springframework.web.server.ResponseStatusException; import org.springframework.http.HttpStatus; import java.util.*; import java.math.BigDecimal; import jakarta.validation.constraints.*; import jakarta.validation.Valid;
@Service public class OrdenService {
final OrdenRepository orders; final ProductoRepository products; final UsuarioService users;
public OrdenService(OrdenRepository o,ProductoRepository p,UsuarioService u){orders=o;products=p;users=u;}
public OrdenRepository repositorio(){return orders;}
public record Item(@NotNull Long id,@Min(1) int cantidad){}
public record Pedido(@NotEmpty List<@Valid Item> items,@NotNull Map<String,String> cliente,@NotNull Map<String,String> direccion){}
@Transactional public Orden crear(Pedido p,String run){
var o=new Orden();o.usuario=users.obtener(run);o.cliente.putAll(p.cliente());o.cliente.put("correo",o.usuario.correo);o.direccion.putAll(p.direccion());
for(String key:List.of("calle","region","comuna"))if(o.direccion.getOrDefault(key,"").isBlank())throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"Dirección incompleta");
var cantidades=new TreeMap<Long,Integer>();for(var i:p.items())cantidades.merge(i.id(),i.cantidad(),Math::addExact);
for(var e:cantidades.entrySet()){
var producto=products.bloquear(e.getKey()).orElseThrow(()->new ResponseStatusException(HttpStatus.NOT_FOUND,"Producto no encontrado"));
if(producto.stock<e.getValue())throw new ResponseStatusException(HttpStatus.CONFLICT,"Stock insuficiente: "+producto.nombre);
producto.stock-=e.getValue();var d=new DetalleOrden();d.producto=producto;d.id=producto.id;d.nombre=producto.nombre;d.imagen=producto.imagen;d.cantidad=e.getValue();d.precio=producto.oferta?producto.precioOferta:producto.precio;o.items.add(d);o.total=o.total.add(d.precio.multiply(BigDecimal.valueOf(d.cantidad)));
}return orders.save(o);
}
public Orden obtener(Long id,String run,String rol){var o=orders.findById(id).orElseThrow(()->new ResponseStatusException(HttpStatus.NOT_FOUND,"Orden no encontrada"));if(!List.of("administrador","vendedor").contains(rol)&&!o.usuario.run.equals(run))throw new ResponseStatusException(HttpStatus.FORBIDDEN,"Sin permiso");return o;}
}
