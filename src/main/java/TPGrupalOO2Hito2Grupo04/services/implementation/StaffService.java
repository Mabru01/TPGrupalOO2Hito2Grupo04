package TPGrupalOO2Hito2Grupo04.services.implementation;

import TPGrupalOO2Hito2Grupo04.dtos.*;
import TPGrupalOO2Hito2Grupo04.entities.*;
import TPGrupalOO2Hito2Grupo04.repositories.IRolRepository;
import TPGrupalOO2Hito2Grupo04.repositories.IStaffRepository;
import TPGrupalOO2Hito2Grupo04.repositories.IUnidadVentaRepository;
import TPGrupalOO2Hito2Grupo04.repositories.IUsuarioRepository;
import TPGrupalOO2Hito2Grupo04.services.IMailService;
import TPGrupalOO2Hito2Grupo04.services.IStaffService;
import lombok.extern.slf4j.Slf4j;
import org.modelmapper.ModelMapper;
import org.springframework.dao.DataAccessException;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.dao.EmptyResultDataAccessException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.Period;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.Random;

@Slf4j
@Service("staffService")
public class StaffService implements IStaffService {
    private final IStaffRepository staffRepository;
    private final IUnidadVentaRepository unidadVentaRepository;
    private final IRolRepository rolRepository;
    private final PasswordEncoder passwordEncoder;
    private final ModelMapper modelMapper;
    private final IUsuarioRepository usuarioRepository;
    private final IMailService mailService;

    public StaffService(IStaffRepository staffRepository, IUnidadVentaRepository unidadVentaRepository,
                        ModelMapper modelMapper, IRolRepository rolRepository,
                        PasswordEncoder passwordEncoder, IUsuarioRepository usuarioRepository,
                        IMailService mailService) {
        this.staffRepository = staffRepository;
        this.unidadVentaRepository = unidadVentaRepository;
        this.modelMapper = modelMapper;
        this.rolRepository = rolRepository;
        this.passwordEncoder = passwordEncoder;
        this.usuarioRepository = usuarioRepository;
        this.mailService = mailService;
    }

    @Override
    public List<Staff> getAll() {
        return staffRepository.findAll();
    }

    @Override
    public List<Map<String, Object>> buscarStaff(Long dni, String nombre, String apellido) {
        return staffRepository.findAll().stream()
                .filter(staff -> dni == null || staff.getDni() == dni)
                .filter(staff -> nombre == null || nombre.isBlank() || coincide(staff.getNombre(), nombre))
                .filter(staff -> apellido == null || apellido.isBlank() || coincide(staff.getApellido(), apellido))
                .map(this::crearRespuestaStaff)
                .toList();
    }

    private Map<String, Object> crearRespuestaStaff(Staff staff) {
        Map<String, Object> respuesta = new LinkedHashMap<>();
        respuesta.put("idStaff", staff.getIdStaff());
        respuesta.put("dni", staff.getDni());
        respuesta.put("nombre", staff.getNombre());
        respuesta.put("apellido", staff.getApellido());
        respuesta.put("fechaNacimiento", staff.getFechaNacimiento());
        respuesta.put("fechaIngreso", staff.getFechaIngreso());
        respuesta.put("sueldoBase", staff.getSueldoBase());
        respuesta.put("fechaEgreso", staff.getFechaEgreso());
        return respuesta;
    }

    private boolean coincide(String valor, String filtro) {
        return valor != null && valor.toLowerCase(Locale.ROOT).contains(filtro.trim().toLowerCase(Locale.ROOT));
    }

    public List<Staff> getAllByRolEmpleado() {
        return staffRepository.findByUsuarioRolRol("EMPLEADO").stream()
                .filter(s -> s.getFechaEgreso() == null)
                .toList();
    }

    @Override
    public Optional<Staff> findById(long id) {
        return staffRepository.findById(id);
    }

    @Override
    public Staff findByDni(long dni) {

        return staffRepository.findByDni(dni).orElseThrow(
                () -> new IllegalArgumentException("ERROR: Staff not found with cod: " + dni)
        );
    }

    @Override
    public Staff findByMail(String mail) {
        return staffRepository.findByUsuarioMail(mail).orElseThrow(
                () -> new IllegalArgumentException("ERROR: Empleado no encontrado con ese mail")
        );
    }

    @Override
    public Staff insertOrUpdate(Staff staff) {
        return staffRepository.save(staff);
    }

    @Override
    public boolean remove(long id) {
        try {
            staffRepository.deleteById(id);
            return true;
        } catch (EmptyResultDataAccessException | DataIntegrityViolationException e) {
            log.warn("Could not remove Staff with id {}", id, e);
            return false;
        } catch (DataAccessException e) {
            log.error("Database error while removing Staff with id {}", id, e);
            return false;
        }
    }

