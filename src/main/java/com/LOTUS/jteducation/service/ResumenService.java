package com.LOTUS.jteducation.service;

import com.LOTUS.jteducation.dto.ResumenInicio;
import com.LOTUS.jteducation.entity.Curso;
import com.LOTUS.jteducation.repository.AlumnoRepository;
import com.LOTUS.jteducation.repository.AlumnoRepository.CursoCantidad;
import com.LOTUS.jteducation.repository.CursoRepository;
import com.LOTUS.jteducation.repository.MateriaRepository;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

// Arma lo que muestra la página de inicio del administrador: los totales y el gráfico de alumnos por curso
@Service
@RequiredArgsConstructor
public class ResumenService {

    private final AlumnoRepository alumnoRepository;
    private final CursoRepository cursoRepository;
    private final MateriaRepository materiaRepository;

    @Transactional(readOnly = true)
    public ResumenInicio obtenerResumen() {
        // Los cursos vienen con el ciclo lectivo más reciente primero: ese es el que se grafica
        List<Curso> todos = cursoRepository.findAllByOrderByCicloLectivoDescAnioAscDivisionAsc();
        int ciclo = todos.isEmpty() ? 0 : todos.get(0).getCicloLectivo();
        List<Curso> cursos = todos.stream().filter(curso -> curso.getCicloLectivo() == ciclo).toList();

        // Una sola consulta con GROUP BY trae cuántos alumnos tiene cada curso (los cursos vacíos no aparecen)
        Map<Long, Long> alumnosPorCurso = new HashMap<>();
        for (CursoCantidad fila : alumnoRepository.contarPorCurso()) {
            alumnosPorCurso.put(fila.getIdCurso(), fila.getCantidad());
        }

        // La barra más larga es la del curso con más alumnos (100 %); las demás se calculan en proporción
        long maximo = cursos.stream()
                .mapToLong(curso -> alumnosPorCurso.getOrDefault(curso.getIdCurso(), 0L))
                .max().orElse(0);

        List<ResumenInicio.BarraCurso> barras = cursos.stream().map(curso -> {
            long alumnos = alumnosPorCurso.getOrDefault(curso.getIdCurso(), 0L);
            int porcentaje = (maximo == 0) ? 0 : (int) (alumnos * 100 / maximo);
            return new ResumenInicio.BarraCurso(curso.getAnio() + "° " + curso.getDivision(), alumnos, porcentaje);
        }).toList();

        return new ResumenInicio(alumnoRepository.count(), cursoRepository.count(),
                materiaRepository.count(), ciclo, barras);
    }
}
