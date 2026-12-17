package cl.esucar.usuarios.dto

import cl.esucar.usuarios.model.Usuario
import jakarta.validation.constraints.NotBlank
import jakarta.validation.constraints.Pattern
import jakarta.validation.constraints.Size

data class RegistroRequest(
    @field:NotBlank(message = "El usuario es obligatorio")
    @field:Size(min = 4, max = 50, message = "El usuario debe tener entre 4 y 50 caracteres")
    val username: String,

    @field:NotBlank(message = "La contraseña es obligatoria")
    @field:Size(min = 6, max = 100, message = "La contraseña debe tener al menos 6 caracteres")
    val password: String,

    @field:NotBlank(message = "El nombre es obligatorio")
    @field:Size(min = 2, max = 100, message = "El nombre debe tener entre 2 y 100 caracteres")
    val fullName: String,

    @field:Pattern(regexp = "ESTUDIANTE|DOCENTE", message = "El rol debe ser ESTUDIANTE o DOCENTE")
    val role: String
)

data class LoginRequest(
    @field:NotBlank(message = "El usuario es obligatorio")
    val username: String,

    @field:NotBlank(message = "La contraseña es obligatoria")
    val password: String
)

/** Todos los campos son opcionales: solo se actualiza lo que venga informado. */
data class ActualizarUsuarioRequest(
    @field:Size(min = 2, max = 100, message = "El nombre debe tener entre 2 y 100 caracteres")
    val fullName: String? = null,

    @field:Size(min = 6, max = 100, message = "La contraseña debe tener al menos 6 caracteres")
    val password: String? = null
)

/** Lo que devuelve la API. Nunca incluye la contraseña ni su hash. */
data class UsuarioResponse(
    val id: Long,
    val username: String,
    val fullName: String,
    val role: String
)

fun Usuario.toResponse() = UsuarioResponse(
    id = requireNotNull(id) { "El usuario aún no fue guardado" },
    username = username,
    fullName = fullName,
    role = role
)
