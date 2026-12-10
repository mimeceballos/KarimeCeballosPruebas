package com.fca.calidad.funcionales;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.Duration;
import java.util.ArrayList;
import java.util.List;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.openqa.selenium.By;
import org.openqa.selenium.Keys;
import org.openqa.selenium.StaleElementReferenceException;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

public class MernCrudFunctionalTest {

    private static final String BASE_URL = "https://mern-crud-mpfr.onrender.com/";

    private WebDriver driver;
    private WebDriverWait wait;
    private List<String> usuariosParaLimpiar;

    @BeforeEach
    public void setUp() {
        ChromeOptions options = new ChromeOptions();
        options.addArguments("--start-maximized");

        driver = new ChromeDriver(options);
        wait = new WebDriverWait(driver, Duration.ofSeconds(30));
        usuariosParaLimpiar = new ArrayList<>();

        driver.get(BASE_URL);
        // Espera a que cargue la tabla principal (útil ante cold start en Render)
        wait.until(ExpectedConditions.visibilityOfElementLocated(By.cssSelector("button.ui.green.button")));
        wait.until(ExpectedConditions.visibilityOfElementLocated(By.cssSelector("table.ui.single.line.table")));
    }

    @AfterEach
    public void tearDown() {
        if (driver != null) {
            try {
                cerrarModalSiEstaAbierto();
            } catch (Exception ignored) {
                // Evita enmascarar el fallo original de la prueba
            }
            for (String email : usuariosParaLimpiar) {
                try {
                    if (!buscarFilasPorEmail(email).isEmpty()) {
                        eliminarUsuarioPorEmail(email);
                    }
                } catch (Exception ignored) {
                    // Continúa limpiando los demás usuarios de prueba
                }
            }
            driver.quit();
        }
    }

    // =========================================================================
    // Métodos auxiliares
    // =========================================================================

    private String generarEmailUnico(String prefijo) {
        return prefijo + "." + System.currentTimeMillis() + "@correo.com";
    }

    private void abrirModalAgregar() {
        WebElement btnAddNew = wait.until(
                ExpectedConditions.elementToBeClickable(By.cssSelector("button.ui.green.button")));
        btnAddNew.click();
        WebElement modal = wait.until(
                ExpectedConditions.visibilityOfElementLocated(By.cssSelector("div.ui.tiny.modal.visible.active")));
        wait.until(ExpectedConditions.elementToBeClickable(modal.findElement(By.name("name"))));
    }

    private WebElement abrirModalEditar(String email) {
        WebElement fila = buscarFilaPorEmail(email);
        WebElement btnEdit = fila.findElement(By.cssSelector("button.ui.blue.button"));
        wait.until(ExpectedConditions.elementToBeClickable(btnEdit)).click();

        WebElement editModal = wait.until(ExpectedConditions.visibilityOfElementLocated(
                By.cssSelector("div.ui.tiny.modal.visible.active")));
        assertThat(editModal.findElement(By.cssSelector("div.header")).getText()).isEqualTo("Edit User");

        // Espera a que la petición asíncrona GET /api/users/:id cargue los datos actuales en el formulario
        wait.until(d -> {
            try {
                WebElement modalActual = d.findElement(By.cssSelector("div.ui.tiny.modal.visible.active"));
                String loadedEmail = modalActual.findElement(By.name("email")).getAttribute("value");
                String loadedName = modalActual.findElement(By.name("name")).getAttribute("value");
                String loadedAge = modalActual.findElement(By.name("age")).getAttribute("value");
                String loadedGender = modalActual.findElement(By.cssSelector("div[role='listbox'] div[role='alert']"))
                        .getText();
                return loadedEmail != null && email.equalsIgnoreCase(loadedEmail.trim())
                        && loadedName != null && !loadedName.isBlank()
                        && loadedAge != null && !loadedAge.isBlank()
                        && loadedGender != null && !loadedGender.isBlank()
                        && !"Gender".equalsIgnoreCase(loadedGender.trim());
            } catch (StaleElementReferenceException e) {
                return false;
            }
        });

        return driver.findElement(By.cssSelector("div.ui.tiny.modal.visible.active"));
    }

