package mx.edu.utez.carwash.service.usuario;

import mx.edu.utez.carwash.dto.usuario.RequestLoginDTO;
import mx.edu.utez.carwash.dto.usuario.RequestRegistroDTO;
import mx.edu.utez.carwash.dto.usuario.ResponseUsuarioDTO;
import mx.edu.utez.carwash.exception.customExceptions.CustomBadRequestException;
import mx.edu.utez.carwash.exception.customExceptions.CustomUnauthorizedException;
import mx.edu.utez.carwash.model.usuario.Usuario;
import mx.edu.utez.carwash.repository.usuario.UsuarioRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class UsuarioService {

    private final UsuarioRepository usuarioRepository;
    private final PasswordEncoder passwordEncoder;

    public UsuarioService(UsuarioRepository usuarioRepository, PasswordEncoder passwordEncoder) {
        this.usuarioRepository = usuarioRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Transactional
    public ResponseUsuarioDTO registrar(RequestRegistroDTO payload) {
        String nombre = payload.getUsuario().trim();

        if (usuarioRepository.existsByUsuario(nombre)) {
            throw new CustomBadRequestException("Ese usuario ya tiene cuenta, inicia sesion");
        }

        Usuario usuario = new Usuario();
        usuario.setUsuario(nombre);
        usuario.setPassword(passwordEncoder.encode(payload.getPassword()));

        return ResponseUsuarioDTO.from(usuarioRepository.save(usuario));
    }

    @Transactional(readOnly = true)
    public ResponseUsuarioDTO login(RequestLoginDTO payload) {
        Usuario usuario = usuarioRepository.findByUsuario(payload.getUsuario().trim())
                .orElseThrow(() -> new CustomUnauthorizedException("Usuario o contrasena incorrectos"));

        if (!passwordEncoder.matches(payload.getPassword(), usuario.getPassword())) {
            throw new CustomUnauthorizedException("Usuario o contrasena incorrectos");
        }

        return ResponseUsuarioDTO.from(usuario);
    }
}
