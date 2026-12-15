package TPGrupalOO2Hito2Grupo04.dtos.api;
import TPGrupalOO2Hito2Grupo04.entities.FoodTruck;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter

public class FoodTruckResponseDTO {

    private Long id;
    private String nombreComercial;
    private String nombreFestival;
    private String codigoUnico;
    private double superficie;
    private boolean activa;
    private String patente;
    private boolean usaLuz;
    private String emailResponsable;

    public static FoodTruckResponseDTO fromEntity(FoodTruck ft) {
        FoodTruckResponseDTO dto = new FoodTruckResponseDTO();
        dto.setId(ft.getIdUnidadVenta());
        dto.setNombreComercial(ft.getNombreComercial());
        dto.setCodigoUnico(ft.getCodigoUnico());
        dto.setSuperficie(ft.getSuperficie());
        dto.setActiva(ft.isActiva());
        dto.setPatente(ft.getPatente());
        dto.setUsaLuz(ft.isUsaLuz());

        if (ft.getResponsable() != null) {
            dto.setEmailResponsable(ft.getResponsable().getMail());
        }
        if (ft.getFestival() != null) {
            dto.setNombreFestival(ft.getFestival().getNombre());
        }
        return dto;
    }

}