    private void limpiarYEscribir(WebElement input, String texto) {
        wait.until(ExpectedConditions.elementToBeClickable(input));
        input.click();
        input.sendKeys(Keys.chord(Keys.CONTROL, "a"));
        input.sendKeys(Keys.BACK_SPACE);
        String valorActual = input.getAttribute("value");
        if (valorActual != null && !valorActual.isEmpty()) {
            input.clear();
        }
        input.sendKeys(texto);
        wait.until(ExpectedConditions.attributeToBe(input, "value", texto));
    }

    private void llenarFormularioUsuario(String name, String email, String age, String gender) {
        WebElement modal = wait.until(
                ExpectedConditions.visibilityOfElementLocated(By.cssSelector("div.ui.tiny.modal.visible.active")));

        if (name != null) {
            limpiarYEscribir(modal.findElement(By.name("name")), name);
        }
        if (email != null) {
            limpiarYEscribir(modal.findElement(By.name("email")), email);
        }
        if (age != null) {
            limpiarYEscribir(modal.findElement(By.name("age")), age);
        }
        if (gender != null) {
            WebElement genderDropdown = modal.findElement(By.cssSelector("div[role='listbox'].ui.selection.dropdown"));
            wait.until(ExpectedConditions.elementToBeClickable(genderDropdown)).click();

            WebElement option = wait.until(ExpectedConditions.elementToBeClickable(
                    By.xpath("//div[contains(@class,'menu') and contains(@class,'visible')]//div[@role='option'][.//span[text()='" + gender + "']]")));
            option.click();
            wait.until(ExpectedConditions.invisibilityOfElementLocated(
                    By.cssSelector("div.ui.tiny.modal.visible.active div[role='listbox'] div.menu.visible")));
            wait.until(ExpectedConditions.textToBePresentInElementLocated(
                    By.cssSelector("div.ui.tiny.modal.visible.active div[role='listbox'] div[role='alert']"), gender));
        }
    }

    private void cerrarModalSiEstaAbierto() {
        List<WebElement> closeIcons = driver.findElements(
                By.cssSelector("div.ui.tiny.modal.visible.active i.close.icon"));
        if (!closeIcons.isEmpty() && closeIcons.get(0).isDisplayed()) {
            closeIcons.get(0).click();
            wait.until(ExpectedConditions.invisibilityOfElementLocated(
                    By.cssSelector("div.ui.tiny.modal.visible.active")));
            wait.until(ExpectedConditions.invisibilityOfElementLocated(
                    By.cssSelector("div.ui.page.modals.dimmer.visible.active")));
        }
    }

    private WebElement crearUsuario(String name, String email, String age, String gender) {
        abrirModalAgregar();
        llenarFormularioUsuario(name, email, age, gender);

        WebElement btnAdd = wait.until(ExpectedConditions.elementToBeClickable(
                By.cssSelector("div.ui.tiny.modal.visible.active button.ui.green.right.floated.button")));
        btnAdd.click();

        WebElement successMsg = wait.until(ExpectedConditions.visibilityOfElementLocated(
                By.cssSelector("div.ui.tiny.modal.visible.active div.ui.green.success.message")));
        usuariosParaLimpiar.add(email);
        return successMsg;
    }

    private void guardarEdicion() {
        WebElement btnSave = wait.until(ExpectedConditions.elementToBeClickable(
                By.cssSelector("div.ui.tiny.modal.visible.active button.ui.blue.right.floated.button")));
        btnSave.click();
    }

    private By filaPorTextoLocator(String texto) {
        return By.xpath("//table[contains(@class,'table')]//tbody/tr[td[contains(text(),'" + texto + "')]]");
    }

    private List<WebElement> buscarFilasPorEmail(String email) {
        return driver.findElements(filaPorTextoLocator(email));
    }

    private WebElement buscarFilaPorEmail(String email) {
        return wait.until(ExpectedConditions.visibilityOfElementLocated(filaPorTextoLocator(email)));
    }

    private List<WebElement> buscarFilasPorNombre(String nombre) {
        return driver.findElements(filaPorTextoLocator(nombre));
    }

    private WebElement buscarFilaPorNombre(String nombre) {
        return wait.until(ExpectedConditions.visibilityOfElementLocated(filaPorTextoLocator(nombre)));
    }

    private void abrirModalEliminar(WebElement fila) {
        WebElement btnDelete = fila.findElement(By.cssSelector("button.ui.black.button"));
        btnDelete.click();
        wait.until(ExpectedConditions.visibilityOfElementLocated(
                By.cssSelector("div.ui.modal.visible.active")));
    }

