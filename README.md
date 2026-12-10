# HeroForge

Aplicación de escritorio hecha en Java (Swing) con base de datos SQLite para gestionar personajes de rol: personajes, clases, objetos, inventarios y habilidades.

**Autores:** Luis Parra y Guillermo Martinez
**Versión:** 1.0.0

## Índice

1. [Requisitos del sistema](#1-requisitos-del-sistema)
2. [Métodos de empaquetado](#2-métodos-de-empaquetado)
3. [Estructura del paquete](#3-estructura-del-paquete)
4. [Instalación](#4-instalación)
5. [Configuración y administración](#5-configuración-y-administración)

## 1\. Requisitos del sistema

* Windows 10 u 11 (64 bits)
* Con el instalador no hace falta tener Java
* Con el JAR hace falta Java 21 o superior (se comprueba con `java -version`)
* 512 MB de RAM

## 2\. Métodos de empaquetado

|Método|Qué es|Ventajas|Inconvenientes|Cuándo usarlo|
|-|-|-|-|-|
|JAR normal|El JAR del proyecto con las librerías en una carpeta `lib/` aparte|Es lo más rápido de generar y pesa poco|Hay que llevar el JAR y `lib/` juntos y hace falta Java|Para desarrollar y probar|
|JAR con dependencias|Un solo JAR con nuestras clases y las librerías dentro|Un solo fichero, se ejecuta con doble clic|Hace falta Java y no tiene instalador ni icono propio|Para dárselo a alguien que ya tiene Java|
|Imagen de aplicación|Carpeta con un `.exe`, el JAR y un JRE recortado|No hace falta Java y se puede llevar en un USB|Ocupa más y no se desinstala desde Windows|Versión portable o paso previo al instalador|
|Instalador nativo|Asistente que instala la app en Archivos de programa|Menú Inicio, icono, desinstalación desde Configuración y sin Java|Es lo más pesado y largo de hacer, y Windows puede avisar con SmartScreen|Entrega final a cualquier usuario|

## 3\. Estructura del paquete

### Árbol de la imagen de aplicación
```
   HeroForge/
   │
   ├── src/
   │   └── es/izquierdofp/heroforge/
   │       ├── dao/
   │       ├── datos/
   │       ├── modelo/
   │       ├── recursos/
   │       ├── vista/
   │       └── Main.java
   │
   ├── lib/
   │   ├── flatlaf-3.7.2.jar
   │   └── sqlite-jdbc-3.54.1.0.jar
   │
   ├── recursos/
   │
   ├── instalador/
   │   ├── entrada/
   │   └── imagen/
   │
   ├── dist/
   │
   ├── nbproject/
   │
   ├── build.xml
   ├── manifest.mf
   ├── .gitignore
   └── README.md
```

### Qué hay en cada parte

* **HeroForge.exe**: el lanzador. Es lo que abre el usuario y busca el Java de `runtime\\` para arrancar la app.
* **app\\**: contiene el JAR de la aplicación y el fichero `.cfg` con la configuración del lanzador.
* **runtime\\**: el JRE recortado con `jlink`, solo con los módulos que necesita la app. Por eso funciona sin tener Java instalado.

### Qué copia el instalador

Copia la carpeta completa (`HeroForge.exe`, `app\\` y `runtime\\`) en `C:\\Program Files\\HeroForge\\`. La base de datos no se copia ahí, se crea al abrir la app por primera vez.

## 4\. Instalación

### Con el instalador

1. Descargar `HeroForge-1.0.0-setup.exe`de la Release v1.0.
2. Hacer doble sobre el instalador y seguir las instrucciones de instalación.

![Captura 1](./capturas/Instalacion1.png)

![captura 2](./capturas/Instalacion2.png)

![captura 3](./capturas/Instalacion3.png)

![captura 4](./capturas/Instalacion4.png)

![captura 5](./capturas/Instalacion5.png)



### Con el JAR

1. Descargar `HeroForge-1.0.jar` de la Release v1.0.
2. Copiarlo a cualquier carpeta. No hace falta la carpeta `lib/`.
3. Abrirlo con doble clic o desde la terminal:

```
   java -jar HeroForge-1.0.jar
   ```

4. La primera vez se crea la base de datos con algunos datos de ejemplo.

Si no abre con doble clic, probar con `java -jar` en la terminal para ver el error y comprobar que hay Java 21 o superior.

## 5\. Configuración y administración

### Dónde está la base de datos

En la carpeta del usuario, no junto al JAR:

```
C:\Users\<usuario>\.heroforge\heroforge.db
```

Para abrir la carpeta: `Win + R` y escribir `%USERPROFILE%\\.heroforge`.

### Copia de seguridad

1. Cerrar HeroForge.
2. Copiar `heroforge.db` a otro sitio (por ejemplo, un USB).

### Restaurar la copia

1. Cerrar HeroForge.
2. Renombrar el `heroforge.db` actual por si acaso.
3. Pegar la copia en la carpeta `.heroforge` con el nombre `heroforge.db`.

### Empezar de cero

1. Cerrar HeroForge.
2. Borrar `heroforge.db`.
3. Abrir HeroForge. Crea una base de datos nueva con los datos de ejemplo.

### Desinstalar

* **Instalador:** Configuración → Aplicaciones → HeroForge → Desinstalar.
* **JAR:** borrar el fichero `.jar`.

**La base de datos no se borra al desinstalar**, porque está en `.heroforge` dentro de la carpeta del usuario y no en Archivos de programa. Si se vuelve a instalar, los datos siguen ahí. Para borrarla hay que eliminar la carpeta `.heroforge` a mano.

