# Práctica 6: Automatización de Pruebas con Selenium y TestNG

Este repositorio contiene la implementación de una suite de pruebas automatizadas para la plataforma web [OrangeHRM](https://opensource-demo.orangehrmlive.com/), desarrollada como parte de la Práctica 6 de QA.

## Objetivo del Proyecto
Aplicar el uso de anotaciones de TestNG (`@Test`, `@BeforeMethod`, `@AfterMethod`) y Assertions en pruebas automatizadas con Selenium WebDriver, validando el comportamiento esperado de la aplicación web mediante casos de prueba estructurados.

##  Tecnologías y Herramientas Utilizadas
* **Lenguaje:** Java
* **Herramienta de Automatización:** Selenium WebDriver (v4.19.1)
* **Framework de Pruebas:** TestNG (v7.10.1)
* **Gestor de Dependencias:** Maven
* **IDE:** IntelliJ IDEA

## Estructura de las Pruebas
Se diseñaron y automatizaron un total de **16 casos de prueba**, divididos en las siguientes categorías:
1. **Casos Positivos (4):** Flujos exitosos como inicio de sesión, búsqueda en el directorio y acceso a módulos.
2. **Casos Negativos (4):** Validaciones de error, credenciales incorrectas y campos vacíos.
3. **Casos de Interfaz (4):** Verificación de visibilidad de elementos clave (logos, botones, paneles).
4. **Casos de Navegación (4):** Redirecciones correctas entre los distintos módulos del sistema (Admin, PIM, Leave).

## Instalación y Ejecución
1. Clonar este repositorio:
   ```bash
   git clone https://github.com/David-918/acs_practica_6.git