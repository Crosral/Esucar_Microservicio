package cl.esucar.usuarios.exception

import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.MethodArgumentNotValidException
import org.springframework.web.bind.annotation.ExceptionHandler
import org.springframework.web.bind.annotation.RestControllerAdvice

/** Error de negocio con el código HTTP que corresponde (404, 409, 401...). */
class ApiException(val status: HttpStatus, override val message: String) : RuntimeException(message)

data class ErrorResponse(val error: String, val detalles: List<String> = emptyList())

@RestControllerAdvice
class GlobalExceptionHandler {

    @ExceptionHandler(ApiException::class)
    fun handleApi(ex: ApiException): ResponseEntity<ErrorResponse> =
        ResponseEntity.status(ex.status).body(ErrorResponse(ex.message))

    @ExceptionHandler(MethodArgumentNotValidException::class)
    fun handleValidation(ex: MethodArgumentNotValidException): ResponseEntity<ErrorResponse> {
        val detalles = ex.bindingResult.fieldErrors.map { it.defaultMessage ?: "${it.field} no es válido" }
        return ResponseEntity.badRequest().body(ErrorResponse("Datos inválidos", detalles))
    }
}
