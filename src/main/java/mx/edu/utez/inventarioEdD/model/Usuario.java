package mx.edu.utez.inventarioEdD.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.time.LocalDate;

@Entity
@Table(name = "usuarios")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Usuario {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank(message = "El nombre es obligatorio")
    @Size(min = 3, max = 100, message = "El nombre debe tener de 3 a 100 caracteres")
    @Pattern(regexp = "^[\\p{L} ]*$", message = "El nombre solo puede tener letras y espacios")
    @Column(name = "nombre_completo", nullable = false, length = 100)
    private String nombreCompleto;

    @NotBlank(message = "El correo es obligatorio")
    @Size(max = 120, message = "El correo puede tener máximo 120 caracteres")
    @Email(regexp = "^[^@\\s]+@[^@\\s]+\\.[^@\\s]+$", message = "Escribe un correo con formato válido")
    @Column(unique = true, nullable = false, length = 120)
    private String email;

    @NotBlank(message = "La contraseña es obligatoria")
    @Size(min = 8, max = 72, message = "La contraseña debe tener de 8 a 72 caracteres")
    @Pattern(regexp = "^(?=.*[A-Za-z])(?=.*[0-9]).*$", message = "La contraseña debe tener al menos una letra y un número")
    @Column(nullable = false)
    private String password;

    @Transient
    private String confirmarPassword;

    @Column(nullable = false, length = 10)
    private String rol;

    @Column(name = "fecha_registro", nullable = false)
    private LocalDate fechaRegistro;

    @PrePersist
    public void prePersist() {
        if (this.fechaRegistro == null) {
            this.fechaRegistro = LocalDate.now();
        }
    }
}
