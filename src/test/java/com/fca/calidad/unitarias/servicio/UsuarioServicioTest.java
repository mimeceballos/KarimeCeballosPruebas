package com.fca.calidad.unitarias.servicio;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.nullable;
import static org.mockito.Mockito.lenient;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.fca.calidad.unitcrud.dao.IDAOUsuario;
import com.fca.calidad.unitcrud.modelo.Usuario;

@ExtendWith(MockitoExtension.class)
public class UsuarioServicioTest {

    @Mock
    private IDAOUsuario dao;

    @InjectMocks
    private UsuarioServicio servicio;

    private HashMap<Integer, Usuario> baseDeDatos;
    private int secuenciaId;
    private Usuario usuarioEjemplo;

    @BeforeEach
    public void setUp() {
        baseDeDatos = new HashMap<>();
        secuenciaId = 0;
        usuarioEjemplo = new Usuario("Juan Perez", "juan@correo.com", "password123", 1);

        configurarMockBaseDeDatos();
    }

    private void configurarMockBaseDeDatos() {
        lenient().when(dao.save(any(Usuario.class))).thenAnswer(invocation -> {
            Usuario u = invocation.getArgument(0);
            int id = ++secuenciaId;
            Usuario guardado = new Usuario(u.getNombre(), u.getEmail(), u.getPassword(), id);
            baseDeDatos.put(id, guardado);
            return id;
        });

        lenient().when(dao.findById(anyInt())).thenAnswer(invocation -> {
            int id = invocation.getArgument(0);
            return baseDeDatos.get(id);
        });

        lenient().when(dao.findUserByEmail(nullable(String.class))).thenAnswer(invocation -> {
            String email = invocation.getArgument(0);
            if (email == null) {
                return null;
            }
            return baseDeDatos.values().stream()
                    .filter(u -> email.equals(u.getEmail()))
                    .findFirst()
                    .orElse(null);
        });

        lenient().when(dao.findAll()).thenAnswer(invocation -> new ArrayList<>(baseDeDatos.values()));

        lenient().when(dao.update(any(Usuario.class))).thenAnswer(invocation -> {
            Usuario u = invocation.getArgument(0);
            if (!baseDeDatos.containsKey(u.getId())) {
                return null;
            }
            Usuario actualizado = new Usuario(u.getNombre(), u.getEmail(), u.getPassword(), u.getId());
            baseDeDatos.put(u.getId(), actualizado);
            return actualizado;
        });

        lenient().when(dao.deleteById(anyInt())).thenAnswer(invocation -> {
            int id = invocation.getArgument(0);
            return baseDeDatos.remove(id) != null;
        });
    }

    private void guardarEnBaseDeDatos(Usuario usuario) {
        baseDeDatos.put(usuario.getId(), usuario);
        if (usuario.getId() > secuenciaId) {
            secuenciaId = usuario.getId();
        }
    }

    // =========================================================================
    // 1. CREAR USUARIO (Camino feliz y caminos no felices)
    // =========================================================================

    @Test
    public void testCreateUser_CaminoFeliz() {
        Usuario creado = servicio.createUser("Juan Perez", "juan@correo.com", "password123");

        assertThat(creado).isNotNull();
        assertThat(creado.getId()).isEqualTo(1);
        assertThat(creado.getNombre()).isEqualTo("Juan Perez");
        assertThat(creado.getEmail()).isEqualTo("juan@correo.com");
        assertThat(creado.getPassword()).isEqualTo("password123");
        assertThat(baseDeDatos).containsKey(1);
        assertThat(baseDeDatos.get(1).getEmail()).isEqualTo("juan@correo.com");

        verify(dao).findUserByEmail("juan@correo.com");
        verify(dao).save(any(Usuario.class));
    }

    @Test
    public void testCreateUser_CorreoExistente_CaminoNoFeliz() {
        guardarEnBaseDeDatos(usuarioEjemplo);

        Usuario resultado = servicio.createUser("Otro Nombre", "juan@correo.com", "otraPass123");

        assertThat(resultado).isNotNull();
        assertThat(resultado.getId()).isEqualTo(1);
        assertThat(resultado.getNombre()).isEqualTo("Juan Perez");
        assertThat(baseDeDatos).hasSize(1);

        verify(dao).findUserByEmail("juan@correo.com");
        verify(dao, never()).save(any(Usuario.class));
    }

