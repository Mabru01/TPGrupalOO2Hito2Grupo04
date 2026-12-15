package TPGrupalOO2Hito2Grupo04.dtos.api;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor

public class FoodTruckCreateDTO {
    private String nombreComercial;
    private double superficie;
    private String emailResponsable;
    private String passwordResponsable;
    private String patente;
    private boolean usaLuz;
}
