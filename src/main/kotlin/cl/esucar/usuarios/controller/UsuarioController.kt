package cl.esucar.usuarios.controller

import cl.esucar.usuarios.dto.ActualizarUsuarioRequest
import cl.esucar.usuarios.dto.LoginRequest
import cl.esucar.usuarios.dto.RegistroRequest
import cl.esucar.usuarios.dto.UsuarioResponse
import cl.esucar.usuarios.service.UsuarioService
import jakarta.validation.Valid
import org.springframework.http.HttpStatus
import org.springframework.web.bind.annotation.DeleteMapping
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.PutMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RequestParam
import org.springframework.web.bind.annotation.ResponseStatus
import org.springframework.web.bind.annotation.RestController

@RestController
@RequestMapping("/api/usuarios")
class UsuarioController(private val service: UsuarioService) {

    // CREATE
    @PostMapping("/registro")
    @ResponseStatus(HttpStatus.CREATED)
    fun registrar(@Valid @RequestBody request: RegistroRequest): UsuarioResponse =
        service.registrar(request)

    @PostMapping("/login")
    fun login(@Valid @RequestBody request: LoginRequest): UsuarioResponse =
        service.login(request)

    // READ
    @GetMapping
    fun listar(@RequestParam(required = false) role: String?): List<UsuarioResponse> =
        service.listar(role)

    @GetMapping("/{id}")
    fun obtener(@PathVariable id: Long): UsuarioResponse = service.obtener(id)

    // UPDATE
    @PutMapping("/{id}")
    fun actualizar(
        @PathVariable id: Long,
        @Valid @RequestBody request: ActualizarUsuarioRequest
    ): UsuarioResponse = service.actualizar(id, request)

    // DELETE
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    fun eliminar(@PathVariable id: Long) = service.eliminar(id)
}
