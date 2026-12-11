package mx.edu.utez.inventarioEdD;

import mx.edu.utez.inventarioEdD.model.Usuario;
import mx.edu.utez.inventarioEdD.service.UsuarioService;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;

@SpringBootApplication
public class InventarioEdDApplication {

	public static void main(String[] args) {
		SpringApplication.run(InventarioEdDApplication.class, args);
	}

	@Bean
	public CommandLineRunner crearAdministrador(UsuarioService service) {
		return args -> {
			if (!service.existeAdmin()) {
				Usuario admin = new Usuario();
				admin.setNombreCompleto("Administrador");
				admin.setEmail("admin@inventario.com");
				admin.setPassword("Admin1234");
				admin.setRol("ADMIN");
				service.registrar(admin);
			}
		};
	}

}
