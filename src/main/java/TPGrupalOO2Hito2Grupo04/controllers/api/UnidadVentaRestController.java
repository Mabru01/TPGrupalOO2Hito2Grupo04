package TPGrupalOO2Hito2Grupo04.controllers.api;
import TPGrupalOO2Hito2Grupo04.dtos.api.UnidadVentaResponseDTO;
import TPGrupalOO2Hito2Grupo04.entities.Festival;
import TPGrupalOO2Hito2Grupo04.services.IUnidadVentaService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/v1/unidades-venta")
@Tag(name = "Unidades de Venta API", description = "Listado de unidades de venta por festival")
public class UnidadVentaRestController {

    private final IUnidadVentaService unidadVentaService;

    public UnidadVentaRestController(IUnidadVentaService unidadVentaService) {
        this.unidadVentaService = unidadVentaService;
    }

    @GetMapping("/buscar")
    @Operation(summary = "Listar unidades de venta por festival y estado",
            description = "Filtra por idFestival y estado de la unidad (Sin id filtra por festival activo, si lo hay)")

    public ResponseEntity<List<UnidadVentaResponseDTO>> listarUnidadesFestivalActivo(
            @RequestParam(required = false) Long idFestival,
            @RequestParam(required = false) Boolean activa
    ) {
        LocalDate hoy = LocalDate.now();
        List<UnidadVentaResponseDTO> resultado = unidadVentaService.getAll().stream()

                .filter(uv -> {
                    if (idFestival != null) {
                        return uv.getFestival() != null
                                && idFestival.equals(uv.getFestival().getIdFestival());
                    }
                    return esFestivalActivo(uv.getFestival(), hoy);
                })
                .filter(uv -> activa == null || uv.isActiva() == activa)
                .map(UnidadVentaResponseDTO::fromEntity)
                .toList();

        return ResponseEntity.ok(resultado);
    }

    private boolean esFestivalActivo(Festival festival, LocalDate hoy) {
        if (festival == null || festival.getFechaInicio() == null || festival.getFechaFin() == null) {
            return false;
        }
        return !hoy.isBefore(festival.getFechaInicio()) && !hoy.isAfter(festival.getFechaFin());
    }

}
