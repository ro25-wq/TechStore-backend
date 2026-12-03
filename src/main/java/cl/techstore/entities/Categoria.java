package cl.techstore.entities;
import jakarta.persistence.*;
@Entity public class Categoria {
@Id public String id;
public String nombre;
public Categoria(){}
public Categoria(String id){this.id=id;this.nombre=id;}
}
