package TPGrupalOO2Hito2Grupo04.controllers.api;

import TPGrupalOO2Hito2Grupo04.dtos.PuestoDesarmableDTO;
import TPGrupalOO2Hito2Grupo04.dtos.api.PuestoDesarmableCreateDTO;
import TPGrupalOO2Hito2Grupo04.dtos.api.PuestoDesarmableResponseDTO;
import TPGrupalOO2Hito2Grupo04.entities.PuestoDesarmable;
import TPGrupalOO2Hito2Grupo04.services.IUnidadVentaService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/v1/puestos-desarmables")
@Tag(name = "Puestos Desarmables API", description = "Alta y consulta de Puestos Desarmables del festival activo")
public class PuestoDesarmableRestController {

    private final IUnidadVentaService unidadVentaService;

    public PuestoDesarmableRestController(IUnidadVentaService unidadVentaService) {
        this.unidadVentaService = unidadVentaService;
    }

    @PostMapping
    @Operation(summary = "Registrar Puesto Desarmable", description = "Crea un Puesto Desarmable")
    public ResponseEntity<?> crearPuestoDesarmable(@RequestBody PuestoDesarmableCreateDTO createDTO) {
        try {
            PuestoDesarmableDTO dto = new PuestoDesarmableDTO(
                    createDTO.getNombreComercial(),
                    createDTO.getSuperficie(),
                    null,
                    true,
                    createDTO.getEmailResponsable(),
                    createDTO.getPasswordResponsable(),
                    0L,
                    createDTO.getCantidad(),
                    createDTO.getTiempoMontaje()
            );

            unidadVentaService.registrarUnidadVentaConResponsable(dto);
            return ResponseEntity.status(HttpStatus.CREATED)
                    .body("Puesto Desarmable '" + createDTO.getNombreComercial() + "' registrado correctamente en el festival activo.");
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(e.getMessage());
        }
    }

    @GetMapping("/buscar")
    @Operation(
            summary = "Filtrar Puestos Desarmables del festival activo",
            description = "Filtra Puestos Desarmables activos del festival vigente por nombre, tiempo de montaje y cantidad"
    )
    public ResponseEntity<List<PuestoDesarmableResponseDTO>> buscarPuestosDesarmables(
            @RequestParam(required = false) String nombreComercial,
            @RequestParam(required = false) Integer tiempoMontaje,
            @RequestParam(required = false) Integer cantidad
    ) {
        LocalDate hoy = LocalDate.now();

        List<PuestoDesarmableResponseDTO> resultado = unidadVentaService.getAll().stream()
                .filter(PuestoDesarmable.class::isInstance)
                .map(PuestoDesarmable.class::cast)
                .filter(pd -> pd.getFestival() != null
                        && pd.getFestival().getFechaInicio() != null
                        && pd.getFestival().getFechaFin() != null
                        && !hoy.isBefore(pd.getFestival().getFechaInicio())
                        && !hoy.isAfter(pd.getFestival().getFechaFin()))
                .filter(PuestoDesarmable::isActiva)
                .filter(pd -> cantidad == null || pd.getCantidad() == cantidad)
                .filter(pd -> nombreComercial == null || nombreComercial.isBlank() ||
                        (pd.getNombreComercial() != null &&
                                pd.getNombreComercial().toLowerCase().contains(nombreComercial.trim().toLowerCase())))
                .filter(pd -> tiempoMontaje == null || pd.getTiempoMontaje() <= tiempoMontaje)
                .map(PuestoDesarmableResponseDTO::fromEntity)
                .toList();

        return ResponseEntity.ok(resultado);
    }
}