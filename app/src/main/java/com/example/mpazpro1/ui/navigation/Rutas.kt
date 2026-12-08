package com.example.mpazpro1.ui.navigation

object Rutas {
    const val BIENVENIDA = "bienvenida"
    const val LOGIN = "login"
    const val REGISTRO = "registro"
    const val HOME_ESTUDIANTE = "home_estudiante"
    const val HOME_DOCENTE = "home_docente"
    const val HOME_UTP = "home_utp"

    const val ASIGNAR_OBJETIVOS = "asignar_objetivos"
    const val MIS_CURSOS = "mis_cursos"
    const val INFORME_RENDIMIENTO = "informe_rendimiento"
    const val RECURSOS_EDUCATIVOS = "recursos_educativos"
    const val CONFIGURAR_PRUEBA_FINAL = "configurar_prueba_final"

    const val CONFIGURACION_CURRICULAR = "configuracion_curricular"
    const val REVISION_CONTENIDOS = "revision_contenidos"
    const val EDITOR_CONTENIDOS = "editor_contenidos"
    const val EDITOR_ACTIVIDADES = "editor_actividades"
    const val EDITOR_PRUEBA_FINAL = "editor_prueba_final"
    const val REPORTES_GENERALES = "reportes_generales"
    const val GESTION_DOCENTES = "gestion_docentes"

    const val ASIGNATURA = "asignatura"
    const val ACTIVIDAD = "actividad"
    const val ACTIVIDAD_ARG = "asignaturaId"
    const val ASIGNATURA_ARG = "asignaturaId"

    const val UNIDAD_APRENDIZAJE = "unidad_aprendizaje"
    const val UNIDAD_NUMERO_ARG = "unidadNumero"

    const val DESAFIOS = "desafios"
    const val CONTENIDO_OBJETIVO = "contenido_objetivo"
    const val PRUEBA_ESTUDIANTE = "prueba_estudiante"
    const val MI_AVANCE = "mi_avance"
    const val DESAFIOS_ARG = "asignaturaId"

    fun miAvance(id: Int) = "$MI_AVANCE/$id"
    fun contenido(id: Int) = "$CONTENIDO_OBJETIVO/$id"
    fun pruebaEstudiante(id: Int) = "$PRUEBA_ESTUDIANTE/$id"
    fun desafios(id: Int) = "$DESAFIOS/$id"
    fun asignatura(id: Int) = "$ASIGNATURA/$id"
    fun actividad(id: Int) = "$ACTIVIDAD/$id"

    fun unidadAprendizaje(asignaturaId: Int, unidadNumero: Int) =
        "$UNIDAD_APRENDIZAJE/$asignaturaId/$unidadNumero"
}
