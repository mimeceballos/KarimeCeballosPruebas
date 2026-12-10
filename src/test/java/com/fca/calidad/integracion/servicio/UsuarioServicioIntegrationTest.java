package com.fca.calidad.integracion.servicio;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.io.File;
import java.util.List;

import org.dbunit.Assertion;
import org.dbunit.DBTestCase;
import org.dbunit.PropertiesBasedJdbcDatabaseTester;
import org.dbunit.database.DatabaseConfig;
import org.dbunit.database.IDatabaseConnection;
import org.dbunit.dataset.IDataSet;
import org.dbunit.dataset.ITable;
import org.dbunit.dataset.xml.FlatXmlDataSetBuilder;
import org.dbunit.ext.mysql.MySqlDataTypeFactory;
import org.dbunit.ext.mysql.MySqlMetadataHandler;
import org.dbunit.operation.DatabaseOperation;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import com.fca.calidad.unitarias.servicio.UsuarioServicio;
import com.fca.calidad.unitcrud.dao.DAOUsuarioMySQL;
import com.fca.calidad.unitcrud.modelo.Usuario;

public class UsuarioServicioIntegrationTest extends DBTestCase {

    private DAOUsuarioMySQL dao;
    private UsuarioServicio servicio;

    public UsuarioServicioIntegrationTest() {
        // Configuración de la conexión para DBTestCase (PropertiesBasedJdbcDatabaseTester)
        System.setProperty(PropertiesBasedJdbcDatabaseTester.DBUNIT_DRIVER_CLASS, "com.mysql.cj.jdbc.Driver");
        System.setProperty(PropertiesBasedJdbcDatabaseTester.DBUNIT_CONNECTION_URL,
                "jdbc:mysql://localhost:3307/calidadSoftware2026");
        System.setProperty(PropertiesBasedJdbcDatabaseTester.DBUNIT_USERNAME, "root");
        System.setProperty(PropertiesBasedJdbcDatabaseTester.DBUNIT_PASSWORD, "123456");
        System.setProperty(PropertiesBasedJdbcDatabaseTester.DBUNIT_SCHEMA, "calidadSoftware2026");
    }

    @Override
    protected void setUpDatabaseConfig(DatabaseConfig config) {
        // Configuración específica para compatibilidad con MySQL 8
        config.setProperty(DatabaseConfig.PROPERTY_DATATYPE_FACTORY, new MySqlDataTypeFactory());
        config.setProperty(DatabaseConfig.PROPERTY_METADATA_HANDLER, new MySqlMetadataHandler());
    }

    @Override
    protected IDataSet getDataSet() throws Exception {
        return new FlatXmlDataSetBuilder().build(new File("src/test/resources/dataset.xml"));
    }

    @Override
    protected DatabaseOperation getSetUpOperation() throws Exception {
        return DatabaseOperation.CLEAN_INSERT;
    }

    @Override
    protected DatabaseOperation getTearDownOperation() throws Exception {
        return DatabaseOperation.DELETE_ALL;
    }

    @BeforeEach
    public void init() throws Exception {
        // Asegura que la tabla exista antes de que DBUnit ejecute CLEAN_INSERT
        dao = new DAOUsuarioMySQL();
        super.setUp();
        servicio = new UsuarioServicio(dao);
    }

    @AfterEach
    public void cleanUp() throws Exception {
        super.tearDown();
    }

    private ITable cargarTablaDesdeXml(String nombreArchivoXml) throws Exception {
        IDataSet expectedDataSet = new FlatXmlDataSetBuilder()
                .build(new File("src/test/resources/" + nombreArchivoXml));
        return expectedDataSet.getTable("Usuario");
    }

    private void assertComparacionTabla(ITable expectedTable, ITable actualTable, String... columnasIgnoradas)
            throws Exception {
        if (columnasIgnoradas != null && columnasIgnoradas.length > 0) {
            Assertion.assertEqualsIgnoreCols(expectedTable, actualTable, columnasIgnoradas);
        } else {
            Assertion.assertEquals(expectedTable, actualTable);
        }
    }

    private void assertTablaIgualA(String nombreArchivoXml, String... columnasIgnoradas) throws Exception {
        IDatabaseConnection dbConn = getConnection();
        try {
            ITable expectedTable = cargarTablaDesdeXml(nombreArchivoXml);
            ITable actualTable = dbConn.createDataSet().getTable("Usuario");
            assertComparacionTabla(expectedTable, actualTable, columnasIgnoradas);
        } finally {
            dbConn.close();
        }
    }

    private void assertConsultaIgualA(String sql, String nombreArchivoXml, String... columnasIgnoradas)
            throws Exception {
        IDatabaseConnection dbConn = getConnection();
        try {
            ITable expectedTable = cargarTablaDesdeXml(nombreArchivoXml);
            ITable actualTable = dbConn.createQueryTable("Usuario", sql);
            assertComparacionTabla(expectedTable, actualTable, columnasIgnoradas);
        } finally {
            dbConn.close();
        }
    }

