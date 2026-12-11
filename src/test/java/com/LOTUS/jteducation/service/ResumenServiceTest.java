package com.LOTUS.jteducation.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import com.LOTUS.jteducation.dto.ResumenInicio;
import com.LOTUS.jteducation.entity.Curso;
import com.LOTUS.jteducation.entity.Division;
import com.LOTUS.jteducation.repository.AlumnoRepository;
import com.LOTUS.jteducation.repository.AlumnoRepository.CursoCantidad;
import com.LOTUS.jteducation.repository.CursoRepository;
import com.LOTUS.jteducation.repository.MateriaRepository;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;

// Prueba el armado de la página de inicio (totales y barras) sin base de datos: los repositorios son mocks
@ExtendWith(MockitoExtension.class)
class ResumenServiceTest {

    @Mock
    private AlumnoRepository alumnoRepository;
    @Mock
    private CursoRepository cursoRepository;
    @Mock
    private MateriaRepository materiaRepository;

    private ResumenService servicio;

    @BeforeEach
    void preparar() {
        servicio = new ResumenService(alumnoRepository, cursoRepository, materiaRepository);
    }

    // Los ids los genera la base; en un test sin base se asignan con ReflectionTestUtils
    private Curso curso(long id, int anio, Division division, int ciclo) {
        Curso curso = new Curso(anio, division, ciclo);
        ReflectionTestUtils.setField(curso, "idCurso", id);
        return curso;
    }

    private CursoCantidad fila(long idCurso, long cantidad) {
        CursoCantidad fila = mock(CursoCantidad.class);
        when(fila.getIdCurso()).thenReturn(idCurso);
        when(fila.getCantidad()).thenReturn(cantidad);
        return fila;
    }

    @Test
    void grafica_solo_el_ciclo_mas_reciente_y_calcula_los_porcentajes() {
        // Vienen ordenados con el ciclo más reciente primero (así los devuelve el repositorio)
        when(cursoRepository.findAllByOrderByCicloLectivoDescAnioAscDivisionAsc()).thenReturn(List.of(
                curso(1, 1, Division.A, 2026),
                curso(2, 2, Division.B, 2026),
                curso(4, 3, Division.C, 2026),
                curso(3, 3, Division.A, 2025)));
        // El curso 4 no tiene alumnos, así que no aparece en el resultado del GROUP BY
        when(alumnoRepository.contarPorCurso()).thenReturn(List.of(fila(1, 10), fila(2, 5), fila(3, 8)));
        when(alumnoRepository.count()).thenReturn(23L);
        when(cursoRepository.count()).thenReturn(4L);
        when(materiaRepository.count()).thenReturn(8L);

        ResumenInicio resumen = servicio.obtenerResumen();

        assertThat(resumen.totalAlumnos()).isEqualTo(23);
        assertThat(resumen.totalCursos()).isEqualTo(4);
        assertThat(resumen.totalMaterias()).isEqualTo(8);
        assertThat(resumen.cicloLectivo()).isEqualTo(2026);
        assertThat(resumen.barras()).containsExactly(
                new ResumenInicio.BarraCurso("1° A", 10, 100),
                new ResumenInicio.BarraCurso("2° B", 5, 50),
                new ResumenInicio.BarraCurso("3° C", 0, 0));
    }

    @Test
    void sin_cursos_el_grafico_queda_vacio() {
        when(cursoRepository.findAllByOrderByCicloLectivoDescAnioAscDivisionAsc()).thenReturn(List.of());

        ResumenInicio resumen = servicio.obtenerResumen();

        assertThat(resumen.cicloLectivo()).isZero();
        assertThat(resumen.barras()).isEmpty();
    }
}
