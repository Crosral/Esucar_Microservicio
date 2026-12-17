package cl.esucar.usuarios.model

import jakarta.persistence.Column
import jakarta.persistence.Entity
import jakarta.persistence.GeneratedValue
import jakarta.persistence.GenerationType
import jakarta.persistence.Id
import jakarta.persistence.Table

/** Tabla "usuarios". El rol es "ESTUDIANTE" o "DOCENTE" (igual que en la app móvil). */
@Entity
@Table(name = "usuarios")
class Usuario(
    @Column(nullable = false, unique = true, length = 50)
    var username: String,

    @Column(nullable = false)
    var passwordHash: String,

    @Column(nullable = false, length = 100)
    var fullName: String,

    @Column(nullable = false, length = 20)
    var role: String,

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    var id: Long? = null
)