    private void confirmarEliminacion() {
        WebElement btnConfirmYes = wait.until(ExpectedConditions.elementToBeClickable(
                By.cssSelector("div.ui.modal.visible.active button.ui.red.button")));
        btnConfirmYes.click();
        wait.until(ExpectedConditions.invisibilityOfElementLocated(
                By.cssSelector("div.ui.modal.visible.active")));
        wait.until(ExpectedConditions.invisibilityOfElementLocated(
                By.cssSelector("div.ui.page.modals.dimmer.visible.active")));
    }

    private void cancelarEliminacion() {
        WebElement btnCancelNo = wait.until(ExpectedConditions.elementToBeClickable(
                By.cssSelector("div.ui.modal.visible.active button.ui.black.button")));
        btnCancelNo.click();
        wait.until(ExpectedConditions.invisibilityOfElementLocated(
                By.cssSelector("div.ui.modal.visible.active")));
        wait.until(ExpectedConditions.invisibilityOfElementLocated(
                By.cssSelector("div.ui.page.modals.dimmer.visible.active")));
    }

    private void eliminarUsuarioPorEmail(String email) {
        WebElement fila = buscarFilaPorEmail(email);
        abrirModalEliminar(fila);
        confirmarEliminacion();
        wait.until(ExpectedConditions.invisibilityOfElementLocated(filaPorTextoLocator(email)));
    }

    // =========================================================================
    // 1. CREAR USUARIO (Camino feliz y Camino no feliz)
    // =========================================================================

    @Test
    public void testCrearUsuario_CaminoFeliz() {
        String email = generarEmailUnico("ana");

        WebElement successMsg = crearUsuario("Ana Garcia", email, "24", "Female");

        assertThat(successMsg.getText()).contains("Nice one!");
        assertThat(successMsg.getText()).contains("Successfully added!");

        cerrarModalSiEstaAbierto();

        WebElement fila = buscarFilaPorEmail(email);
        assertThat(fila.getText()).contains("Ana Garcia");
        assertThat(fila.getText()).contains(email);
        assertThat(fila.getText()).contains("24");
        assertThat(fila.getText()).contains("f");
    }

    @Test
    public void testCrearUsuario_CorreoExistente_CaminoNoFeliz() {
        String emailExistente = generarEmailUnico("duplicado");

        // Precondición: crear un primer usuario con ese correo
        WebElement successMsg = crearUsuario("Usuario Original", emailExistente, "28", "Male");
        assertThat(successMsg.getText()).contains("Successfully added!");
        cerrarModalSiEstaAbierto();

        // Act: intentar crear otro usuario con el mismo correo
        abrirModalAgregar();
        llenarFormularioUsuario("Usuario Duplicado", emailExistente, "35", "Female");

        WebElement btnAdd = wait.until(ExpectedConditions.elementToBeClickable(
                By.cssSelector("div.ui.tiny.modal.visible.active button.ui.green.right.floated.button")));
        btnAdd.click();

        // Assert: verificar mensaje de advertencia por correo duplicado
        WebElement warningMsg = wait.until(ExpectedConditions.visibilityOfElementLocated(
                By.cssSelector("div.ui.tiny.modal.visible.active div.ui.yellow.warning.message")));
        assertThat(warningMsg.getText()).contains("Woah!");
        assertThat(warningMsg.getText()).contains("That email is already taken.");

        cerrarModalSiEstaAbierto();
        assertThat(buscarFilasPorEmail(emailExistente)).hasSize(1);
    }

    // =========================================================================
    // 2. EDITAR USUARIO (Camino feliz y Camino no feliz)
    // =========================================================================

