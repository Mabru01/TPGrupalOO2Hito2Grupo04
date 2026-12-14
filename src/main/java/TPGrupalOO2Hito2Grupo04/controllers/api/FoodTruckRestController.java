package TPGrupalOO2Hito2Grupo04.controllers.api;

import TPGrupalOO2Hito2Grupo04.dtos.FoodTruckDTO;
import TPGrupalOO2Hito2Grupo04.dtos.api.FoodTruckCreateDTO;
import TPGrupalOO2Hito2Grupo04.dtos.api.FoodTruckResponseDTO;
import TPGrupalOO2Hito2Grupo04.entities.FoodTruck;
import TPGrupalOO2Hito2Grupo04.services.IUnidadVentaService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;


@RestController
@RequestMapping("/api/v1/food-trucks")
@Tag(name = "Food Trucks API", description = "Alta y consulta de Food Trucks del festival activo")
public class FoodTruckRestController {

    private final IUnidadVentaService unidadVentaService;

    public FoodTruckRestController(IUnidadVentaService unidadVentaService) {
        this.unidadVentaService = unidadVentaService;
    }

    @PostMapping
    @Operation(summary = "Registrar Food Truck", description = "Crea un Food Truck en el festival vigente")
    public ResponseEntity<?> crearFoodTruck(@RequestBody FoodTruckCreateDTO createDTO) {
        try {
            FoodTruckDTO dto = new FoodTruckDTO(
                    createDTO.getNombreComercial(),
                    createDTO.getSuperficie(),
                    null,
                    true,
                    createDTO.getEmailResponsable(),
                    createDTO.getPasswordResponsable(),
                    0L,
                    createDTO.getPatente(),
                    createDTO.isUsaLuz()
            );

            unidadVentaService.registrarUnidadVentaConResponsable(dto);
            return ResponseEntity.status(HttpStatus.CREATED)
                    .body("Food Truck '" + createDTO.getNombreComercial() + "' registrado correctamente en el festival activo.");
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(e.getMessage());
        }
    }

    @GetMapping("/buscar")
    @Operation(
            summary = "Filtrar Food Trucks activos del festival vigente",
            description = "Filtra Food Trucks activos del festival vigente por nombre, patente y usaLuz"
    )
    public ResponseEntity<List<FoodTruckResponseDTO>> buscarFoodTrucks(
            @RequestParam(required = false) String nombreComercial,
            @RequestParam(required = false) String patente,
            @RequestParam(required = false) Boolean usaLuz
    ) {
        LocalDate hoy = LocalDate.now();

        List<FoodTruckResponseDTO> resultado = unidadVentaService.getAll().stream()
                .filter(FoodTruck.class::isInstance)
                .map(FoodTruck.class::cast)
                .filter(ft -> ft.getFestival() != null
                        && ft.getFestival().getFechaInicio() != null
                        && ft.getFestival().getFechaFin() != null
                        && !hoy.isBefore(ft.getFestival().getFechaInicio())
                        && !hoy.isAfter(ft.getFestival().getFechaFin()))
                .filter(FoodTruck::isActiva)
                .filter(ft -> nombreComercial == null || nombreComercial.isBlank() ||
                        (ft.getNombreComercial() != null &&
                                ft.getNombreComercial().toLowerCase().contains(nombreComercial.trim().toLowerCase())))
                .filter(ft -> patente == null || patente.isBlank() ||
                        (ft.getPatente() != null && ft.getPatente().equalsIgnoreCase(patente.trim())))
                .filter(ft -> usaLuz == null || ft.isUsaLuz() == usaLuz)
                .map(FoodTruckResponseDTO::fromEntity)
                .toList();

        return ResponseEntity.ok(resultado);
    }

}