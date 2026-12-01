package pe.edu.senati.citas_recepcion_api.seguridad;

import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import pe.edu.senati.citas_recepcion_api.comun.entity.Usuario;
import pe.edu.senati.citas_recepcion_api.comun.repository.UsuarioRepository;

@Component
public class MigradorPasswords implements CommandLineRunner {
    private final UsuarioRepository usuarios;
    private final PasswordEncoder encoder;

    public MigradorPasswords(UsuarioRepository usuarios, PasswordEncoder encoder) {
        this.usuarios = usuarios;
        this.encoder = encoder;
    }

    @Override
    public void run(String... args) {
        int cifradas = 0;
        for (Usuario usuario : usuarios.findAll()) {
            String password = usuario.getPassword();
            if (password == null) {
                throw new IllegalStateException("El usuario " + usuario.getEmail() + " no tiene contraseña");
            }
            if (!password.startsWith("$2")) {
                usuario.setPassword(encoder.encode(password));
                usuarios.save(usuario);
                cifradas++;
            }
        }
        System.out.println("MigradorPasswords: " + cifradas + " contraseñas cifradas con BCrypt");
    }
}
