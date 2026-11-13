# UD04-6: Capa de servicios en Ticket Logger

Rama de trabajo: refactor-hibernate, indicada expresamente por el usuario.
No se han realizado commits.

## Alcance

- ResourceNotFoundException, DuplicateResourceException e InvalidFileException.
- RegionService y RegionServiceImpl: listado paginado, formulario de edición,
  creación, actualización, borrado, detalle y listado para el selector de provincias.
- ProvinceService y ProvinceServiceImpl: mismos casos de uso, comprobación
  del código único y resolución de la región seleccionada.
- Servicios transaccionales que devuelven DTO; sin Model, RedirectAttributes,
  Locale ni MessageSource.
- RegionController y ProvinceController delegan en servicios y traducen las
  excepciones a mensajes y redirecciones.

Se conservan los DAO con EntityManager, las rutas y los parámetros actuales
page, size, sortField y sortDir. Las capturas del PDF parten de Repository;
se ha aplicado su separación de capas sobre los DAO que utiliza este proyecto.
Se ha eliminado de RegionDAO la declaración antigua de SQLException: las
implementaciones JPA utilizan excepciones de persistencia no comprobadas.

No se añade el taller previo de usuarios/perfiles ni subida de imágenes.
La sección UserProfile del PDF 6 necesita ese código, que no existía aquí;
el usuario ha limitado la tarea a este PDF. Se ha completado la actividad Province.

## Trabajo previo conservado

Se detectaron 14 archivos con cambios sin confirmar antes de comenzar.
Se ha guardado una copia de src y pom.xml, el diff anterior y una copia de
la base de datos en:
/home/usuario-m/Documentos/ChatGPT/Proyecto Carlos/output/ticket-logger-ud04-6/

Solo se han modificado cinco archivos existentes respecto a ese estado:
los dos controladores, RegionDAO y los mensajes español e inglés (añadiendo
las claves necesarias). El resto del trabajo anterior queda intacto.

## Validación: 13/11/2026

mvn clean install completado con JDK 21: 13 pruebas, sin fallos ni errores.
Se ha usado una copia MariaDB independiente llamada ticket_ud046_20261113.
Además se han recorrido por HTTP nueve pantallas y comprobado:

- Ordenación ascendente/descendente en todas las columnas ordenables.
- Paginación de regiones y provincias.
- Alta, edición y borrado; códigos duplicados y recursos inexistentes.
- Cambio de región de una provincia y rechazo de una región inexistente.
- Formularios con validación y opciones de región disponibles.

Las pruebas HTTP se ejecutaron con spring.jpa.open-in-view=false para
comprobar que los DTO se preparan dentro de las transacciones del servicio.
Las escrituras de prueba solo afectaron a la copia, no a la base original.

Para repetir pruebas con la base local disponible:

```bash
JAVA_HOME=/home/usuario-m/.jdks/ms-21.0.13.0.2 \
PATH=/home/usuario-m/.jdks/ms-21.0.13.0.2/bin:$PATH mvn clean install
```

Users CRUD utiliza el puerto 8080. Para ejecutar Ticket Logger simultáneamente:

```bash
SERVER_PORT=8081 /home/usuario-m/.jdks/ms-21.0.13.0.2/bin/java \
-jar target/dwese2627-ticket-logger-webapp-carlosmartinez-0.0.1-SNAPSHOT.jar
```