    @Test
    public void testEditarUsuario_CaminoFeliz() {
        String email = generarEmailUnico("editar");

        // Precondición: crear el usuario que se va a editar
        crearUsuario("Laura Perez", email, "26", "Female");
        cerrarModalSiEstaAbierto();

        // Act: abrir el modal de edición y actualizar nombre y edad
        abrirModalEditar(email);
        llenarFormularioUsuario("Laura Actualizada", null, "29", null);
        guardarEdicion();

        wait.until(ExpectedConditions.or(
                ExpectedConditions.visibilityOfElementLocated(
                        By.cssSelector("div.ui.tiny.modal.visible.active div.ui.green.success.message")),
                ExpectedConditions.invisibilityOfElementLocated(
                        By.cssSelector("div.ui.tiny.modal.visible.active"))));
        cerrarModalSiEstaAbierto();

        // Assert: verificar cambios reflejados en la tabla
        wait.until(d -> buscarFilaPorEmail(email).getText().contains("Laura Actualizada"));
        WebElement filaEditada = buscarFilaPorEmail(email);
        assertThat(filaEditada.getText()).contains("Laura Actualizada");
        assertThat(filaEditada.getText()).contains("29");
    }

    @Test
    public void testEditarUsuario_CorreoExistente_CaminoNoFeliz() {
        String emailA = generarEmailUnico("usuario_a");
        String emailB = generarEmailUnico("usuario_b");

        // Precondición: crear dos usuarios distintos
        crearUsuario("Usuario A", emailA, "22", "Male");
        cerrarModalSiEstaAbierto();
        crearUsuario("Usuario B", emailB, "27", "Female");
        cerrarModalSiEstaAbierto();

        // Act: intentar editar Usuario B asignándole el correo que ya usa Usuario A
        abrirModalEditar(emailB);
        llenarFormularioUsuario(null, emailA, null, null);
        guardarEdicion();

        // Assert: el sistema muestra advertencia y no sobrescribe el correo original
        WebElement warningMsg = wait.until(ExpectedConditions.visibilityOfElementLocated(
                By.cssSelector("div.ui.tiny.modal.visible.active div.ui.yellow.warning.message")));
        assertThat(warningMsg.getText()).contains("Woah!");
        assertThat(warningMsg.getText()).contains("That email is already taken.");

        cerrarModalSiEstaAbierto();
        assertThat(buscarFilasPorEmail(emailB)).hasSize(1);
    }

    @Test
    public void testEditarUsuario_CorreoInvalido_CaminoNoFeliz() {
        String emailOriginal = generarEmailUnico("correo_invalido");

        // Precondición: crear un usuario válido
        crearUsuario("Mario Ruiz", emailOriginal, "25", "Male");
        cerrarModalSiEstaAbierto();

        // Act: abrir edición e intentar guardar un correo sin formato válido
        WebElement editModal = abrirModalEditar(emailOriginal);
        WebElement inputEmail = editModal.findElement(By.name("email"));
        limpiarYEscribir(inputEmail, "correo_invalido_sin_arroba");
        guardarEdicion();

        // Assert: la validación HTML5 del campo email impide guardar y mantiene el modal abierto
        String validationMessage = inputEmail.getAttribute("validationMessage");
        assertThat(validationMessage).isNotBlank();
        assertThat(editModal.isDisplayed()).isTrue();
        assertThat(driver.findElements(
                By.cssSelector("div.ui.tiny.modal.visible.active div.ui.green.success.message"))
                .stream().anyMatch(WebElement::isDisplayed)).isFalse();

        cerrarModalSiEstaAbierto();
        assertThat(buscarFilasPorEmail(emailOriginal)).hasSize(1);
    }

    // =========================================================================
    // 3. ENCONTRAR USUARIO (Camino feliz y Camino no feliz)
    // =========================================================================

    @Test
    public void testEncontrarUsuario_CaminoFeliz() {
        String email = generarEmailUnico("buscar");

        // Precondición: crear un usuario que exista en la tabla
        crearUsuario("Sofia Mendez", email, "32", "Female");
        cerrarModalSiEstaAbierto();

        // Act: buscar al usuario en la tabla por su correo
        List<WebElement> filas = buscarFilasPorEmail(email);

        // Assert: se encuentra exactamente un registro con los datos esperados
        assertThat(filas).hasSize(1);
        WebElement filaEncontrada = filas.get(0);
        assertThat(filaEncontrada.getText()).contains("Sofia Mendez");
        assertThat(filaEncontrada.getText()).contains(email);
        assertThat(filaEncontrada.getText()).contains("32");
        assertThat(filaEncontrada.getText()).contains("f");
    }

