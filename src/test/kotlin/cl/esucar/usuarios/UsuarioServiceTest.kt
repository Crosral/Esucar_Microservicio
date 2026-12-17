package cl.esucar.usuarios

import cl.esucar.usuarios.dto.ActualizarUsuarioRequest
import cl.esucar.usuarios.dto.LoginRequest
import cl.esucar.usuarios.dto.RegistroRequest
import cl.esucar.usuarios.exception.ApiException
import cl.esucar.usuarios.model.Usuario
import cl.esucar.usuarios.repository.UsuarioRepository
import cl.esucar.usuarios.service.UsuarioService
import io.mockk.every
import io.mockk.mockk
import io.mockk.slot
import io.mockk.verify
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows
import org.springframework.http.HttpStatus
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder
import java.util.Optional
import kotlin.test.assertEquals
import kotlin.test.assertNotEquals
import kotlin.test.assertTrue

class UsuarioServiceTest {

    private val repository = mockk<UsuarioRepository>()
    private val encoder = BCryptPasswordEncoder()
    private val service = UsuarioService(repository, encoder)

    private fun usuarioGuardado(password: String = "secreto1") = Usuario(
        username = "jeral",
        passwordHash = encoder.encode(password),
        fullName = "Jeral Melillanca",
        role = "ESTUDIANTE",
        id = 1L
    )

    @Test
    fun `registrar guarda al usuario con la contrasena cifrada`() {
        val guardado = slot<Usuario>()
        every { repository.existsByUsername("jeral") } returns false
        every { repository.save(capture(guardado)) } answers { guardado.captured.also { it.id = 1L } }

        val respuesta = service.registrar(RegistroRequest("  jeral ", "secreto1", "Jeral Melillanca", "ESTUDIANTE"))

        assertEquals(1L, respuesta.id)
        assertEquals("jeral", respuesta.username)
        assertNotEquals("secreto1", guardado.captured.passwordHash)
        assertTrue(encoder.matches("secreto1", guardado.captured.passwordHash))
    }

    @Test
    fun `registrar con un usuario existente responde 409`() {
        every { repository.existsByUsername("jeral") } returns true

        val error = assertThrows<ApiException> {
            service.registrar(RegistroRequest("jeral", "secreto1", "Jeral Melillanca", "ESTUDIANTE"))
        }

        assertEquals(HttpStatus.CONFLICT, error.status)
        verify(exactly = 0) { repository.save(any()) }
    }

    @Test
    fun `login correcto devuelve el usuario`() {
        every { repository.findByUsername("jeral") } returns usuarioGuardado()

        val respuesta = service.login(LoginRequest("jeral", "secreto1"))

        assertEquals("Jeral Melillanca", respuesta.fullName)
        assertEquals("ESTUDIANTE", respuesta.role)
    }

    @Test
    fun `login con contrasena incorrecta responde 401`() {
        every { repository.findByUsername("jeral") } returns usuarioGuardado()

        val error = assertThrows<ApiException> { service.login(LoginRequest("jeral", "otra-clave")) }

        assertEquals(HttpStatus.UNAUTHORIZED, error.status)
    }

    @Test
    fun `login con usuario inexistente responde 401`() {
        every { repository.findByUsername("nadie") } returns null

        val error = assertThrows<ApiException> { service.login(LoginRequest("nadie", "secreto1")) }

        assertEquals(HttpStatus.UNAUTHORIZED, error.status)
    }

    @Test
    fun `obtener un usuario inexistente responde 404`() {
        every { repository.findById(99L) } returns Optional.empty()

        val error = assertThrows<ApiException> { service.obtener(99L) }

        assertEquals(HttpStatus.NOT_FOUND, error.status)
    }

    @Test
    fun `actualizar cambia solo los campos informados`() {
        val existente = usuarioGuardado()
        val hashOriginal = existente.passwordHash
        every { repository.findById(1L) } returns Optional.of(existente)
        every { repository.save(any<Usuario>()) } answers { firstArg() }

        val respuesta = service.actualizar(1L, ActualizarUsuarioRequest(fullName = "  Jeral Chavez "))

        assertEquals("Jeral Chavez", respuesta.fullName)
        assertEquals(hashOriginal, existente.passwordHash)
    }

    @Test
    fun `eliminar borra al usuario existente`() {
        val existente = usuarioGuardado()
        every { repository.findById(1L) } returns Optional.of(existente)
        every { repository.delete(existente) } returns Unit

        service.eliminar(1L)

        verify(exactly = 1) { repository.delete(existente) }
    }

    @Test
    fun `listar por rol consulta solo ese rol`() {
        every { repository.findByRole("DOCENTE") } returns listOf(
            Usuario("profe", "hash", "Juan Perez", "DOCENTE", 2L)
        )

        val lista = service.listar("docente")

        assertEquals(1, lista.size)
        assertEquals("DOCENTE", lista.first().role)
    }
}
