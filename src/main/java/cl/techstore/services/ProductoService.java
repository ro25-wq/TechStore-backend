package cl.techstore.services;
import cl.techstore.entities.Categoria;
import cl.techstore.entities.Producto;
import cl.techstore.repositories.CategoriaRepository;
import cl.techstore.repositories.ProductoRepository;

import org.springframework.stereotype.Service; import org.springframework.transaction.annotation.Transactional; import org.springframework.web.server.ResponseStatusException; import org.springframework.http.HttpStatus;
@Service @Transactional public class ProductoService {
final ProductoRepository repo; final CategoriaRepository categorias; public ProductoService(ProductoRepository r,CategoriaRepository c){repo=r;categorias=c;}
public ProductoRepository repositorio(){return repo;}
public Producto obtener(Long id){return repo.findById(id).orElseThrow(()->new ResponseStatusException(HttpStatus.NOT_FOUND,"Producto no encontrado"));}
public Producto guardar(Long id,Producto p){
if(p.oferta&&(p.precioOferta.signum()<=0||p.precioOferta.compareTo(p.precio)>=0))throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"Oferta inválida");
if(!categorias.existsById(p.categoria))categorias.save(new Categoria(p.categoria));
if(id!=null){var old=obtener(id);p.id=id;p.version=old.version;}else{p.id=null;p.version=null;}return repo.save(p);
}
}