    @Test
    public void testEncontrarUsuario_NoExistente_CaminoNoFeliz() {
        String emailInexistente = generarEmailUnico("noexiste");

        // Act: buscar un correo que no existe en la tabla
        List<WebElement> filas = buscarFilasPorEmail(emailInexistente);

        // Assert: no debe existir ninguna coincidencia
        assertThat(filas).isEmpty();
    }

    // =========================================================================
    // 4. BORRAR / ELIMINAR USUARIO (Por nombre, cancelar y eliminar por email)
    // =========================================================================

    @Test
    public void testBorrarUsuario_CaminoFeliz() {
        String nombre = "Usuario Borrar " + System.currentTimeMillis();
        String email = generarEmailUnico("borrar");

        // Precondición: crear un usuario en la tabla
        crearUsuario(nombre, email, "29", "Male");
        cerrarModalSiEstaAbierto();

        // Act: ubicar al usuario y confirmar la eliminación en el modal
        WebElement fila = buscarFilaPorNombre(nombre);
        abrirModalEliminar(fila);
        confirmarEliminacion();
        wait.until(ExpectedConditions.invisibilityOfElementLocated(filaPorTextoLocator(nombre)));

        // Assert: el usuario ya no aparece en la tabla
        assertThat(buscarFilasPorNombre(nombre)).isEmpty();
    }

    @Test
    public void testBorrarUsuario_Cancelar_CaminoNoFeliz() {
        String email = generarEmailUnico("cancelar_borrar");

        // Precondición: crear un usuario en la tabla
        crearUsuario("Usuario Conservado", email, "27", "Female");
        cerrarModalSiEstaAbierto();

        // Act: abrir confirmación de borrado y cancelar haciendo clic en "No"
        WebElement fila = buscarFilaPorEmail(email);
        abrirModalEliminar(fila);
        cancelarEliminacion();

        // Assert: el usuario continúa en la tabla
        assertThat(buscarFilasPorEmail(email)).hasSize(1);
    }

    @Test
    public void testEliminarUsuarioPorEmail() {
        String emailAEliminar = generarEmailUnico("eliminar_email");

        // Precondición: crear el usuario que se buscará y eliminará por email
        crearUsuario("Elena Torres", emailAEliminar, "31", "Female");
        cerrarModalSiEstaAbierto();
        assertThat(buscarFilasPorEmail(emailAEliminar)).hasSize(1);

        // Act: localizar la fila por email y eliminarla
        eliminarUsuarioPorEmail(emailAEliminar);

        // Assert: verificar que el registro con ese email desapareció de la tabla
        assertThat(buscarFilasPorEmail(emailAEliminar)).isEmpty();
    }

    // =========================================================================
    // 5. CAMINO FELIZ COMPLETO (Crear -> Encontrar -> Editar -> Eliminar)
    // =========================================================================

    @Test
    public void testCaminoFeliz() {
        String email = generarEmailUnico("carlos");

        // 1. Crear usuario
        WebElement successMsg = crearUsuario("Carlos Lopez", email, "30", "Male");
        assertThat(successMsg.getText()).contains("Successfully added!");
        cerrarModalSiEstaAbierto();

        // 2. Encontrar usuario en la tabla
        WebElement filaCreada = buscarFilaPorEmail(email);
        assertThat(filaCreada.getText()).contains("Carlos Lopez");
        assertThat(filaCreada.getText()).contains("30");
        assertThat(filaCreada.getText()).contains("m");

        // 3. Editar usuario
        abrirModalEditar(email);
        llenarFormularioUsuario("Carlos Editado", null, "31", null);
        guardarEdicion();

        wait.until(ExpectedConditions.or(
                ExpectedConditions.visibilityOfElementLocated(
                        By.cssSelector("div.ui.tiny.modal.visible.active div.ui.green.success.message")),
                ExpectedConditions.invisibilityOfElementLocated(
                        By.cssSelector("div.ui.tiny.modal.visible.active"))));
        cerrarModalSiEstaAbierto();

        wait.until(d -> buscarFilaPorEmail(email).getText().contains("Carlos Editado"));
        WebElement filaEditada = buscarFilaPorEmail(email);
        assertThat(filaEditada.getText()).contains("Carlos Editado");
        assertThat(filaEditada.getText()).contains("31");

        // 4. Eliminar usuario y verificar que desaparece de la tabla
        eliminarUsuarioPorEmail(email);
        assertThat(buscarFilasPorEmail(email)).isEmpty();
    }
}