    // =========================================================================
    // CAMINO FELIZ COMPLETO (Create -> Find -> Update -> Delete)
    // =========================================================================
    @Test
    public void testCaminoFelizCRUD() throws Exception {
        // 1. CREATE: crear un nuevo usuario válido y comparar con XML
        Usuario creado = servicio.createUser("Carlos Lopez", "carlos@correo.com", "secreta123");
        assertThat(creado).isNotNull();
        assertThat(creado.getId()).isPositive();
        assertTablaIgualA("camino_feliz_create.xml", "id");

        // 2. FIND: buscar al usuario creado por id y por email
        Usuario encontradoPorId = servicio.findUserById(creado.getId());
        assertThat(encontradoPorId).isNotNull();
        assertThat(encontradoPorId.getEmail()).isEqualTo("carlos@correo.com");

        Usuario encontradoPorEmail = servicio.findUserByEmail("carlos@correo.com");
        assertThat(encontradoPorEmail).isNotNull();
        assertThat(encontradoPorEmail.getNombre()).isEqualTo("Carlos Lopez");

        // 3. UPDATE: actualizar nombre y contraseña del usuario y comparar con XML
        Usuario datosActualizados = new Usuario("Carlos Editado", "carlos@correo.com", "nuevaClave123", creado.getId());
        Usuario actualizado = servicio.updateUser(datosActualizados);
        assertThat(actualizado).isNotNull();
        assertThat(actualizado.getNombre()).isEqualTo("Carlos Editado");
        assertThat(actualizado.getPassword()).isEqualTo("nuevaClave123");
        assertTablaIgualA("camino_feliz_update.xml", "id");

        // 4. DELETE: eliminar el usuario creado y verificar que la BD quede como al inicio
        boolean eliminado = servicio.deleteUser(creado.getId());
        assertThat(eliminado).isTrue();
        assertThat(servicio.findUserById(creado.getId())).isNull();
        assertTablaIgualA("find.xml");
    }

    // =========================================================================
    // CREATE
    // =========================================================================
    @Test
    public void testCreateUser_NuevoUsuario() throws Exception {
        // Arrange
        String nombre = "Usuario Tres";
        String email = "tres@correo.com";
        String password = "password789";

        // Act
        Usuario creado = servicio.createUser(nombre, email, password);

        // Assert
        assertThat(creado).isNotNull();
        assertThat(creado.getId()).isPositive();
        assertThat(creado.getNombre()).isEqualTo(nombre);
        assertThat(creado.getEmail()).isEqualTo(email);

        // Verificar directamente la tabla Usuario contra create.xml (ignorando id autoincremental)
        assertTablaIgualA("create.xml", "id");
    }

    @Test
    public void testCreateUser_EmailExistente_NoDuplica() throws Exception {
        // Act: "uno@correo.com" ya existe en dataset.xml con id = 1
        Usuario resultado = servicio.createUser("Otro Nombre", "uno@correo.com", "password999");

        // Assert: retorna el usuario existente sin insertar uno nuevo
        assertThat(resultado).isNotNull();
        assertThat(resultado.getId()).isEqualTo(1);
        assertThat(resultado.getNombre()).isEqualTo("Usuario Uno");

        assertTablaIgualA("find.xml");
    }

    @Test
    public void testCreateUser_DatosInvalidos_RetornaNull() throws Exception {
        assertThat(servicio.createUser("", "nuevo@correo.com", "password123")).isNull();
        assertThat(servicio.createUser("Nuevo", "correoSinArroba.com", "password123")).isNull();
        assertThat(servicio.createUser("Nuevo", "nuevo@correo.com", "corta")).isNull();
        assertThat(servicio.createUser("Nuevo", "nuevo@correo.com", "passwordDemasiadoLarga123")).isNull();

        assertTablaIgualA("find.xml");
    }

    // =========================================================================
    // FIND
    // =========================================================================
    @Test
    public void testFindAllUsers() throws Exception {
        List<Usuario> usuarios = servicio.findAllUsers();
        ITable expectedTable = cargarTablaDesdeXml("find.xml");

        assertThat(usuarios).hasSize(expectedTable.getRowCount());
        for (int i = 0; i < expectedTable.getRowCount(); i++) {
            assertThat(String.valueOf(usuarios.get(i).getId()))
                    .isEqualTo(String.valueOf(expectedTable.getValue(i, "id")));
            assertThat(usuarios.get(i).getNombre())
                    .isEqualTo(expectedTable.getValue(i, "nombre"));
            assertThat(usuarios.get(i).getEmail())
                    .isEqualTo(expectedTable.getValue(i, "email"));
            assertThat(usuarios.get(i).getPassword())
                    .isEqualTo(expectedTable.getValue(i, "password"));
        }

        assertTablaIgualA("find.xml");
    }

