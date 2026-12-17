package cl.esucar.usuarios.repository

import cl.esucar.usuarios.model.Usuario
import org.springframework.data.jpa.repository.JpaRepository

interface UsuarioRepository : JpaRepository<Usuario, Long> {
    fun findByUsername(username: String): Usuario?
    fun existsByUsername(username: String): Boolean
    fun findByRole(role: String): List<Usuario>
}