    private String generarContraseniaAleatoria() {
        String caracteres = "ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz0123456789!@#$%";
        int longitud = 10;
        Random random = new Random();
        StringBuilder contrasenia = new StringBuilder();
        for (int i = 0; i < longitud; i++) {
            int indice = random.nextInt(caracteres.length());
            contrasenia.append(caracteres.charAt(indice));
        }
        return contrasenia.toString();
    }

    public Staff registrarStaff(StaffDTO staffDTO) {
        // Verifico si el staff no existe antes
        if (staffRepository.findByDni(staffDTO.getDni()).isPresent()) {
            throw new IllegalArgumentException("Ya existe un empleado registrado con ese dni.");
        }

        // Verifico que el mail no esté usado por otro usuario
        if (usuarioRepository.findByMail(staffDTO.getEmailStaff()).isPresent()) {
            throw new IllegalArgumentException("Ya existe un usuario registrado con ese mail.");
        }

        // Verifico que el empleado sea mayor de edad
        Period edad = Period.between(staffDTO.getFechaNacimiento(), LocalDate.now());
        if (edad.getYears() < 18) {
            throw new IllegalArgumentException("No se puede registrar un empleado menor de edad.");
        }

        // Generar una contraseña aleatoria para el nuevo empleado
        String contraseniaGenerada = generarContraseniaAleatoria();

        // 3. Obtener (o crear) el rol EMPLEADO
        Rol rolEmpleado= rolRepository.findByRol("EMPLEADO")
                .orElseGet(() -> {
                    Rol r = new Rol();
                    r.setRol("EMPLEADO");
                    return rolRepository.save(r);
                });

        // 4. Crear el usuario con ese rol y la contraseña hasheada
        Usuario nuevoUsuario = new Usuario();
        nuevoUsuario.setMail(staffDTO.getEmailStaff());
        nuevoUsuario.setPassword(passwordEncoder.encode(contraseniaGenerada));
        nuevoUsuario.setActivo(true);
        nuevoUsuario.setRol(rolEmpleado);

        Usuario usuarioGuardado = usuarioRepository.save(nuevoUsuario);


        // Se busca la Unidad de Venta en la base de datos
        UnidadVenta unidadVenta = unidadVentaRepository.findById(staffDTO.getIdUnidadVenta())
                .orElseThrow(() -> new IllegalArgumentException("ERROR: Unidad de venta no encontrada"));


        // Creo el staff y lo registro
        Staff staff;

        if (staffDTO instanceof CajeroDTO caDTO) {
            System.out.println("Mapeando a Cajero");
            staff = modelMapper.map(caDTO, Cajero.class);
        } else if (staffDTO instanceof CocineroDTO coDTO) {
            System.out.println("Mapeando a Cocinero");
            staff = modelMapper.map(coDTO, Cocinero.class);
        } else {
            throw new IllegalArgumentException("Tipo de empleado desconocido.");
        }

        staff.setUnidadVenta(unidadVenta);

        staff.setUsuario(usuarioGuardado);

        Staff staffGuardado = staffRepository.save(staff);

        // Enviar correo con las credenciales al empleado
        try {
            mailService.enviarCorreoCredenciales(staffDTO.getEmailStaff(), staffDTO.getEmailStaff(), contraseniaGenerada);
            System.out.println("Se envió el correo de credenciales a: " + staffDTO.getEmailStaff());
        } catch (Exception e) {
            log.error("Error al enviar correo de credenciales a {}: {}", staffDTO.getEmailStaff(), e.getMessage());
        }

        return staffGuardado;
    }


    public Staff modificarStaff(StaffDTO staffDTO) {
        // 1. Cargo el empleado existente
        Staff staff = staffRepository.findById(staffDTO.getIdStaff())
                .orElseThrow(() -> new IllegalArgumentException("ERROR: Empleado no encontrado"));

        // 2. Si cambió el DNI, verifico que no lo tenga otro empleado
        staffRepository.findByDni(staffDTO.getDni()).ifPresent(otro -> {
            if (otro.getIdStaff() != staff.getIdStaff()) {
                throw new IllegalArgumentException("Ya existe un empleado registrado con ese dni.");
            }
        });

        // 3. Verifico que el empleado sea mayor de edad
        Period edad = Period.between(staffDTO.getFechaNacimiento(), LocalDate.now());
        if (edad.getYears() < 18) {
            throw new IllegalArgumentException("No se puede modificar a un empleado menor de edad.");
        }

        // 4. Actualizo los campos comunes
        staff.setDni(staffDTO.getDni());
        staff.setNombre(staffDTO.getNombre());
        staff.setApellido(staffDTO.getApellido());
        staff.setFechaNacimiento(staffDTO.getFechaNacimiento());
        staff.setSueldoBase(staffDTO.getSueldoBase());

        // 4. Actualizo la unidad de venta si cambió
        if (staffDTO.getIdUnidadVenta() != null) {
            UnidadVenta unidadVenta = unidadVentaRepository.findById(staffDTO.getIdUnidadVenta())
                    .orElseThrow(() -> new IllegalArgumentException("ERROR: Unidad de venta no encontrada"));
            staff.setUnidadVenta(unidadVenta);
        }

        // 5. Actualizo los campos propios de cada tipo
        if (staff instanceof Cajero cajero && staffDTO instanceof CajeroDTO caDTO) {
            cajero.setTurno(caDTO.getTurno());
        } else if (staff instanceof Cocinero cocinero && staffDTO instanceof CocineroDTO coDTO) {
            cocinero.setCategoria(coDTO.getCategoria());
            cocinero.setEspecialidad(coDTO.getEspecialidad());
        }

        return staffRepository.save(staff);
    }

