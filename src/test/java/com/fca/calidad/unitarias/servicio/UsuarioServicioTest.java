package com.fca.calidad.unitarias.servicio;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import java.util.Arrays;
import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.fca.calidad.unitarias.servicio.UsuarioServicio;
import com.fca.calidad.unitcrud.dao.IDAOUsuario;
import com.fca.calidad.unitcrud.modelo.Usuario;

@ExtendWith(MockitoExtension.class)
public class UsuarioServicioTest {

    @Mock
    private IDAOUsuario dao;

    @InjectMocks
    private UsuarioServicio servicio;

    private Usuario usuarioEjemplo;

    @BeforeEach
    public void setUp() {
        usuarioEjemplo = new Usuario("Juan Perez", "juan@correo.com", "password123", 1);
    }

    // =========================================================================
    // 1. CREAR USUARIO (Camino feliz y caminos no felices)
    // =========================================================================

    @Test
    public void testCreateUser_CaminoFeliz() {
        when(dao.findUserByEmail("juan@correo.com")).thenReturn(null);
        when(dao.save(any(Usuario.class))).thenReturn(1);

        Usuario creado = servicio.createUser("Juan Perez", "juan@correo.com", "password123");

        assertThat(creado).isNotNull();
        assertThat(creado.getId()).isEqualTo(1);
        assertThat(creado.getNombre()).isEqualTo("Juan Perez");
        assertThat(creado.getEmail()).isEqualTo("juan@correo.com");
        assertThat(creado.getPassword()).isEqualTo("password123");

        verify(dao).findUserByEmail("juan@correo.com");
        verify(dao).save(any(Usuario.class));
    }

    @Test
    public void testCreateUser_CorreoExistente_CaminoNoFeliz() {
        when(dao.findUserByEmail("juan@correo.com")).thenReturn(usuarioEjemplo);

        Usuario resultado = servicio.createUser("Otro Nombre", "juan@correo.com", "otraPass123");

        assertThat(resultado).isNotNull();
        assertThat(resultado.getId()).isEqualTo(1);
        assertThat(resultado.getNombre()).isEqualTo("Juan Perez");

        verify(dao).findUserByEmail("juan@correo.com");
        verify(dao, never()).save(any(Usuario.class));
    }

    @Test
    public void testCreateUser_NombreVacio_CaminoNoFeliz() {
        Usuario resultado = servicio.createUser("   ", "nuevo@correo.com", "password123");

        assertThat(resultado).isNull();
        verifyNoInteractions(dao);
    }

    @Test
    public void testCreateUser_EmailInvalido_CaminoNoFeliz() {
        Usuario resultado = servicio.createUser("Nuevo Usuario", "correoSinArroba.com", "password123");

        assertThat(resultado).isNull();
        verifyNoInteractions(dao);
    }

    @Test
    public void testCreateUser_PasswordInvalida_CaminoNoFeliz() {
        Usuario resultado = servicio.createUser("Nuevo Usuario", "nuevo@correo.com", "corta");

        assertThat(resultado).isNull();
        verifyNoInteractions(dao);
    }

    // =========================================================================
    // 2. BORRAR USUARIO (Camino feliz y camino no feliz)
    // =========================================================================

    @Test
    public void testDeleteUser_CaminoFeliz() {
        when(dao.findById(1)).thenReturn(usuarioEjemplo);
        when(dao.deleteById(1)).thenReturn(true);

        boolean eliminado = servicio.deleteUser(1);

        assertThat(eliminado).isTrue();
        verify(dao).findById(1);
        verify(dao).deleteById(1);
    }

    @Test
    public void testDeleteUser_UsuarioNoExiste_CaminoNoFeliz() {
        when(dao.findById(999)).thenReturn(null);

        boolean eliminado = servicio.deleteUser(999);

        assertThat(eliminado).isFalse();
        verify(dao).findById(999);
        verify(dao, never()).deleteById(anyInt());
    }

    // =========================================================================
    // 3. ACTUALIZAR CONTRASEÑA (Camino feliz y caminos no felices)
    // =========================================================================

    @Test
    public void testUpdatePassword_CaminoFeliz() {
        Usuario datosActualizados = new Usuario(null, "juan@correo.com", "nuevaPass123", 1);

        when(dao.findById(1)).thenReturn(usuarioEjemplo);
        when(dao.update(any(Usuario.class))).thenAnswer(invocation -> invocation.getArgument(0));

        Usuario resultado = servicio.updateUser(datosActualizados);

        assertThat(resultado).isNotNull();
        assertThat(resultado.getId()).isEqualTo(1);
        assertThat(resultado.getPassword()).isEqualTo("nuevaPass123");
        assertThat(resultado.getNombre()).isEqualTo("Juan Perez");

        verify(dao).findById(1);
        verify(dao).update(usuarioEjemplo);
    }

    @Test
    public void testUpdatePassword_LongitudInvalida_CaminoNoFeliz() {
        Usuario datosPasswordInvalida = new Usuario(null, "juan@correo.com", "123", 1);

        when(dao.findById(1)).thenReturn(usuarioEjemplo);
        when(dao.update(any(Usuario.class))).thenAnswer(invocation -> invocation.getArgument(0));

        Usuario resultado = servicio.updateUser(datosPasswordInvalida);

        // No debe modificar la contraseña original si no cumple la longitud de 8 a 16 caracteres
        assertThat(resultado).isNotNull();
        assertThat(resultado.getPassword()).isEqualTo("password123");

        verify(dao).findById(1);
        verify(dao).update(usuarioEjemplo);
    }

    @Test
    public void testUpdatePassword_UsuarioNoExiste_CaminoNoFeliz() {
        Usuario inexistente = new Usuario("Fantasma", "fantasma@correo.com", "nuevaPass123", 999);

        when(dao.findById(999)).thenReturn(null);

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
        when(dao.findUserByEmail("juan@correo.com")).thenReturn(usuarioEjemplo);

        Usuario encontrado = servicio.findUserByEmail("juan@correo.com");

        assertThat(encontrado).isNotNull();
        assertThat(encontrado.getId()).isEqualTo(1);
        assertThat(encontrado.getNombre()).isEqualTo("Juan Perez");
        assertThat(encontrado.getEmail()).isEqualTo("juan@correo.com");

        verify(dao).findUserByEmail("juan@correo.com");
    }

    @Test
    public void testFindUserById() {
        when(dao.findById(1)).thenReturn(usuarioEjemplo);

        Usuario encontrado = servicio.findUserById(1);

        assertThat(encontrado).isNotNull();
        assertThat(encontrado.getId()).isEqualTo(1);
        assertThat(encontrado.getEmail()).isEqualTo("juan@correo.com");

        verify(dao).findById(1);
    }

    @Test
    public void testFindAllUsers() {
        Usuario usuarioDos = new Usuario("Ana Lopez", "ana@correo.com", "password456", 2);
        when(dao.findAll()).thenReturn(Arrays.asList(usuarioEjemplo, usuarioDos));

        List<Usuario> usuarios = servicio.findAllUsers();

        assertThat(usuarios).hasSize(2);
        assertThat(usuarios).extracting(Usuario::getEmail)
                .containsExactly("juan@correo.com", "ana@correo.com");

        verify(dao).findAll();
    }
}
