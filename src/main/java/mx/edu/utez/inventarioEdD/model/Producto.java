package mx.edu.utez.inventarioEdD.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.ToString;
import java.time.LocalDate;

@Entity
@Table(name = "productos")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Producto {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank(message = "El código SKU es obligatorio")
    @Size(min = 3, max = 30, message = "El código SKU debe tener de 3 a 30 caracteres")
    @Pattern(regexp = "^[A-Za-z0-9-]*$", message = "El código SKU solo puede tener letras, números y guion")
    @Column(name = "codigo_sku", nullable = false, length = 30)
    private String codigoSku;

    @NotBlank(message = "El nombre es obligatorio")
    @Size(min = 2, max = 120, message = "El nombre debe tener de 2 a 120 caracteres")
    @Pattern(regexp = "^[\\p{L}0-9 .,()%&/'-]*$", message = "El nombre solo puede tener letras, números, espacios y los símbolos . , - ( ) % & / '")
    @Column(nullable = false, length = 120)
    private String nombre;

    @NotBlank(message = "La categoría es obligatoria")
    @Size(min = 3, max = 60, message = "La categoría debe tener de 3 a 60 caracteres")
    @Pattern(regexp = "^[\\p{L} ]*$", message = "La categoría solo puede tener letras y espacios, sin números ni símbolos")
    @Column(nullable = false, length = 60)
    private String categoria;

    @Size(max = 500, message = "La descripción puede tener máximo 500 caracteres")
    @Column(length = 500)
    private String descripcion;

    @NotNull(message = "El precio es obligatorio")
    @DecimalMin(value = "0.0", inclusive = false, message = "El precio debe ser mayor a 0")
    @DecimalMax(value = "999999", message = "El precio no puede ser mayor a 999999")
    @Column(nullable = false)
    private Double precio;

    @NotNull(message = "El stock actual es obligatorio")
    @Min(value = 0, message = "El stock actual debe ser de 0 a 100000")
    @Max(value = 100000, message = "El stock actual debe ser de 0 a 100000")
    @Column(name = "stock_actual", nullable = false)
    private Integer stockActual;

    @NotNull(message = "El stock mínimo es obligatorio")
    @Min(value = 0, message = "El stock mínimo debe ser de 0 a 100000")
    @Max(value = 100000, message = "El stock mínimo debe ser de 0 a 100000")
    @Column(name = "stock_minimo", nullable = false)
    private Integer stockMinimo;

    @Column(name = "fecha_registro", nullable = false)
    private LocalDate fechaRegistro;

    @Column(name = "usuario_id", nullable = false)
    private Long usuarioId;

    @ManyToOne
    @JoinColumn(name = "usuario_id", insertable = false, updatable = false)
    @ToString.Exclude
    @EqualsAndHashCode.Exclude
    private Usuario usuario;

    @PrePersist
    public void prePersist() {
        if (this.fechaRegistro == null) {
            this.fechaRegistro = LocalDate.now();
        }
    }

    public String getEstadoStock() {
        if (stockActual == null || stockActual == 0) {
            return "Agotado";
        } else if (stockMinimo != null && stockActual <= stockMinimo) {
            return "Stock bajo";
        }
        return "Disponible";
    }

    public String getClaseEstado() {
        if (stockActual == null || stockActual == 0)
            return "out";
        if (stockMinimo != null && stockActual <= stockMinimo)
            return "low";
        return "ok";
    }

    public Double getValorEnInventario() {
        if (precio == null || stockActual == null)
            return 0.0;
        return precio * stockActual;
    }

    public String getInicial() {
        if (nombre == null || nombre.isBlank())
            return "?";
        return nombre.substring(0, 1).toUpperCase();
    }
}