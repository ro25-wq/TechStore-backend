package cl.techstore;
import jakarta.persistence.*; import jakarta.validation.constraints.*; import com.fasterxml.jackson.annotation.JsonProperty;
@Entity public class Usuario {
@Id @NotBlank public String run;
@NotBlank @Size(max=50) public String nombre;
@NotBlank @Size(max=100) public String apellido;
@Email @NotBlank @Size(max=100) @Pattern(regexp="(?i)^[^@]+@(gmail\\.com|duoc\\.cl|profesor\\.duoc\\.cl)$") @Column(unique=true,nullable=false) public String correo;
@JsonProperty(access=JsonProperty.Access.WRITE_ONLY) public String password;
public String tipoUsuario="cliente";
public String direccion,region,comuna,fechaNacimiento;
}
