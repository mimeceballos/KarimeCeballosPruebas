//////// Prompts Utilizados para las pruebas en cirlce-ci

Prompt: He integrado circle-ci al proyecto y ahora necesito realizar las pruebas mediante esa herramienta. Crea un paso por cada tipo de prueba con el nombre de "Ejecutando pruebas de integracion" y usando ese estilo para las funcionales y unitarias. Cada paso debe mostrar en su salida el nombre de la prueba
    Resultado: Se realizaron modificaciones al proyecto para integrar las pruebas automatizadas con CircleCI. Se revisaron los archivos de configuración, las dependencias de Maven y las clases de pruebas unitarias e integración. Se creó un registro para mostrar el nombre de cada prueba ejecutada y se modificaron los archivos necesarios para configurar tres tipos de pruebas: unitarias, de integración y funcionales. También se actualizó el archivo config.yml para ejecutar las pruebas desde CircleCI.

Prompt: Ahora habilita la pestaña "Tests" de Circle-Ci y ejecuta store_test_results en el archivo config.yml para que muestre los resultados en el tab "tests"
    Resultado: Se modificó el archivo .circleci/config.yml para habilitar la publicación de resultados de pruebas en la pestaña Tests de CircleCI. Se agregó la instrucción store_test_results, configurada para recopilar los reportes generados por Maven en target/surefire-reports.

Prompt: Verifica en el pom.xml y en los pasos que no haya nada que impida o borre los reportes antes de publicarlos. Los tres pasos corren mvn test por separado; confirma que los XML de las tres clases se acumulan en la misma carpeta y que los tres tipos aparecerán en la pestaña Tests. No cambies los nombres de los pasos existentes ni las pruebas que ejecutan.
    Resultados: Se verificó que la configuración de Maven y CircleCI permite generar y conservar los reportes XML de los tres tipos de pruebas: unitarias, de integración y funcionales. Se confirmó que los reportes se almacenan en target/surefire-reports y que store_test_results utiliza esa carpeta para publicarlos en la pestaña Tests de CircleCI.



//////// Prompts Utilizados para la Creación de las Pruebas


Prompt: Quiero hacer un insert  a la base de datos, desde el main de App.java
    Resultado: Se implementó el código en App.java para insertar un nuevo Usuario en MySQL usando DAOUsuarioMySQL. Además, se corrigió la estructura de paquetes Maven, se añadieron los imports de JDBC y la dependencia del conector de MySQL en el pom.xml, y se entregaron los datos de conexión y el script SQL necesarios para ejecutarlo.

Prompt: Tengo este error al ejecutar el App.java 
Error al realizar el insert: Error al guardar usuario: juan.perez@correo.com
java.lang.RuntimeException: Error al guardar usuario: juan.perez@correo.com
at com.fca.calidad.unitcrud.dao.DAOUsuarioMySQL.save(DAOUsuarioMySQL.java:78)
at com.fca.calidad.App.main(App.java:18)
    Resultado: Se diagnosticó que la conexión a MySQL funcionó, pero la consulta falló porque la tabla Usuario no existe en la base de datos calidadSoftware2026 (o difiere en mayúsculas/nombre). Para solucionarlo, se proporcionó el script SQL CREATE TABLE correspondiente y una actualización en el bloque catch de App.java para imprimir la causa raíz exacta de MySQL.

Prompt: Me sale este error
PS C:\Users\karim\OneDrive\Escritorio\Calidad\prueba>  c:; cd 'c:\Users\karim\OneDrive\Escritorio\Calidad\prueba'; & 'C:\Users\karim\.antigravity-ide\extensions\redhat.java-1.58.0-win32-x64\jre\25.0.4.1-win32-x86_64\bin\java.exe'
    Resultado: Se solucionó el error agregando la creación automática de la tabla Usuario (CREATE TABLE IF NOT EXISTS) dentro del constructor de DAOUsuarioMySQL.java. Además, se configuró un correo electrónico dinámico en App.java usando System.currentTimeMillis() para permitir múltiples ejecuciones seguidas sin errores por datos duplicados.

