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
        String url = System.getProperty("db.url",
                System.getenv().getOrDefault("DB_URL", "jdbc:mysql://localhost:3307/calidadSoftware2026"));
        String user = System.getProperty("db.user",
                System.getenv().getOrDefault("DB_USER", "root"));
        String password = System.getProperty("db.password",
                System.getenv().getOrDefault("DB_PASSWORD", "123456"));
        String schema = System.getProperty("db.schema",
                System.getenv().getOrDefault("DB_SCHEMA", "calidadSoftware2026"));

        // Configuración de la conexión para DBTestCase (PropertiesBasedJdbcDatabaseTester)
        System.setProperty(PropertiesBasedJdbcDatabaseTester.DBUNIT_DRIVER_CLASS, "com.mysql.cj.jdbc.Driver");
        System.setProperty(PropertiesBasedJdbcDatabaseTester.DBUNIT_CONNECTION_URL, url);
        System.setProperty(PropertiesBasedJdbcDatabaseTester.DBUNIT_USERNAME, user);
        System.setProperty(PropertiesBasedJdbcDatabaseTester.DBUNIT_PASSWORD, password);
        System.setProperty(PropertiesBasedJdbcDatabaseTester.DBUNIT_SCHEMA, schema);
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

    // =========================================================================
    // UPDATE
    // =========================================================================
    
    @Test
    public void testUpdatePassword_Existente() throws Exception {
        Usuario datosPassword = new Usuario(null, "uno@correo.com", "nuevaPassword99", 1);

        Usuario actualizado = servicio.updateUser(datosPassword);

        assertThat(actualizado).isNotNull();
        assertThat(actualizado.getId()).isEqualTo(1);
        assertThat(actualizado.getNombre()).isEqualTo("Usuario Uno");
        assertThat(actualizado.getPassword()).isEqualTo("nuevaPassword99");

        assertTablaIgualA("update_password.xml");
    }

    // =========================================================================
    // DELETE
    // =========================================================================
    @Test
    public void testDeleteUser_Existente() throws Exception {
        boolean eliminado = servicio.deleteUser(2);

        assertThat(eliminado).isTrue();
        assertThat(servicio.findUserById(2)).isNull();

        assertTablaIgualA("delete.xml");
    }

}
