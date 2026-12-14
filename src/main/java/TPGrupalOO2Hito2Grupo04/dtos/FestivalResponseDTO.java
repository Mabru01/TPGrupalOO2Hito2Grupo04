package TPGrupalOO2Hito2Grupo04.dtos;

import java.math.BigDecimal;
import java.time.LocalDate;

import TPGrupalOO2Hito2Grupo04.entities.EstadoFestival;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

// Respuesta de la API REST de festivales: los datos del festival, su estado y sus costos
@Getter
@Setter
@NoArgsConstructor
public class FestivalResponseDTO {

    private long idFestival;

    private String nombre;

    private String temporada;

    private LocalDate fechaInicio;

    private LocalDate fechaFin;

    private int duracionEnDias;

    private EstadoFestival estado;

    // Costos del festival
    private BigDecimal costoSuperficie;

    private BigDecimal costoMontaje;

    private BigDecimal plusElectricidad;

    private BigDecimal sueldoBase;

    private BigDecimal antiguedadPorAnio;

    private BigDecimal plusCocinero;

    private BigDecimal plusCocineroAyudante;

    private BigDecimal plusLavaplatos;
}