Prompt: Crea la clase de pruebas de integración de UsuarioServicio.java con DBUnit y creando la conexión con DBTestCase
    Resultado: Se crearon las pruebas de integración para UsuarioServicio.java en UsuarioServicioIntegrationTest.java extendiendo DBTestCase de DBUnit, junto con las dependencias necesarias en pom.xml y un archivo dataset.xml con datos iniciales. La clase configura la conexión a MySQL (localhost:3307), restaura la tabla Usuario antes de cada prueba mediante CLEAN_INSERT, y verifica las operaciones CRUD y validaciones de negocio contra la base de datos.

Prompt: En ese mismo archivo de UsuarioServicioIntegrationTest.java crea el camino feliz y verifica que tenga las pruebas de create, delete, find y update
    Resultado: Se agregó la prueba integral testCaminoFelizCRUD en UsuarioServicioIntegrationTest.java para ejecutar el ciclo completo de creación, búsqueda, actualización y eliminación (Create -> Find -> Update -> Delete) de un usuario en MySQL verificando los registros con DBUnit. Asimismo, se reorganizó el archivo en secciones para confirmar que todas las operaciones individuales (create, find, update y delete) cuentan con sus respectivos casos de prueba.

Prompt: Me sale este error
org.junit.platform.commons.JUnitException: TestEngine with ID 'junit-jupiter' failed to discover tests
    Resultado: Se diagnosticó un conflicto de versiones entre junit-platform-engine y junit-platform-launcher en el classpath. Para solucionarlo, se actualizó el pom.xml agregando junit-bom (6.0.3), declarando explícitamente junit-platform-launcher y actualizando maven-surefire-plugin a la versión 3.5.2, indicando finalmente limpiar el workspace de Java en VS Code para aplicar los cambios.

Prompt: Crea los xml de los metodos create, update, find y delete
    Resultado: Se crearon los cuatro archivos XML de estado esperado (create.xml, find.xml, update.xml y delete.xml) en src/test/resources/ tomando como base dataset.xml. Además, se integraron en UsuarioServicioIntegrationTest.java mediante un método auxiliar con org.dbunit.Assertion para validar automáticamente que el estado real de la tabla Usuario en MySQL coincida con cada XML tras ejecutar las pruebas CRUD.

Prompt: Modifica el archivo de UsuarioServicioIntegrationTest.java para que compare la tabla de la BD con los xml utilizando assertTablaIgualA segun corresponda
    Resultado: Se implementó el método assertTablaIgualA(...) en UsuarioServicioIntegrationTest.java usando Assertion.assertEquals (y assertEqualsIgnoreCols para ignorar el id autoincremental al crear), conectándolo a todas las pruebas CRUD y al camino feliz para validar que la tabla Usuario de la base de datos coincida con create.xml, find.xml, update.xml y delete.xml.

Prompt: Quiero crear las pruebas funcionales utilizando esta URL https://mern-crud-mpfr.onrender.com/, el navegador de google chrome y selenium 4.54. Haz las pruebas de crear un usuario, el camino feliz y crear un usuario con un correo ya existente
    Resultado: Se agregó la dependencia selenium-java (versión 4.54.0) al archivo pom.xml, pero la creación de la clase de pruebas quedó en pausa porque no se pudo conectar con Google Chrome para inspeccionar los selectores del DOM (DevToolsActivePort no encontrado), solicitando al usuario activar la depuración remota en chrome://inspect/#remote-debugging para continuar.

Prompt: listo/ vuelve a intentar
    Resultado: Después de permitir la depuración remota en Chrome e inspeccionar la aplicación web, se creó MernCrudFunctionalTest.java con los selectores exactos de Semantic UI implementando testCrearUsuario, testCaminoFeliz (crear, verificar, editar y eliminar) y testCrearUsuarioConCorreoExistente.

