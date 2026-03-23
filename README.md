# Proyecto Safe box– Spring Boot

Aplicación web desarrollada con **Spring Boot 3**, **Thymeleaf** y **H2 Database**, que permite registrar y listar usuarios segun el rol y mensajes de manera sencilla.  
Incluye páginas con diseño unificado y compatibilidad para ejecutarse localmente.

---

## Características principales

- Registro y listado de usuarios y mensajes (CRUD parcial).
- Formularios con validaciones HTML5 y diseño unificado.
- Plantillas **Thymeleaf** modernas.
- Ejecución local.

---

## Requisitos previos

| Requisito | Versión recomendada |
|------------|--------------------|
| **Java JDK** | 17 o superior |
| **Puerto libre** | 8080 |

---

## Estructura del proyecto

personas/
  src/
    main/
      java/com/safebox/safebox/controller/    Controladores
      java/com/safebox/safebox/entity/         Entidades
      java/com/safebox/safebox/repository/    Repositorios
      resources/templates/mensajes            Vistas Thymeleaf
        /lista.html
        /form.html
      resources/templates/usuario
        /lista.html
        /form.html
    test/                                           Pruebas
  pom.xml
  README.md


---

## Ejecución local 

1. Compila el proyecto mediante  visual code con la función "Run java":
2. Abre tu navegador en: 
    http://localhost:8080/safebox
3. Use el botón "Nuevo usuario" para crear un usuario con los datos correspondientes y guarde la información mediante el botón "Guardar".
4. Para acceder al formulario de mensajes, haga clic en el botón "Ver mensajes".
5. Una vez en el formulario de "Mensajes", cree un nuevo mensaje haciendo clic en el botón "Nuevo mensaje".
   Luego, complete la información necesaria, seleccione el usuario al que se le asignará el mensaje y presione "Guardar".
6. Para volver a la lista de usuarios, simplemente haga clic en el botón "Ver usuarios", y será redirigido al formulario donde se muestra la lista completa de usuarios.

