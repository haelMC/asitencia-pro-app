package com.example.asistencia01.network

import retrofit2.Response
import retrofit2.http.*

interface ApiService {
    @POST("v1/app/login")
    suspend fun login(@Body request: LoginRequest): Response<LoginResponse>

    @GET("v1/app/perfil")
    suspend fun getPerfil(@Header("Authorization") token: String): Response<UserResponse>

    // --- SEDES ---
    @GET("v1/app/sedes")
    suspend fun getSedes(@Header("Authorization") token: String): Response<BaseResponse<List<Sede>>>

    // --- HORARIOS ---
    @GET("v1/app/horarios")
    suspend fun getHorarios(@Header("Authorization") token: String): Response<BaseResponse<List<Horario>>>

    // --- ASISTENCIA ---
    @POST("v1/app/asistencia")
    suspend fun registrarAsistencia(
        @Header("Authorization") token: String,
        @Body request: AsistenciaRequest
    ): Response<BaseResponse<AsistenciaResult>>

    @GET("v1/app/estado-dia")
    suspend fun getEstadoDia(
        @Header("Authorization") token: String,
        @Query("sede_id") sedeId: Int
    ): Response<BaseResponse<EstadoDiaResult>>

    @GET("v1/app/asistencia/{usuarioId}")
    suspend fun getHistorial(
        @Header("Authorization") token: String,
        @Path("usuarioId") usuarioId: Int
    ): Response<BaseResponse<List<AsistenciaHistorial>>>

    // --- JUSTIFICACIONES ---
    @GET("v1/app/justificaciones")
    suspend fun getJustificaciones(@Header("Authorization") token: String): Response<BaseResponse<List<Justificacion>>>

    @POST("v1/app/justificaciones")
    suspend fun storeJustificacion(
        @Header("Authorization") token: String,
        @Body request: JustificacionRequest
    ): Response<BaseResponse<JustificacionId>>

    @DELETE("v1/app/justificaciones/{id}")
    suspend fun deleteJustificacion(
        @Header("Authorization") token: String,
        @Path("id") id: Int
    ): Response<BaseResponse<Unit>>
}

// Modelos Base
data class BaseResponse<T>(
    val success: Boolean,
    val message: String?,
    val data: T?
)

// Auth
data class LoginRequest(val codigo_empleado: String, val password: String)
data class LoginResponse(val success: Boolean, val message: String?, val token: String?, val data: LoginData?)
data class LoginData(val token: String?, val usuario: Usuario?)
data class Usuario(val id: Int, val email: String?, val codigo_empleado: String?, val nombres: String?, val apellidos: String?, val estado: String?)
data class UserResponse(val success: Boolean, val data: Usuario)

// Sedes
data class Sede(
    val id: Int,
    val nombre: String,
    val direccion: String?,
    val latitud: Double,
    val longitud: Double,
    val radio_metros: Int,
    val nombre_turno: String?,
    val hora_entrada: String?,
    val hora_salida: String?
)

// Horarios
data class Horario(
    val id: Int,
    val sede_id: Int,
    val nombre: String,
    val hora_entrada: String,
    val hora_salida: String,
    val tolerancia_entrada: Int,
    val tolerancia_salida: Int,
    val activo: Int
)

// Asistencia
data class AsistenciaRequest(
    val sede_id: Int,
    val tipo: String, // 'ENTRADA' o 'SALIDA'
    val latitud: Double,
    val longitud: Double,
    val fecha_hora: String? = null
)

data class AsistenciaResult(
    val tipo: String,
    val dentro_rango: Boolean,
    val distancia_metros: Int,
    val estado_asistencia: String
)

data class EstadoDiaResult(
    val server_now: String,
    val tiene_entrada: Boolean,
    val tiene_salida: Boolean,
    val next_action: String?, // 'ENTRADA', 'SALIDA' o null
    val estado: String,
    val horario: HorarioSimple?,
    val marcaciones: List<MarcacionSimple>
)

data class HorarioSimple(val nombre_turno: String?, val hora_entrada: String?, val hora_salida: String?)
data class MarcacionSimple(val tipo: String, val fecha_hora: String, val activo: Int)

data class AsistenciaHistorial(
    val id: Int,
    val fecha: String,
    val estado: String,
    val minutos_tarde: Int,
    val sede_nombre: String?,
    val nombre_turno: String?,
    val hora_entrada: String?,
    val hora_salida: String?
)

// Justificaciones
data class Justificacion(
    val id: Int,
    val fecha_inicio: String,
    val fecha_fin: String,
    val motivo: String,
    val estado_id: Int,
    val estado_nombre: String,
    val created_at: String
)

data class JustificacionRequest(val fecha_inicio: String, val fecha_fin: String, val motivo: String)
data class JustificacionId(val id: Int)