    @Test
    public void testFindUserByEmail() throws Exception {
        Usuario encontrado = servicio.findUserByEmail("dos@correo.com");
        ITable expectedTable = cargarTablaDesdeXml("find_by_email.xml");

        assertThat(encontrado).isNotNull();
        assertThat(String.valueOf(encontrado.getId()))
                .isEqualTo(String.valueOf(expectedTable.getValue(0, "id")));
        assertThat(encontrado.getNombre()).isEqualTo(expectedTable.getValue(0, "nombre"));
        assertThat(encontrado.getEmail()).isEqualTo(expectedTable.getValue(0, "email"));
        assertThat(encontrado.getPassword()).isEqualTo(expectedTable.getValue(0, "password"));

        assertThat(servicio.findUserByEmail("noexiste@correo.com")).isNull();

        assertConsultaIgualA(
                "SELECT id, nombre, email, password FROM Usuario WHERE email = 'dos@correo.com'",
                "find_by_email.xml");
        assertTablaIgualA("find.xml");
    }

    @Test
    public void testFindUserById() throws Exception {
        Usuario encontrado = servicio.findUserById(1);
        ITable expectedTable = cargarTablaDesdeXml("find_by_id.xml");

        assertThat(encontrado).isNotNull();
        assertThat(String.valueOf(encontrado.getId()))
                .isEqualTo(String.valueOf(expectedTable.getValue(0, "id")));
        assertThat(encontrado.getNombre()).isEqualTo(expectedTable.getValue(0, "nombre"));
        assertThat(encontrado.getEmail()).isEqualTo(expectedTable.getValue(0, "email"));
        assertThat(encontrado.getPassword()).isEqualTo(expectedTable.getValue(0, "password"));

        assertThat(servicio.findUserById(999)).isNull();

        assertConsultaIgualA(
                "SELECT id, nombre, email, password FROM Usuario WHERE id = 1",
                "find_by_id.xml");
        assertTablaIgualA("find.xml");
    }

    // =========================================================================
    // UPDATE (Datos generales y contraseña)
    // =========================================================================
    @Test
    public void testUpdateUser_Existente() throws Exception {
        // Arrange
        Usuario datosNuevos = new Usuario("Usuario Uno Editado", "uno@correo.com", "nuevaPass123", 1);

        // Act
        Usuario actualizado = servicio.updateUser(datosNuevos);

        // Assert
        assertThat(actualizado).isNotNull();
        assertThat(actualizado.getId()).isEqualTo(1);
        assertThat(actualizado.getNombre()).isEqualTo("Usuario Uno Editado");
        assertThat(actualizado.getPassword()).isEqualTo("nuevaPass123");

        // Verificar persistencia en BD contra update.xml
        assertTablaIgualA("update.xml");
    }

    @Test
    public void testUpdatePassword_Existente() throws Exception {
        // Arrange: solo se envía nueva contraseña válida (8-16 caracteres)
        Usuario datosPassword = new Usuario(null, "uno@correo.com", "nuevaPassword99", 1);

        // Act
        Usuario actualizado = servicio.updateUser(datosPassword);

        // Assert: conserva el nombre original y actualiza la contraseña en BD
        assertThat(actualizado).isNotNull();
        assertThat(actualizado.getId()).isEqualTo(1);
        assertThat(actualizado.getNombre()).isEqualTo("Usuario Uno");
        assertThat(actualizado.getPassword()).isEqualTo("nuevaPassword99");

        // Verificar contra update_password.xml
        assertTablaIgualA("update_password.xml");
    }

    @Test
    public void testUpdatePassword_LongitudInvalida_NoActualiza() throws Exception {
        // Arrange: contraseña menor a 8 caracteres no debe modificar la BD
        Usuario datosInvalidos = new Usuario(null, "uno@correo.com", "123", 1);

        // Act
        Usuario resultado = servicio.updateUser(datosInvalidos);

        // Assert: la contraseña permanece igual que en dataset.xml / find.xml
        assertThat(resultado).isNotNull();
        assertThat(resultado.getPassword()).isEqualTo("password123");

        assertTablaIgualA("find.xml");
    }

    @Test
    public void testUpdateUser_NoExistente_LanzaExcepcion() throws Exception {
        Usuario inexistente = new Usuario("Fantasma", "fantasma@correo.com", "password123", 999);

        assertThatThrownBy(() -> servicio.updateUser(inexistente))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("999");

        assertTablaIgualA("find.xml");
    }

    // =========================================================================
    // DELETE
    // =========================================================================
    @Test
    public void testDeleteUser_Existente() throws Exception {
        // Act
        boolean eliminado = servicio.deleteUser(2);

        // Assert
        assertThat(eliminado).isTrue();
        assertThat(servicio.findUserById(2)).isNull();

        // Verificar contra delete.xml
        assertTablaIgualA("delete.xml");
    }

    @Test
    public void testDeleteUser_NoExistente() throws Exception {
        boolean eliminado = servicio.deleteUser(999);

        assertThat(eliminado).isFalse();

        assertTablaIgualA("find.xml");
    }
}
