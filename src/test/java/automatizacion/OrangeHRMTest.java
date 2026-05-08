package automatizacion;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.testng.Assert;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;

import java.time.Duration;

public class OrangeHRMTest {

    private WebDriver driver;
    private WebDriverWait wait;

    /**
     * @BeforeMethod: Se ejecuta ANTES de cada caso de prueba (@Test).
     * Prepara el entorno inicializando el navegador y estableciendo esperas explícitas.
     */
    @BeforeMethod
    public void setUp() {
        driver = new ChromeDriver();
        // Espera explícita de hasta 10 segundos para elementos dinámicos
        wait = new WebDriverWait(driver, Duration.ofSeconds(10));
        driver.manage().window().maximize();
        driver.get("https://opensource-demo.orangehrmlive.com/web/index.php/auth/login");
    }

    /**
     * @AfterMethod: Se ejecuta DESPUÉS de cada caso de prueba.
     * Cierra el navegador para liberar recursos, independientemente de si el test pasó o falló.
     */
    @AfterMethod
    public void tearDown() {
        if (driver != null) {
            driver.quit();
        }
    }

    /**
     * Método auxiliar (Helper) para reutilizar el flujo de inicio de sesión
     * en los tests que requieren estar dentro del sistema.
     */
    private void realizarLoginExitoso() {
        wait.until(ExpectedConditions.visibilityOfElementLocated(By.name("username"))).sendKeys("Admin");
        driver.findElement(By.name("password")).sendKeys("admin123");
        driver.findElement(By.cssSelector("button[type='submit']")).click();
        // Esperamos a que la URL cambie para confirmar que entramos
        wait.until(ExpectedConditions.urlContains("dashboard"));
    }

    // SECCIÓN 1: CASOS POSITIVOS (Flujos Exitosos)
    @Test
    public void testLoginExitoso() {
        wait.until(ExpectedConditions.visibilityOfElementLocated(By.name("username"))).sendKeys("Admin");
        driver.findElement(By.name("password")).sendKeys("admin123");
        driver.findElement(By.cssSelector("button[type='submit']")).click();

        // Aserción: Verificamos que la URL contenga la palabra clave del dashboard
        boolean isInDashboard = wait.until(ExpectedConditions.urlContains("dashboard"));
        Assert.assertTrue(isInDashboard, "El login no redirigió al Dashboard");
    }

    @Test
    public void testBusquedaDirectorio() {
        realizarLoginExitoso();
        wait.until(ExpectedConditions.elementToBeClickable(By.xpath("//span[text()='Directory']"))).click();

        // Ingresar un nombre común en el buscador del directorio
        WebElement searchBox = wait.until(ExpectedConditions.visibilityOfElementLocated(By.cssSelector("input[placeholder='Type for hints...']")));
        searchBox.sendKeys("Peter");
        wait.until(ExpectedConditions.elementToBeClickable(By.cssSelector("button[type='submit']"))).click();

        // Aserción: Validar que se muestre la tarjeta del empleado o el mensaje de resultados
        WebElement recordFound = wait.until(ExpectedConditions.visibilityOfElementLocated(By.cssSelector(".oxd-text--span")));
        Assert.assertTrue(recordFound.isDisplayed(), "No se ejecutó la búsqueda correctamente");
    }

    @Test
    public void testAccederBuzon() {
        realizarLoginExitoso();
        wait.until(ExpectedConditions.elementToBeClickable(By.xpath("//span[text()='Buzz']"))).click();

        // Aserción: Validar que el campo para publicar noticias (Newsfeed) esté presente
        WebElement postInput = wait.until(ExpectedConditions.visibilityOfElementLocated(By.cssSelector(".oxd-buzz-post-input")));
        Assert.assertTrue(postInput.isDisplayed(), "No se cargó el feed de Buzz");
    }

    @Test
    public void testVerInformacionPersonal() {
        realizarLoginExitoso();
        wait.until(ExpectedConditions.elementToBeClickable(By.xpath("//span[text()='My Info']"))).click();

        // Aserción: Validar que la URL corresponde a los detalles personales
        boolean isMyInfoPage = wait.until(ExpectedConditions.urlContains("viewPersonalDetails"));
        Assert.assertTrue(isMyInfoPage, "No se accedió a la página de información personal");
    }

    // SECCIÓN 2: CASOS NEGATIVOS (Errores/Validaciones)
    @Test
    public void testLoginPasswordIncorrecto() {
        wait.until(ExpectedConditions.visibilityOfElementLocated(By.name("username"))).sendKeys("Admin");
        driver.findElement(By.name("password")).sendKeys("claveIncorrecta123");
        driver.findElement(By.cssSelector("button[type='submit']")).click();

        // Aserción: Validar que aparezca el banner rojo de credenciales inválidas
        WebElement errorMessage = wait.until(ExpectedConditions.visibilityOfElementLocated(By.cssSelector(".oxd-alert-content-text")));
        Assert.assertEquals(errorMessage.getText(), "Invalid credentials", "No se mostró el mensaje de error esperado.");
    }

    @Test
    public void testLoginUsuarioVacio() {
        // Solo enviamos la contraseña, dejamos el usuario vacío
        wait.until(ExpectedConditions.visibilityOfElementLocated(By.name("password"))).sendKeys("admin123");
        driver.findElement(By.cssSelector("button[type='submit']")).click();

        // Aserción: Validar el texto de requerimiento debajo del input
        WebElement requiredMessage = wait.until(ExpectedConditions.visibilityOfElementLocated(By.cssSelector(".oxd-input-group__message")));
        Assert.assertEquals(requiredMessage.getText(), "Required", "No se validó el campo vacío del usuario.");
    }

