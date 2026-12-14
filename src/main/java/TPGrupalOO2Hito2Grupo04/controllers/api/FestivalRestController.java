package TPGrupalOO2Hito2Grupo04.controllers.api;

import java.util.List;
import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;

import TPGrupalOO2Hito2Grupo04.dtos.FestivalDTO;
import TPGrupalOO2Hito2Grupo04.dtos.FestivalResponseDTO;
import TPGrupalOO2Hito2Grupo04.entities.EstadoFestival;
import TPGrupalOO2Hito2Grupo04.entities.Festival;
import TPGrupalOO2Hito2Grupo04.services.IFestivalService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.ArraySchema;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;

// API REST de festivales: el administrador consulta los festivales con filtros y da de alta uno nuevo con sus costos
@RestController
@RequestMapping("/api/festivales")
@PreAuthorize("hasAnyAuthority('ADMIN', 'ROLE_ADMIN')")
@Tag(name = "Festivales", description = "Consulta y alta de festivales con sus costos (solo administrador)")
public class FestivalRestController {

    private static final String ERROR_FORMATO = "Revisá los datos: hay fechas o montos con un formato no válido.";

    private static final String EJEMPLO_ALTA = """
            {
              "nombre": "Festival Cuatro",
              "temporada": "Verano",
              "fechaInicio": "2027-02-01",
              "fechaFin": "2027-02-20",
              "costoSuperficie": 1500,
              "costoMontaje": 8000,
              "plusElectricidad": 5000,
              "sueldoBase": 400000,
              "antiguedadPorAnio": 10000,
              "plusCocinero": 50000,
              "plusCocineroAyudante": 30000,
              "plusLavaplatos": 15000
            }""";

    private final IFestivalService festivalService;

    public FestivalRestController(IFestivalService festivalService) {
        this.festivalService = festivalService;
    }

    //GET Example: SERVER/api/festivales?nombre=uno&temporada=Verano&estado=FINALIZADO
    @GetMapping
    @Operation(summary = "Listar festivales con filtros",
            description = "Devuelve los festivales con sus costos, ordenados por fecha de inicio. "
                    + "Los tres filtros son opcionales y se pueden combinar.")
    @ApiResponse(responseCode = "200", description = "Festivales que cumplen los filtros",
            content = @Content(array = @ArraySchema(schema = @Schema(implementation = FestivalResponseDTO.class))))
    @ApiResponse(responseCode = "400", description = "El estado no es PROXIMO, EN_CURSO ni FINALIZADO")
    public List<FestivalResponseDTO> listarFestivales(
            @Parameter(description = "Parte del nombre, sin distinguir mayúsculas", example = "festival")
            @RequestParam(required = false) String nombre,
            @Parameter(description = "Temporada del festival",
                    schema = @Schema(allowableValues = {"Verano", "Otoño", "Invierno", "Primavera"}))
            @RequestParam(required = false) String temporada,
            @Parameter(description = "Estado del festival según la fecha de hoy")
            @RequestParam(required = false) EstadoFestival estado) {
        return festivalService.buscarFestivales(nombre, temporada, estado);
    }

    //POST Example: SERVER/api/festivales con el JSON del festival y sus costos
    @PostMapping
    @Operation(summary = "Dar de alta un festival con sus costos",
            description = "Crea el festival y sus costos juntos, con las mismas validaciones que el formulario: "
                    + "nombre único, temporada válida, fecha de inicio desde hoy, fecha de fin posterior, "
                    + "sin superponerse con otro festival, costos no negativos y sueldo base mayor a 0.")
    @io.swagger.v3.oas.annotations.parameters.RequestBody(required = true,
            content = @Content(schema = @Schema(implementation = FestivalDTO.class),
                    examples = @ExampleObject(name = "Festival nuevo", value = EJEMPLO_ALTA)))
    @ApiResponse(responseCode = "201", description = "Festival creado",
            content = @Content(schema = @Schema(implementation = FestivalResponseDTO.class)))
    @ApiResponse(responseCode = "400", description = "Algún dato no es válido; el motivo viene en \"error\"",
            content = @Content(examples = @ExampleObject(value = "{\"error\": \"Las fechas se superponen con otro festival.\"}")))
    public ResponseEntity<Object> crearFestival(@RequestBody FestivalDTO festivalDTO) {
        try {
            Festival festival = festivalService.crearFestivalConCostos(festivalDTO);
            return ResponseEntity.status(HttpStatus.CREATED).body(festivalService.aRespuesta(festival));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    // JSON mal armado o con fechas/montos que no se pueden leer
    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<Map<String, Object>> formatoInvalido(HttpMessageNotReadableException e) {
        return ResponseEntity.badRequest().body(Map.of("error", ERROR_FORMATO));
    }

    // Un filtro con un valor que no corresponde, por ejemplo estado=TERMINADO
    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    public ResponseEntity<Map<String, Object>> filtroInvalido(MethodArgumentTypeMismatchException e) {
        return ResponseEntity.badRequest().body(Map.of("error",
                "El valor " + e.getValue() + " no es válido para " + e.getName() + "."));
    }
}
