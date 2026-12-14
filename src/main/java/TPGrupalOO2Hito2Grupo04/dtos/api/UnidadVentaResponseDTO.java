package TPGrupalOO2Hito2Grupo04.dtos.api;
import TPGrupalOO2Hito2Grupo04.entities.FoodTruck;
import TPGrupalOO2Hito2Grupo04.entities.PuestoDesarmable;
import TPGrupalOO2Hito2Grupo04.entities.UnidadVenta;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor

public class UnidadVentaResponseDTO {
    private long id;
    private String tipoUnidad;
    private String nombreComercial;
    private String nombreFestival;
    private String codigoUnico;
    private double superficie;
    private String emailResponsable;
    private boolean activa;

    public static UnidadVentaResponseDTO fromEntity(UnidadVenta uv){
        UnidadVentaResponseDTO dto = new UnidadVentaResponseDTO();
        dto.setId(uv.getIdUnidadVenta());
        dto.setNombreComercial(uv.getNombreComercial());
        dto.setCodigoUnico(uv.getCodigoUnico());
        dto.setSuperficie(uv.getSuperficie());
        dto.setActiva(uv.isActiva());

        if (uv instanceof FoodTruck) {
            dto.setTipoUnidad("FOOD_TRUCK");
        } else if (uv instanceof PuestoDesarmable) {
            dto.setTipoUnidad("PUESTO_DESARMABLE");
        } else {
            dto.setTipoUnidad(uv.getClass().getSimpleName().toUpperCase());
        }

        if (uv.getResponsable() != null) {
            dto.setEmailResponsable(uv.getResponsable().getMail());
        }
        if (uv.getFestival() != null) {
            dto.setNombreFestival(uv.getFestival().getNombre());
        }
        return dto;
    }

}
