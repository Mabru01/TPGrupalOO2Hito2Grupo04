package TPGrupalOO2Hito2Grupo04.controllers.api;

import TPGrupalOO2Hito2Grupo04.dtos.CajeroDTO;
import TPGrupalOO2Hito2Grupo04.dtos.CocineroDTO;
import TPGrupalOO2Hito2Grupo04.entities.Staff;
import TPGrupalOO2Hito2Grupo04.services.IStaffService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/staff")
@PreAuthorize("hasAnyAuthority('RESPONSABLE', 'ROLE_RESPONSABLE')")
@Tag(name = "Staff API", description = "Alta y consulta del personal")
public class StaffRestController {

    private final IStaffService staffService;

    public StaffRestController(IStaffService staffService) {
        this.staffService = staffService;
    }

    @GetMapping
    @Operation(
            summary = "Listar Staff con filtros",
            description = "Devuelve la lista completa del personal. Permite filtrar opcionalmente por DNI, nombre y apellido; los filtros se pueden combinar."
    )
    public List<Map<String, Object>> listarStaff(
            @RequestParam(required = false) Long dni,
            @RequestParam(required = false) String nombre,
            @RequestParam(required = false) String apellido) {
        return staffService.buscarStaff(dni, nombre, apellido);
    }

    @PostMapping("/cajeros")
    @Operation(summary = "Registrar Cajero", description = "Registra un cajero con los datos enviados.")
    public ResponseEntity<Map<String, Object>> registrarCajero(@RequestBody CajeroDTO cajeroDTO) {
        try {
            Staff staffGuardado = staffService.registrarStaff(cajeroDTO);
            return ResponseEntity.status(HttpStatus.CREATED)
                    .body(Map.of("idStaff", staffGuardado.getIdStaff()));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    @PostMapping("/cocineros")
    @Operation(summary = "Registrar Cocinero", description = "Registra un cocinero con los datos enviados.")
    public ResponseEntity<Map<String, Object>> registrarCocinero(@RequestBody CocineroDTO cocineroDTO) {
        try {
            Staff staffGuardado = staffService.registrarStaff(cocineroDTO);
            return ResponseEntity.status(HttpStatus.CREATED)
                    .body(Map.of("idStaff", staffGuardado.getIdStaff()));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }
}
