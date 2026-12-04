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

import java.util.List;

@RestController
@RequestMapping("/api/v1/puestos-desarmables")
@Tag(name = "Puestos Desarmables API", description = "Alta y consulta filtrada de Puestos Desarmables")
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
    @Operation(summary = "Filtrar Puestos Desarmables", description = "Filtra Puestos Desarmables nombre,tiempo de montaje y estado")
    public ResponseEntity<List<PuestoDesarmableResponseDTO>> buscarPuestosDesarmables(
            @RequestParam(required = false) String nombreComercial,
            @RequestParam(required = false) Integer tiempoMontaje,
            @RequestParam(required = false) Boolean activa
    ) {
        List<PuestoDesarmableResponseDTO> resultado = unidadVentaService.getAll().stream()
                .filter(PuestoDesarmable.class::isInstance)
                .map(PuestoDesarmable.class::cast)
                .filter(pd -> activa == null || pd.isActiva() == activa)
                .filter(pd -> nombreComercial == null || nombreComercial.isBlank() ||
                        (pd.getNombreComercial() != null &&
                                pd.getNombreComercial().toLowerCase().contains(nombreComercial.trim().toLowerCase())))
                .filter(pd -> tiempoMontaje == null || pd.getTiempoMontaje() <= tiempoMontaje)
                .map(PuestoDesarmableResponseDTO::fromEntity)
                .toList();
        return ResponseEntity.ok(resultado);
    }
}