Prompt: Crea las pruebas funcionales en MernCrudFunctionalTest.java junto con el camino feliz y no feliz para crear un usuario, editar un usuario y encontrar un usuario. Si alguno de estos ya existe, verifica que esté correcto y modificalo si es necesario. Manten los criterios de la prueba pasada, usando seleniun 4.54 y google chrome
    Resultado: Se inspeccionó el flujo de edición en el navegador y se actualizó MernCrudFunctionalTest.java agregando pruebas de camino feliz y no feliz para crear (éxito vs. correo duplicado), editar (actualización válida vs. correo duplicado) y encontrar un usuario (existente vs. inexistente), manteniendo el flujo CRUD completo (testCaminoFeliz), métodos auxiliares reutilizables y la limpieza automática en @AfterEach.

Prompt: Crea las pruebas unitarias utilizando mockito para la clase UsuarioServicio. Crea un método @test por prueba. Crea el camino feliz y no feliz para crear un usuario, borrar un usuario y actualizar la contraseña. De igual forma crea las pruebas unitarias para buscar un usuario por email, una por ID y la última buscar todos
    Resultado: Se creó UsuarioServicioTest.java usando @ExtendWith(MockitoExtension.class), @Mock sobre IDAOUsuario e @InjectMocks sobre UsuarioServicio, implementando un método @Test independiente para cada escenario: caminos feliz y no feliz de creación (createUser), eliminación (deleteUser) y actualización de contraseña (updateUser), además de las consultas por correo (findUserByEmail), por ID (findUserById) y listado completo (findAllUsers).

Prompt: "Verifica que los archivos que usen dbunit TODOS esten haciendo las pruebas mediante comparaciones en archivos XML, si falta alguno, créalo y revisa que los existentes estén correctos. Crea las pruebas para crear un usuario, borrar un usuario, actualizar la contraseña, buscar por email y buscar todos. Recuerda ejecutar las pruebas comparando xml"
    Resultado: Se revisaron los XML existentes de UsuarioServicioIntegrationTest.java contra el esquema de la tabla Usuario, se crearon cinco nuevos archivos XML (update_password.xml, find_by_email.xml, find_by_id.xml, camino_feliz_create.xml y camino_feliz_update.xml) y se actualizaron todas las pruebas CRUD y consultas para comparar tanto la tabla en base de datos como los objetos devueltos contra los XML (dejando pendiente su ejecución local por falta de acceso a MySQL en la terminal).

Prompt: Crea en el archivo MernCrudFunctionalTest.java las pruebas unitarias para actualizar un correo inválida y para borrar un usuario, aprte de la prueba de eliminar por email
    Resultado: Se agregaron cuatro pruebas en MernCrudFunctionalTest.java junto con métodos auxiliares reutilizables: actualización con correo inválido validando validationMessage HTML5 (testEditarUsuario_CorreoInvalido_CaminoNoFeliz), borrado exitoso de usuario (testBorrarUsuario_CaminoFeliz), cancelación del modal de borrado (testBorrarUsuario_Cancelar_CaminoNoFeliz) y eliminación buscando la fila por correo electrónico (testEliminarUsuarioPorEmail).

Prompt: "corrige este error en la prueba de testCaminoFeliz en MernCrudFunctionalTest.java [TimeoutException esperando visibilidad de div.ui.green.success.message o invisibilidad del modal]"
    Resultado: Se identificó que el modal Edit User se abría antes de que terminara la petición asíncrona GET /api/users/:id que precarga los datos del usuario, causando que el formulario se enviara incompleto. Para solucionarlo, se modificó abrirModalEditar para esperar explícitamente a que email, name, age y Gender carguen sus valores previos, y se reforzó limpiarYEscribir confirmando el nuevo texto mediante ExpectedConditions.attributeToBe.

Prompt: De igual forma corrige estos errorer en MernCrudFunctionalTest.java [TimeoutException esperando visibilidad de div.ui.yellow.warning.message]
    Resultado: Se verificó en vivo que el selector de advertencia era correcto, pero fallaba por condiciones de carrera con las animaciones de Semantic UI y las cargas asíncronas. Se actualizaron las esperas en abrirModalAgregar, abrirModalEditar (con tolerancia a StaleElementReferenceException), llenarFormularioUsuario (esperando el cierre del desplegable de género) y en los métodos de cierre/eliminación (esperando la desaparición del dimmer del modal), además de aislar la limpieza de usuarios en tearDown.
