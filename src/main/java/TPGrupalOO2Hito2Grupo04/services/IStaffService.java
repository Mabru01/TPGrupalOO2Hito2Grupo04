package TPGrupalOO2Hito2Grupo04.services;
import TPGrupalOO2Hito2Grupo04.dtos.StaffDTO;
import TPGrupalOO2Hito2Grupo04.entities.Staff;

import java.util.List;
import java.util.Map;
import java.util.Optional;


public interface IStaffService {

    List<Staff> getAll();

    List<Map<String, Object>> buscarStaff(Long dni, String nombre, String apellido);

    List<Staff> getAllByRolEmpleado();

    Optional<Staff> findById(long id);

    Staff findByDni(long dni);

    Staff findByMail(String mail);

    Staff insertOrUpdate(Staff staff);

    boolean remove(long id);

    Staff registrarStaff(StaffDTO staffDTO);

    Staff modificarStaff(StaffDTO staffDTO);

    void darBajaEmpleado(StaffDTO staffDTO);

    boolean reactivar(long idStaff);

    List<Staff> getStaffsDadosDeBaja();

    StaffDTO obtenerDTOPorId(int idStaff);

    void empleadoCambiarContrasenia(int idUsuario, String contraseniaActual, String nuevaContrasenia, String confirmarContrasenia);
}