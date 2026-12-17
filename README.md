# ProyectoAHSDM2E — Gestión de alquiler de camiones

Aplicación web para la gestión de alquileres de camiones. El proyecto permite gestionar usuarios, consultar vehículos, administrar alquileres y gestionar valoraciones mediante una arquitectura cliente-servidor.

El sistema está desarrollado utilizando **Java y Spring Boot** para el backend y **Vue.js** para el frontend. La persistencia de datos se realiza mediante MariaDB y la aplicación dispone de un entorno de ejecución basado en Docker.

---

## Índice

1. [Descripción del proyecto](#1-descripción-del-proyecto)
2. [Funcionalidades](#2-funcionalidades)
3. [Tecnologías utilizadas](#3-tecnologías-utilizadas)
4. [Arquitectura](#4-arquitectura)
5. [Estructura del proyecto](#5-estructura-del-proyecto)
6. [Modelo de datos](#6-modelo-de-datos)
7. [API REST](#7-api-rest)
8. [Frontend](#8-frontend)
9. [Seguridad y autenticación](#9-seguridad-y-autenticación)
10. [Validaciones](#10-validaciones)
11. [Instalación y ejecución](#11-instalación-y-ejecución)
12. [Pruebas](#12-pruebas)
13. [Documentación adicional](#13-documentación-adicional)
14. [Mejoras futuras](#14-mejoras-futuras)

---

## 1. Descripción del proyecto

ProyectoAHSDM2E es una aplicación web orientada a la gestión de alquileres de camiones.

Su objetivo es proporcionar una plataforma desde la que gestionar los distintos elementos relacionados con el proceso de alquiler, incluyendo usuarios, vehículos, alquileres y valoraciones.

El proyecto sigue una arquitectura basada en la separación entre frontend y backend:

- **Frontend:** interfaz de usuario desarrollada con Vue.js.
- **Backend:** API REST desarrollada con Spring Boot.
- **Base de datos:** almacenamiento persistente mediante MariaDB.
- **Infraestructura:** configuración de contenedores mediante Docker.

## 2. Funcionalidades

El proyecto está organizado en diferentes módulos funcionales.

### 2.1. Gestión de usuarios

- Registro de nuevos usuarios.
- Consulta de usuarios por identificador.
- Búsqueda de usuarios mediante apodo o correo electrónico.
- Consulta del listado completo de usuarios.
- Consulta de usuarios activos.
- Actualización de los datos de usuario.
- Eliminación lógica de usuarios.
- Restauración de usuarios eliminados.
- Consulta de la información del usuario autenticado.

### 2.2. Autenticación

- Inicio de sesión.
- Cierre de sesión.
- Autenticación mediante tokens JWT.
- Protección de recursos mediante Spring Security.
- Gestión de roles y permisos.

### 2.3. Gestión de camiones

- Consulta del catálogo de camiones.
- Visualización de información de los vehículos.
- Gestión de la información de los camiones.

### 2.4. Gestión de alquileres

- Creación de alquileres.
- Consulta de alquileres.
- Gestión de los alquileres.
- Gestión de cambios de estado.

### 2.5. Valoraciones

- Creación de valoraciones.
- Consulta y gestión de valoraciones.

> Nota: las funcionalidades de camiones, alquileres y valoraciones se ampliarán cuando se documente completamente su implementación.

## 3. Tecnologías utilizadas

### Backend

| Tecnología | Utilización |
|---|---|
| Java 21 | Lenguaje de programación. |
| Spring Boot 3.4.4 | Framework principal del backend. |
| Spring Web | Desarrollo de la API REST. |
| Spring Data JPA | Persistencia y acceso a datos. |
| Hibernate | Implementación ORM. |
| Spring Security | Seguridad y control de acceso. |
| JJWT 0.11.5 | Gestión de tokens JWT. |
| Jakarta Validation | Validación de datos. |
| Lombok | Reducción de código repetitivo. |
| MariaDB | Sistema gestor de bases de datos. |
| Springdoc OpenAPI 2.8.5 | Documentación de la API. |
| Maven | Gestión de dependencias y construcción. |

### Frontend

| Tecnología | Utilización |
|---|---|
| Vue.js | Framework de interfaz de usuario. |
| JavaScript | Lenguaje de programación. |
| Vite | Herramienta de desarrollo y construcción. |
| Vuetify | Componentes de interfaz. |
| Vue Router | Navegación entre vistas. |
| Pinia/Vuex | Gestión de estado. |
| Nginx | Servidor web del frontend. |

*La biblioteca concreta de gestión de estado está pendiente de confirmar.*

### Infraestructura y pruebas

| Tecnología | Utilización |
|---|---|
| Docker | Contenedorización. |
| Docker Compose | Orquestación de servicios. |
| JUnit | Pruebas automatizadas. |
| Mockito | Simulación de dependencias. |
| Spring Boot Test | Pruebas del backend. |

## 4. Arquitectura

El proyecto utiliza una arquitectura cliente-servidor en la que el frontend se comunica con el backend mediante peticiones HTTP a una API REST.

### Flujo general

```text
              USUARIO
                 |
                 v
       FRONTEND (Vue.js)
                 |
           Peticiones HTTP
              / JSON
                 |
                 v
       BACKEND (Spring Boot)
                 |
          +------+------+
          |             |
          v             v
     CONTROLLERS      SECURITY
          |
          v
       SERVICES
          |
          v
      REPOSITORIES
          |
          v
      JPA / HIBERNATE
          |
          v
       MARIADB
```

### Organización del backend

El backend sigue una separación por responsabilidades:

| Paquete | Responsabilidad |
|---|---|
| `component` | Componentes auxiliares e inicialización de datos. |
| `controller` | Recepción y gestión de peticiones HTTP. |
| `dto` | Objetos para transferencia de datos. |
| `entity` | Entidades persistentes de la aplicación. |
| `exception` | Gestión de excepciones. |
| `repository` | Acceso a la base de datos. |
| `security` | Configuración de seguridad y autenticación. |
| `security.jwt` | Implementación de la autenticación JWT. |
| `service` | Lógica de negocio. |
| `validator` | Validaciones personalizadas. |

## 5. Estructura del proyecto

```text
ProyectoAHSDM2E-main/
│
├── frontend/
│   ├── public/
│   └── src/
│       ├── assets/
│       ├── components/
│       │   ├── general/
│       │   └── PerfilUsuario/
│       ├── plugins/
│       ├── router/
│       ├── store/
│       └── views/
│           ├── Alquileres/
│           ├── Auth/
│           ├── Camiones/
│           ├── Usuarios/
│           └── Valoraciones/
│
├── src/
│   ├── main/
│   │   ├── java/
│   │   │   └── com/anher97/proyectoahsdm2e/
│   │   │       ├── component/
│   │   │       ├── controller/
│   │   │       ├── dto/
│   │   │       ├── entity/
│   │   │       ├── exception/
│   │   │       ├── repository/
│   │   │       ├── security/
│   │   │       ├── service/
│   │   │       └── validator/
│   │   │
│   │   └── resources/
│   │       ├── application.properties
│   │       ├── logback.xml
│   │       ├── messages.properties
│   │       └── static/
│   │
│   └── test/
│       └── java/
│           └── com/anher97/proyectoahsdm2e/
│               └── controller/
│
├── docker-compose.yml
├── Dockerfile
├── pom.xml
├── mvnw
├── mvnw.cmd
└── wait-for-db.sh
```

## 6. Modelo de datos

El backend utiliza JPA para representar las entidades de la aplicación y relacionarlas con las tablas de MariaDB.

Actualmente se identifican las siguientes entidades principales:

| Entidad | Descripción |
|---|---|
| `Usuario` | Información de los usuarios registrados. |
| `Camion` | Información de los camiones disponibles. |
| `Alquiler` | Información de los alquileres. |
| `Valoracion` | Valoraciones asociadas a la aplicación. |

### Usuario

La entidad `Usuario` contiene, entre otros, los siguientes atributos:

- Identificador.
- Apodo.
- Nombre y apellidos.
- Teléfono.
- Correo electrónico.
- Contraseña.
- Rol.
- Estado de borrado.

Los roles definidos en el sistema son:

- `EMPLEADO`
- `CLIENTE`
- `ADMINISTRADOR`

La entidad utiliza un sistema de eliminación lógica mediante el atributo `borrado`.

*El diagrama entidad-relación y las relaciones entre las entidades se añadirán cuando se complete el análisis del modelo.*

## 7. API REST

La aplicación dispone de una API REST organizada mediante controladores Spring Boot.

Los endpoints utilizan los métodos HTTP habituales:

- `GET`: consulta de información.
- `POST`: creación o envío de información.
- `PUT`: actualización de información.
- `DELETE`: eliminación de recursos.

### 7.1. Usuarios

Prefijo: `/api/usuarios`

| Método | Endpoint | Descripción |
|---|---|---|
| POST | `/crear` | Registrar un usuario. |
| GET | `/{id}` | Obtener un usuario por identificador. |
| GET | `/email/{email}` | Buscar usuarios por correo electrónico. |
| GET | `/usuario/{apodo}` | Buscar un usuario por apodo. |
| GET | `/all` | Obtener todos los usuarios. |
| GET | `/` | Obtener usuarios activos. |
| GET | `/actual` | Obtener información del usuario autenticado. |
| DELETE | `/{id}` | Eliminar lógicamente un usuario. |
| PUT | `/{id}` | Actualizar un usuario. |
| PUT | `/restaurar/{id}` | Restaurar un usuario eliminado. |
| POST | `/validar-campo` | Validar individualmente un campo. |
| POST | `/validar` | Validar los datos de un formulario. |

**Importante:** la tabla muestra las rutas declaradas en `UsuarioController`, combinando cada ruta con el prefijo `/api/usuarios`.

La documentación detallada de parámetros, cuerpos JSON, respuestas y códigos HTTP está pendiente de desarrollo.

### 7.2. Otros módulos

Los siguientes controladores también forman parte de la API:

- `AuthController`
- `LogoutController`
- `CamionController`
- `AlquilerController`
- `ValoracionController`
- `ValidacionUsuarioController`

Sus endpoints se documentarán individualmente en futuras revisiones.

## 8. Frontend

El frontend está desarrollado con Vue.js y organizado mediante vistas y componentes reutilizables.

### Organización de las vistas

| Directorio | Contenido |
|---|---|
| `views/Auth` | Inicio de sesión, cierre de sesión y acceso no autorizado. |
| `views/Usuarios` | Creación, listado y perfil de usuarios. |
| `views/Camiones` | Listado y detalle de camiones. |
| `views/Alquileres` | Creación y listado de alquileres. |
| `views/Valoraciones` | Creación de valoraciones. |

### Componentes

Los componentes reutilizables se encuentran en `src/components`.

Actualmente se identifican:

- Componentes generales: cabecera y pie de página.
- Componentes del perfil de usuario.
- Componentes para mostrar alertas, datos, formularios, historial, alquileres y valoraciones.

### Navegación

La navegación se gestiona mediante Vue Router.

El archivo principal de configuración es:

```text
frontend/src/router/index.js
```

Las rutas concretas y sus restricciones de acceso se documentarán tras revisar su configuración.

## 9. Seguridad y autenticación

El backend utiliza Spring Security para gestionar la autenticación y autorización de las peticiones.

La aplicación incorpora autenticación mediante JWT (JSON Web Token).

Entre los componentes relacionados con la seguridad se encuentran:

- `SecurityConfig`: configuración de Spring Security.
- `CustomUserDetailsService`: carga de información del usuario.
- `JwtAuthenticationFilter`: filtro de autenticación JWT.
- `JwtUtil`: utilidades para trabajar con tokens.
- `CustomAuthenticationFailureHandler`: gestión de errores de autenticación.
- `CustomAccessDeniedHandler`: gestión de accesos no autorizados.

La descripción completa del proceso de autenticación, duración de los tokens y permisos de cada rol queda pendiente de documentar.

## 10. Validaciones

El proyecto utiliza Jakarta Validation y validadores personalizados.

Entre las validaciones implementadas se encuentran:

| Validador | Finalidad |
|---|---|
| `StrongPassword` | Comprobar los requisitos de seguridad de las contraseñas. |
| `UniqueApodo` | Comprobar la unicidad del apodo. |
| `UniqueEmail` | Comprobar la unicidad del correo electrónico. |
| `ValidTelefono` | Validar el formato del teléfono. |

Las validaciones se integran con los DTO y los servicios de la aplicación.

## 11. Instalación y ejecución

### Requisitos previos

Para trabajar con el proyecto se necesitan:

- Java 21.
- Docker.
- Docker Compose.
- Node.js y npm para ejecutar el frontend de manera independiente.

### Clonar el repositorio

```bash
git clone URL_DEL_REPOSITORIO
cd ProyectoAHSDM2E-main
```

### Construcción del backend

El proyecto incorpora Maven Wrapper, por lo que no es necesario tener Maven instalado globalmente.

En Windows:

```powershell
.\mvnw.cmd clean package
```

En Linux/macOS:

```bash
./mvnw clean package
```

### Ejecución mediante Docker

El proyecto incorpora los siguientes archivos:

- `Dockerfile`
- `docker-compose.yml`
- `wait-for-db.sh`

Estos archivos permiten configurar la ejecución mediante contenedores.

El comando de arranque y las variables de configuración se documentarán tras verificar el contenido de `docker-compose.yml`.

## 12. Pruebas

El proyecto incorpora pruebas automatizadas mediante JUnit, Mockito y Spring Boot Test.

Actualmente se identifican pruebas para los siguientes controladores:

- `AlquilerControllerTest`
- `CamionControllerTest`
- `UsuarioControllerTest`
- `ValoracionControllerTest`

Para ejecutar las pruebas desde Maven:

```bash
./mvnw test
```

En Windows:

```powershell
.\mvnw.cmd test
```

## 13. Documentación adicional

El proyecto utiliza Springdoc OpenAPI para generar documentación de la API REST.

La configuración permite disponer de documentación interactiva de los endpoints.

La URL concreta de acceso dependerá de la configuración de Springdoc y de los puertos utilizados.

## 14. Mejoras futuras

Esta sección recogerá las posibles mejoras y ampliaciones del proyecto.

Entre los aspectos que se podrán estudiar se encuentran:

- Ampliación de la documentación de la API REST.
- Mejora de la organización y separación de responsabilidades.
- Ampliación de las pruebas automatizadas.
- Revisión de la gestión de errores.
- Mejora de la validación de datos.
- Documentación del modelo de datos.
- Mejoras de seguridad.
- Optimización de consultas a la base de datos.

---

**Proyecto:** ProyectoAHSDM2E  
**Backend:** Java 21 · Spring Boot  
**Frontend:** Vue.js · Vite  
**Base de datos:** MariaDB  
**Infraestructura:** Docker