    @Test
    public void testBusquedaEmpleadoInexistente() {
        realizarLoginExitoso();
        wait.until(ExpectedConditions.elementToBeClickable(By.xpath("//span[text()='PIM']"))).click();

        WebElement searchBox = wait.until(ExpectedConditions.visibilityOfElementLocated(By.xpath("(//input[@placeholder='Type for hints...'])[1]")));
        searchBox.sendKeys("UsuarioQueNoExiste999");
        wait.until(ExpectedConditions.elementToBeClickable(By.cssSelector("button[type='submit']"))).click();

        // Aserción: Validar el mensaje de que no se encontraron registros
        WebElement noRecordsMessage = wait.until(ExpectedConditions.visibilityOfElementLocated(By.xpath("//span[text()='No Records Found']")));
        Assert.assertTrue(noRecordsMessage.isDisplayed(), "No apareció el mensaje de 'No Records Found'");
    }

    @Test
    public void testRecuperarPasswordSinUsuario() {
        wait.until(ExpectedConditions.elementToBeClickable(By.cssSelector(".orangehrm-login-forgot-header"))).click();

        // Hacemos clic directo en el botón de reset sin llenar el username
        wait.until(ExpectedConditions.elementToBeClickable(By.cssSelector("button[type='submit']"))).click();

        // Aserción: Validar mensaje de campo requerido
        WebElement requiredMessage = wait.until(ExpectedConditions.visibilityOfElementLocated(By.cssSelector(".oxd-input-group__message")));
        Assert.assertEquals(requiredMessage.getText(), "Required", "El sistema permitió enviar recuperación sin usuario.");
    }

    // SECCIÓN 3: CASOS DE INTERFAZ (Elementos UI)
    @Test
    public void testLogoVisibleLogin() {
        // Aserción: Comprobar que la imagen de la empresa carga al entrar a la página
        WebElement logo = wait.until(ExpectedConditions.visibilityOfElementLocated(By.cssSelector("img[alt='company-branding']")));
        Assert.assertTrue(logo.isDisplayed(), "El logo de la compañía no está visible en el Login.");
    }

    @Test
    public void testBotonLoginHabilitado() {
        // Aserción: Comprobar que el botón de login no está bloqueado/deshabilitado
        WebElement loginBtn = wait.until(ExpectedConditions.visibilityOfElementLocated(By.cssSelector("button[type='submit']")));
        Assert.assertTrue(loginBtn.isEnabled(), "El botón de Login está deshabilitado.");
    }

    @Test
    public void testMenuLateralVisible() {
        realizarLoginExitoso();
        // Aserción: Verificar que el menú de navegación izquierdo está presente post-login
        WebElement sidePanel = wait.until(ExpectedConditions.visibilityOfElementLocated(By.cssSelector(".oxd-sidepanel")));
        Assert.assertTrue(sidePanel.isDisplayed(), "El panel lateral no cargó correctamente.");
    }

    @Test
    public void testPanelDashboardVisible() {
        realizarLoginExitoso();
        // Aserción: Verificar que al menos un widget del dashboard (ej. Time at Work) se muestra
        WebElement timeAtWorkWidget = wait.until(ExpectedConditions.visibilityOfElementLocated(By.xpath("//p[text()='Time at Work']")));
        Assert.assertTrue(timeAtWorkWidget.isDisplayed(), "El widget 'Time at Work' no es visible en el Dashboard.");
    }

    // SECCIÓN 4: CASOS DE NAVEGACIÓN
    @Test
    public void testNavegacionAdmin() {
        realizarLoginExitoso();
        wait.until(ExpectedConditions.elementToBeClickable(By.xpath("//span[text()='Admin']"))).click();

        // Aserción: Validar la URL específica del módulo Admin
        boolean isInAdminPage = wait.until(ExpectedConditions.urlContains("admin/viewSystemUsers"));
        Assert.assertTrue(isInAdminPage, "La navegación al módulo Admin falló.");
    }

    @Test
    public void testNavegacionPIM() {
        realizarLoginExitoso();
        wait.until(ExpectedConditions.elementToBeClickable(By.xpath("//span[text()='PIM']"))).click();

        // Aserción: Validar la URL específica del módulo de Empleados (PIM)
        boolean isInPimPage = wait.until(ExpectedConditions.urlContains("pim/viewEmployeeList"));
        Assert.assertTrue(isInPimPage, "La navegación al módulo PIM falló.");
    }

    @Test
    public void testNavegacionLeave() {
        realizarLoginExitoso();
        wait.until(ExpectedConditions.elementToBeClickable(By.xpath("//span[text()='Leave']"))).click();

        // Aserción: Validar la URL específica del módulo de Permisos (Leave)
        boolean isInLeavePage = wait.until(ExpectedConditions.urlContains("leave/viewLeaveList"));
        Assert.assertTrue(isInLeavePage, "La navegación al módulo Leave falló.");
    }

    @Test
    public void testCerrarSesion() {
        realizarLoginExitoso();

        // Clic en el menú desplegable del perfil arriba a la derecha
        wait.until(ExpectedConditions.elementToBeClickable(By.cssSelector(".oxd-userdropdown-tab"))).click();

        // Clic en el enlace "Logout"
        wait.until(ExpectedConditions.elementToBeClickable(By.xpath("//a[text()='Logout']"))).click();

        // Aserción: Validar que la URL nos regresó a la pantalla de Auth/Login
        boolean isLoggedOut = wait.until(ExpectedConditions.urlContains("auth/login"));
        Assert.assertTrue(isLoggedOut, "No se cerró la sesión correctamente.");
    }
}