    public void darBajaEmpleado(StaffDTO staffDTO) {
        Staff staff = staffRepository.findById(staffDTO.getIdStaff())
                .orElseThrow(() -> new IllegalArgumentException("ERROR: Empleado no encontrado"));

        staff.setFechaEgreso(LocalDate.now());
        staffRepository.save(staff);

        Usuario usuario = staff.getUsuario();
        if (usuario != null) {
            usuario.setActivo(false);
            usuarioRepository.save(usuario);
        }
    }

    @Override
    public List<Staff> getStaffsDadosDeBaja() {
        return staffRepository.findByFechaEgresoIsNotNull();
    }

    @Override
    public boolean reactivar(long idStaff) {
        try {
            Staff staff = staffRepository.findById(idStaff).orElse(null);

            if (staff == null) {
                log.warn("No se encontró un empleado con id {}.", idStaff);
                return false;
            }

            if (staff.getFechaEgreso() == null) {
                log.warn("El empleado con id {} no está dado de baja.", idStaff);
                return false;
            }

            staff.setFechaEgreso(null);
            staffRepository.save(staff);

            Usuario usuario = staff.getUsuario();
            if (usuario != null) {
                usuario.setActivo(true);
                usuarioRepository.save(usuario);
            }

            log.info("Empleado con id {} reactivado con éxito.", idStaff);
            return true;
        } catch (DataAccessException e) {
            log.error("Error en la base de datos al reactivar el empleado con id {}", idStaff, e);
            return false;
        }
    }

    @Override
    public StaffDTO obtenerDTOPorId(int idStaff) {
        Staff staff = staffRepository.findById(idStaff)
                .orElseThrow(() -> new IllegalArgumentException("ERROR: Empleado no encontrado"));

        StaffDTO staffDTO;
        if (staff instanceof Cajero cajero) {
            CajeroDTO cajeroDTO = modelMapper.map(staff, CajeroDTO.class);
            if (staff.getUnidadVenta() != null) {
                cajeroDTO.setIdUnidadVenta(staff.getUnidadVenta().getIdUnidadVenta());
            }
            cajeroDTO.setTurno(cajero.getTurno());
            staffDTO = cajeroDTO;
        } else if (staff instanceof Cocinero cocinero) {
            CocineroDTO cocineroDTO = modelMapper.map(staff, CocineroDTO.class);
            if (staff.getUnidadVenta() != null) {
                cocineroDTO.setIdUnidadVenta(staff.getUnidadVenta().getIdUnidadVenta());
            }
            cocineroDTO.setCategoria(cocinero.getCategoria());
            cocineroDTO.setEspecialidad(cocinero.getEspecialidad());
            staffDTO = cocineroDTO;
        } else {
            throw new IllegalArgumentException("Tipo de empleado desconocido");
        }
        return staffDTO;
    }

    @Override
    public void empleadoCambiarContrasenia(int idUsuario, String contraseniaActual, String nuevaContrasenia, String confirmarContrasenia) {
        Usuario usuario = usuarioRepository.findById(idUsuario)
                .orElseThrow(() -> new IllegalArgumentException("Usuario no encontrado"));

        // 1. Validar contraseña actual
        if (!passwordEncoder.matches(contraseniaActual, usuario.getPassword())) {
            throw new IllegalArgumentException("La contraseña actual es incorrecta");
        }

        // 2. Validar que coincidan
        if (!nuevaContrasenia.equals(confirmarContrasenia)) {
            throw new IllegalArgumentException("La nueva contraseña y la confirmación no coinciden");
        }

        // 3. Validar que sea diferente
        if (passwordEncoder.matches(nuevaContrasenia, usuario.getPassword())) {
            throw new IllegalArgumentException("La nueva contraseña debe ser diferente a la actual");
        }

        // 4. Validar complejidad
        if (!nuevaContrasenia.matches("^(?=.*[A-Z])(?=.*[a-z])(?=.*\\d).{8,}$")) {
            throw new IllegalArgumentException("La contraseña debe tener al menos 8 caracteres, una mayúscula, una minúscula y un número");
        }

        // 5. Guardar la nueva contraseña encriptada
        usuario.setPassword(passwordEncoder.encode(nuevaContrasenia));
        usuarioRepository.save(usuario);
    }

}
