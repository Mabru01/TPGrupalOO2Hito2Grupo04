package TPGrupalOO2Hito2Grupo04.dtos.api;
import TPGrupalOO2Hito2Grupo04.entities.PuestoDesarmable;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class PuestoDesarmableResponseDTO {
    private Long id;
    private String nombreComercial;
    private String codigoUnico;
    private double superficie;
    private boolean activa;
    private int cantidad;
    private int tiempoMontaje;
    private String emailResponsable;
    private String nombreFestival;

    public static PuestoDesarmableResponseDTO fromEntity(PuestoDesarmable pd) {
        PuestoDesarmableResponseDTO dto = new PuestoDesarmableResponseDTO();
        dto.setId(pd.getIdUnidadVenta());
        dto.setNombreComercial(pd.getNombreComercial());
        dto.setCodigoUnico(pd.getCodigoUnico());
        dto.setSuperficie(pd.getSuperficie());
        dto.setActiva(pd.isActiva());
        dto.setCantidad(pd.getCantidad());
        dto.setTiempoMontaje(pd.getTiempoMontaje());

        if (pd.getResponsable() != null) {
            dto.setEmailResponsable(pd.getResponsable().getMail());
        }
        if (pd.getFestival() != null) {
            dto.setNombreFestival(pd.getFestival().getNombre());
        }
        return dto;
    }
}
