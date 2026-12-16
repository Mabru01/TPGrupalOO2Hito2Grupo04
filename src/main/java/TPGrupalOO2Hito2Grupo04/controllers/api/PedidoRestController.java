package TPGrupalOO2Hito2Grupo04.controllers.api;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

import org.springframework.format.annotation.DateTimeFormat;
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

import TPGrupalOO2Hito2Grupo04.dtos.PedidoDTO;
import TPGrupalOO2Hito2Grupo04.entities.Pedido;
import TPGrupalOO2Hito2Grupo04.services.IPedidoService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;

// Api-rest Pedidos: El encargado de gestionar pedido realiza una consulta de los pedidos en modo lista
// Ademas tambien puede dar de alta pedidos con sus respectivos valores teniendo en cuenta validaciones.
@RestController
@RequestMapping("/api/pedidos")
@PreAuthorize("hasAnyAuthority('RESPONSABLE', 'EMPLEADO')")
@Tag(name = "Pedidos API", description = "Consulta y alta de pedidos")
public class PedidoRestController {

    private static final String EJEMPLO_ALTA_PEDIDO = """
            {
              "fechaTransaccion": "2026-12-17",
              "idUnidadVenta": 2,
              "items": [
                {
                  "idPlato": 1,
                  "cantidad": 2
                }
              ]
            }""";

    private final IPedidoService pedidoService;

    public PedidoRestController(IPedidoService pedidoService) {
        this.pedidoService = pedidoService;
    }


    // Api-Rest GET: Consulta de pedidos con su respectivo detalle de items.
    // Request URL. http://localhost:8080/api/pedidos?idUnidadVenta=1&fechaDesde=2026-10-29.
    @GetMapping
    @Operation(
            summary = "Listar pedidos con filtros",
            description = "Devuelve los pedidos registrados con su detalle de ítems. Los tres filtros son opcionales y se pueden combinar."
    )
    @ApiResponse(responseCode = "200", description = "Listado de pedidos que cumplen los filtros")
    public List<PedidoResumenDTO> listarPedidos(
            @Parameter(description = "ID de la unidad de venta", example = "1")
            @RequestParam(required = false) Long idUnidadVenta,
            @Parameter(description = "Estado del pedido (true = terminado, false = en curso)", example = "false")
            @RequestParam(required = false) Boolean terminado,
            @Parameter(description = "Fecha de consulta (YYYY-MM-DD)", example = "2026-10-29")
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fechaDesde) {

        return pedidoService.traerTodo().stream()
                .filter(p -> idUnidadVenta == null || (p.getUnidadVenta() != null && p.getUnidadVenta().getIdUnidadVenta() == idUnidadVenta))
                .filter(p -> terminado == null || p.isTerminado() == terminado)
                .filter(p -> fechaDesde == null || (p.getFechaTransaccion() != null && !p.getFechaTransaccion().isBefore(fechaDesde)))
                .map(PedidoResumenDTO::desdeEntidad)
                .toList();
    }

    // Api-Rest POST: Alta de pedido con sus valores y restricciones.
    // Request URL. http://localhost:8080/api/pedidos
    @PostMapping
    @Operation(
            summary = "Registrar un nuevo pedido",
            description = "Crea un pedido con sus platos y cantidades aplicando las validaciones de fecha, festival y platos activos."
    )
    @io.swagger.v3.oas.annotations.parameters.RequestBody(
            required = true,
            content = @Content(
                    schema = @Schema(implementation = PedidoDTO.class),
                    examples = @ExampleObject(name = "Pedido nuevo", value = EJEMPLO_ALTA_PEDIDO)
            )
    )
    @ApiResponse(responseCode = "201", description = "Pedido creado correctamente")
    @ApiResponse(responseCode = "400", description = "Datos inválidos: ")
    public ResponseEntity<Object> crearPedido(@RequestBody PedidoDTO pedidoDTO) {
        try {
            Pedido guardado = pedidoService.insertarPedido(pedidoDTO);
            return ResponseEntity.status(HttpStatus.CREATED).body(PedidoResumenDTO.desdeEntidad(guardado));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity formatoInvalido(HttpMessageNotReadableException e) {
        return ResponseEntity.badRequest().body(Map.of(
                "error", "Revisá el JSON enviado: fechas o números con formato inválido."
        ));
    }

    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    public ResponseEntity filtroInvalido(MethodArgumentTypeMismatchException e) {
        String valor = e.getValue() != null ? e.getValue().toString() : "null";
        String param = e.getName() != null ? e.getName() : "parámetro";
        return ResponseEntity.badRequest().body(Map.of(
                "error", "El valor '" + valor + "' no es válido para '" + param + "'."
        ));
    }

    // Records internos para evitar bucles bidireccionales al serializar JSON
    public record ItemResumenDTO(
            Long idItemPedido,
            Long idPlato,
            String nombrePlato,
            int cantidad,
            double subtotal
    ) {}

    public record PedidoResumenDTO(
            Long idPedido,
            LocalDate fechaTransaccion,
            Long idUnidadVenta,
            String nombreUnidadVenta,
            boolean terminado,
            double precioTotal,
            List<ItemResumenDTO> items
    ) {
        public static PedidoResumenDTO desdeEntidad(Pedido pedido) {
            List<ItemResumenDTO> listaItems = pedido.getItems() == null ? List.of() :
                    pedido.getItems().stream()
                            .map(item -> new ItemResumenDTO(
                                    item.getIdItemPedido(),
                                    item.getPlato() != null ? item.getPlato().getIdPlato() : null,
                                    item.getPlato() != null ? item.getPlato().getNombre() : null,
                                    item.getCantidad(),
                                    item.getPlato() != null ? item.getPlato().getPrecio() * item.getCantidad() : 0.0
                            ))
                            .toList();

            return new PedidoResumenDTO(
                    pedido.getIdPedido(),
                    pedido.getFechaTransaccion(),
                    pedido.getUnidadVenta() != null ? pedido.getUnidadVenta().getIdUnidadVenta() : null,
                    pedido.getUnidadVenta() != null ? pedido.getUnidadVenta().getNombreComercial() : null,
                    pedido.isTerminado(),
                    pedido.getPrecioTotal(),
                    listaItems
            );
        }
    }
}