    // =========================================================================
    // 2. BORRAR USUARIO (Camino feliz y camino no feliz)
    // =========================================================================

    @Test
    public void testDeleteUser_CaminoFeliz() {
        guardarEnBaseDeDatos(usuarioEjemplo);

        boolean eliminado = servicio.deleteUser(1);

        assertThat(eliminado).isTrue();
        assertThat(baseDeDatos).doesNotContainKey(1);
        verify(dao).findById(1);
        verify(dao).deleteById(1);
    }

    @Test
    public void testDeleteUser_UsuarioNoExiste_CaminoNoFeliz() {
        guardarEnBaseDeDatos(usuarioEjemplo);

        boolean eliminado = servicio.deleteUser(999);

        assertThat(eliminado).isFalse();
        assertThat(baseDeDatos).containsKey(1);
        verify(dao).findById(999);
        verify(dao, never()).deleteById(anyInt());
    }

    // =========================================================================
    // 3. ACTUALIZAR CONTRASEÑA (Camino feliz y caminos no felices)
    // =========================================================================

    @Test
    public void testUpdatePassword_CaminoFeliz() {
        guardarEnBaseDeDatos(usuarioEjemplo);
        Usuario datosActualizados = new Usuario(null, "juan@correo.com", "nuevaPass123", 1);

        Usuario resultado = servicio.updateUser(datosActualizados);

        assertThat(resultado).isNotNull();
        assertThat(resultado.getId()).isEqualTo(1);
        assertThat(resultado.getPassword()).isEqualTo("nuevaPass123");
        assertThat(resultado.getNombre()).isEqualTo("Juan Perez");
        assertThat(baseDeDatos.get(1).getPassword()).isEqualTo("nuevaPass123");

        verify(dao).findById(1);
        verify(dao).update(any(Usuario.class));
    }

    @Test
    public void testUpdatePassword_UsuarioNoExiste_CaminoNoFeliz() {
        Usuario inexistente = new Usuario("Fantasma", "fantasma@correo.com", "nuevaPass123", 999);

        assertThatThrownBy(() -> servicio.updateUser(inexistente))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("999");

        verify(dao).findById(999);
        verify(dao, never()).update(any(Usuario.class));
    }

    // =========================================================================
    // 4. BUSCAR POR EMAIL, POR ID Y BUSCAR TODOS
    // =========================================================================

    @Test
    public void testFindUserByEmail() {
        guardarEnBaseDeDatos(usuarioEjemplo);

        Usuario encontrado = servicio.findUserByEmail("juan@correo.com");

        assertThat(encontrado).isNotNull();
        assertThat(encontrado.getId()).isEqualTo(1);
        assertThat(encontrado.getNombre()).isEqualTo("Juan Perez");
        assertThat(encontrado.getEmail()).isEqualTo("juan@correo.com");

        verify(dao).findUserByEmail("juan@correo.com");
    }

    @Test
    public void testFindUserById() {
        guardarEnBaseDeDatos(usuarioEjemplo);

        Usuario encontrado = servicio.findUserById(1);

        assertThat(encontrado).isNotNull();
        assertThat(encontrado.getId()).isEqualTo(1);
        assertThat(encontrado.getEmail()).isEqualTo("juan@correo.com");

        verify(dao).findById(1);
    }

    @Test
    public void testFindAllUsers() {
        Usuario usuarioDos = new Usuario("Ana Lopez", "ana@correo.com", "password456", 2);
        guardarEnBaseDeDatos(usuarioEjemplo);
        guardarEnBaseDeDatos(usuarioDos);

        List<Usuario> usuarios = servicio.findAllUsers();

        assertThat(usuarios).hasSize(2);
        assertThat(usuarios).extracting(Usuario::getEmail)
                .containsExactlyInAnyOrder("juan@correo.com", "ana@correo.com");

        verify(dao).findAll();
    }
}
