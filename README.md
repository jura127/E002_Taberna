# 📚 Guía de Descarga y Puesta en Marcha

## Proyecto `E002_Taberna`

En este documento explico cómo descargar este proyecto desde GitHub y arrancarlo en cualquier ordenador para poder probarlo y ver su funcionamiento.

La guía está pensada para que cualquier persona (como un responsable de selección o equipo técnico) pueda seguir los pasos desde cero, aunque nunca haya utilizado Git ni la consola de comandos. No hace falta configurar ninguna cuenta ni realizar cambios en el código: únicamente descargar y ejecutar.

## 🛠️ 1. Antes de empezar

Antes de descargar el proyecto, comprobamos si el ordenador tiene instalados los dos programas necesarios para que funcione.

| Programa | ¿Para qué sirve? | Enlace directo de descarga | 
| ----- | ----- | ----- | 
| **Java (JDK 17 o superior)** | Es el motor necesario para que la aplicación pueda arrancar. | [Descargar Java (Adoptium)](https://adoptium.net/es/temurin/releases/) | 
| **Git** | Es la herramienta que utilizaremos para descargar el código desde internet de forma limpia. | [Descargar Git](https://git-scm.com/downloads) | 

### ☕ Comprobar si Java está instalado

1. Abrimos el buscador de Windows (tecla `Windows`), escribimos **CMD** y abrimos **Símbolo del sistema**.

2. Escribimos el siguiente comando y pulsamos `Enter`:

   ```
   java -version
   
   ```

3. **Resultado:** Si aparece un mensaje indicando una versión `17`, `21` o superior, Java ya está listo.

   * *Si indica que no se reconoce el comando:* Entra directamente en [Descargar Java (Adoptium)](https://adoptium.net/es/temurin/releases/), elige **Sistema operativo: Windows** (o el tuyo), **Versión: 21 (LTS)** o **17 (LTS)** y pulsa el botón de descarga del instalador. Después ábrelo y pulsa **Siguiente / Next** hasta terminar.

### 🔧 Comprobar si Git está instalado

Podemos comprobarlo de dos maneras muy sencillas:

* **Desde la consola:** En la ventana de CMD anterior, escribe `git --version` y pulsa `Enter`. Si muestra un número de versión, está instalado.

* **Desde el ratón:** Haz clic derecho en un espacio vacío del Escritorio. Si aparece la opción **Open Git Bash here** (en Windows 11 puede estar dentro de *Mostrar más opciones*), está instalado.

* *Si no está instalado:* Entra directamente en [Descargar Git](https://git-scm.com/downloads), haz clic en el enlace de descarga de tu sistema operativo (por ejemplo, **Click here to download** para Windows), abre el instalador y pulsa **Next / Siguiente** dejando todas las opciones que vienen marcadas por defecto.

### 💡 Consejos rápidos para usar la consola (Git Bash)

* **Cómo pegar comandos:** En esta ventana el atajo `Ctrl + V` a veces no funciona. Para pegar un comando copiado, haz **clic derecho** dentro de la ventana negra y selecciona **Paste**, o pulsa `Shift + Insert`.

* **Si te quedas atrapado en una pantalla rara:** Si aparecen muchos símbolos `~` a la izquierda y no te deja escribir, se ha abierto un editor interno por error. Para salir sin tocar nada, pulsa la tecla `Esc`, escribe `:q!` y pulsa `Enter`.

## 📥 2. Descargar el proyecto desde GitHub

Ahora vamos a copiar los archivos del proyecto desde la nube a una carpeta local del ordenador.

1. Crea una carpeta nueva donde quieras guardar el proyecto (por ejemplo, una carpeta llamada `Muestra_Proyectos` en el **Escritorio**).

2. Entra dentro de esa carpeta haciendo doble clic.

3. Haz **clic derecho** en un espacio vacío dentro de la carpeta y selecciona **Open Git Bash here** *(en Windows 11, haz clic primero en "Mostrar más opciones")*.

4. En la ventana negra que se abrirá, copia y pega exactamente este comando y pulsa `Enter`:

   ```
   git clone https://github.com/jura127/E002_Taberna.git
   
   ```

5. Espera unos segundos a que termine la descarga. Cuando vuelva a aparecer el cursor parpadeando, verás que ha aparecido una carpeta nueva llamada `E002_Taberna` con todo el código dentro.

## ⚙️ 3. Arrancar la aplicación

Una vez descargado el proyecto, existen dos formas de encenderlo. La **Opción A** es la más recomendada si solo quieres ver la aplicación funcionando rápido, sin necesidad de instalar ni abrir programas de programación.

### 🅰️ Opción A: Arrancar desde la consola (Más rápido)

1. Entra dentro de la carpeta recién descargada: `E002_Taberna`.

2. Haz **clic derecho** en un espacio vacío dentro de ella y selecciona **Open Git Bash here**.

3. Ejecuta el comando correspondiente según el sistema operativo del ordenador:

   **En Windows:**

   ```
   ./mvnw.cmd spring-boot:run
   
   ```

   **En Mac o Linux:**

   ```
   ./mvnw spring-boot:run
   
   ```

4. **Espera un momento:** La primera vez que se ejecuta tardará entre 30 segundos y 1 minuto porque descargará automáticamente las piezas internas necesarias para funcionar.

5. Sabrás que la aplicación está lista cuando en la consola aparezca una línea final similar a esta:

   ```
   Started E002TabernaApplication in X.XXX seconds
   
   ```

> **⚠️ Importante:** No cierres esta ventana negra mientras estés viendo la aplicación. Si la cierras, la web dejará de funcionar.

### 🅱️ Opción B: Arrancar desde un editor de código (Para perfiles técnicos)

Si el ordenador dispone de **Eclipse**, **Spring Tool Suite (STS)** o **IntelliJ IDEA**:

1. Abre el programa e importa el proyecto como un proyecto Maven existente:

   * **Eclipse / STS:** Menú superior `File` → `Import...` → `Maven` → `Existing Maven Projects` → `Next` → `Browse...` (selecciona la carpeta `E002_Taberna`) → `Finish`.

   * **IntelliJ IDEA:** Menú superior `File` → `Open...` y selecciona directamente la carpeta `E002_Taberna`.

2. Espera unos segundos a que la barra inferior termine de cargar las dependencias.

3. En el explorador lateral izquierdo, despliega las carpetas hasta encontrar el archivo principal de arranque (ubicado dentro de `src/main/java` en el paquete principal, con un nombre como `E002TabernaApplication.java`).

4. Haz clic derecho sobre ese archivo y selecciona **Run As** → **Spring Boot App** (en Eclipse/STS) o pulsa el botón verde de **Play** (en IntelliJ).

## 🌐 4. Ver la aplicación en el navegador

Con la aplicación ya arrancada en segundo plano, puedes acceder a ella como a cualquier página web:

1. Abre tu navegador habitual (Chrome, Edge, Firefox, Safari...).

2. Escribe en la barra de direcciones superior:

   ```
   http://localhost:8080
   
   ```

3. Pulsa `Enter` y ya podrás navegar por todas las pantallas y probar las funcionalidades del proyecto **Taberna**.

## ⏹️ 5. Apagar la aplicación al terminar

Cuando termines de revisar el proyecto, puedes detenerlo de forma segura:

* **Si usaste la consola (Opción A):** Haz clic dentro de la ventana negra y pulsa `Ctrl + C`. Si te pide confirmación (`¿Desea terminar el trabajo por lotes (S/N)?`), escribe `S` y pulsa `Enter`. Ya puedes cerrar la ventana.

* **Si usaste un editor (Opción B):** Pulsa el botón cuadrado rojo (**Stop**) en el panel inferior de la consola.

## 🔄 6. Actualizar el proyecto si hay cambios futuros

Si más adelante realizo mejoras en el repositorio y quieres ver la última versión sin tener que volver a descargarlo todo desde cero:

1. Entra en la carpeta `E002_Taberna`.

2. Haz clic derecho dentro y abre **Open Git Bash here**.

3. Escribe este comando y pulsa `Enter`:

   ```
   git pull origin main
   
   ```

4. Cuando termine, vuelve a arrancarlo siguiendo el **Paso 3**.