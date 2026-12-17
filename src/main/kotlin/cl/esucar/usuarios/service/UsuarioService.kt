package cl.esucar.usuarios.service

import cl.esucar.usuarios.dto.ActualizarUsuarioRequest
import cl.esucar.usuarios.dto.LoginRequest
import cl.esucar.usuarios.dto.RegistroRequest
import cl.esucar.usuarios.dto.UsuarioResponse
import cl.esucar.usuarios.dto.toResponse
import cl.esucar.usuarios.exception.ApiException
import cl.esucar.usuarios.model.Usuario
import cl.esucar.usuarios.repository.UsuarioRepository
import org.springframework.http.HttpStatus
import org.springframework.security.crypto.password.PasswordEncoder
import org.springframework.stereotype.Service

/** Lógica de negocio de usuarios. Es lo que cubren las pruebas unitarias. */
@Service
class UsuarioService(
    private val repository: UsuarioRepository,
    private val passwordEncoder: PasswordEncoder
) {

    fun registrar(request: RegistroRequest): UsuarioResponse {
        val username = request.username.trim()
        if (repository.existsByUsername(username)) {
            throw ApiException(HttpStatus.CONFLICT, "El usuario ya se encuentra registrado")
        }
        val usuario = Usuario(
            username = username,
            passwordHash = passwordEncoder.encode(request.password),
            fullName = request.fullName.trim(),
            role = request.role
        )
        return repository.save(usuario).toResponse()
    }

    fun login(request: LoginRequest): UsuarioResponse {
        val usuario = repository.findByUsername(request.username.trim())
        // Mismo mensaje para "no existe" y "clave incorrecta": no se revela cuál falló
        if (usuario == null || !passwordEncoder.matches(request.password, usuario.passwordHash)) {
            throw ApiException(HttpStatus.UNAUTHORIZED, "Usuario o contraseña incorrectos")
        }
        return usuario.toResponse()
    }

    fun listar(role: String?): List<UsuarioResponse> {
        val usuarios = if (role.isNullOrBlank()) repository.findAll() else repository.findByRole(role.uppercase())
        return usuarios.map { it.toResponse() }
    }

    fun obtener(id: Long): UsuarioResponse = buscar(id).toResponse()

    fun actualizar(id: Long, request: ActualizarUsuarioRequest): UsuarioResponse {
        val usuario = buscar(id)
        request.fullName?.let { usuario.fullName = it.trim() }
        request.password?.let { usuario.passwordHash = passwordEncoder.encode(it) }
        return repository.save(usuario).toResponse()
    }

    fun eliminar(id: Long) {
        val usuario = buscar(id)
        repository.delete(usuario)
    }

    private fun buscar(id: Long): Usuario =
        repository.findById(id).orElseThrow {
            ApiException(HttpStatus.NOT_FOUND, "No existe un usuario con id $id")
        }
}
