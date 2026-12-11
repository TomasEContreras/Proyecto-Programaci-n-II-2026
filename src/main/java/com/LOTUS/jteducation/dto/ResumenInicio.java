package com.LOTUS.jteducation.dto;

import java.util.List;

/**
 * Datos de la página de inicio del administrador: los totales y las barras del gráfico "Alumnos por curso".
 * "cicloLectivo" es el ciclo que muestra el gráfico (0 si todavía no hay cursos).
 * Es un record: una clase inmutable que solo transporta datos hacia la vista.
 */
public record ResumenInicio(long totalAlumnos, long totalCursos, long totalMaterias,
                            int cicloLectivo, List<BarraCurso> barras) {

    /** Una barra del gráfico: el curso, cuántos alumnos tiene y el ancho de la barra (de 0 a 100). */
    public record BarraCurso(String curso, long alumnos, int porcentaje) {
    }
}
