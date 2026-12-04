# 🧉 BuenMate — Backend

**API REST del e-commerce BuenMate, una tienda online de mates, termos y accesorios.**

El backend conecta el frontend con el catálogo, las cuentas de usuario, los pedidos y los datos para pagar por transferencia.

![Java](https://img.shields.io/badge/Java_17-ED8B00?style=for-the-badge&logo=openjdk&logoColor=white)
![Spring Boot](https://img.shields.io/badge/Spring_Boot_4.1-6DB33F?style=for-the-badge&logo=springboot&logoColor=white)
![MySQL](https://img.shields.io/badge/MySQL-4479A1?style=for-the-badge&logo=mysql&logoColor=white)
![JWT](https://img.shields.io/badge/JWT-000000?style=for-the-badge&logo=jsonwebtokens&logoColor=white)
![Docker](https://img.shields.io/badge/Docker-2496ED?style=for-the-badge&logo=docker&logoColor=white)

---

## 🎯 Objetivos

Proyecto desarrollado en el marco de la **Práctica Profesionalizante** de la **Tecnicatura Superior en Desarrollo de Software — ISP63**.

- 🌐 Proveer una API REST para el e-commerce BuenMate.
- 🧱 Organizar la aplicación por capas: Controller → Service → Repository → Model.
- 🔐 Autenticar usuarios con JWT y autorizar operaciones según los roles `USER` y `ADMIN`.
- 📦 Gestionar catálogo, categorías y pedidos, validando y actualizando el stock.
- 🧪 Verificar los componentes con pruebas automatizadas y una base H2 en memoria.

---

## 🚀 Tecnologías Utilizadas

| Categoría | Tecnología |
|---|---|
| 🖥️ Lenguaje | Java 17 |
| 🌱 Framework | Spring Boot 4.1 |
| 🗄️ Base de datos | MySQL · H2 para tests |
| 🔌 Persistencia | Spring Data JPA · Hibernate |
| 🔐 Seguridad | Spring Security · JWT · BCrypt |
| ✅ Validaciones | Jakarta Validation |
| 📖 Documentación | Springdoc OpenAPI · Swagger UI |
| 🧪 Testing | JUnit · Mockito · Spring Boot Test |
| 🐳 Contenedores | Docker · Docker Compose |
| 🔀 Control de versiones | Git & GitHub |
| 🛠️ IDE | IntelliJ IDEA |

---

## 👥 Destinatarios

🛍️ **Clientes** que quieran consultar productos y crear pedidos para pagar por transferencia.

🛡️ **Administradores** que necesiten gestionar el catálogo, las categorías y el estado de los pedidos.

---

## 🎮 Funcionalidades

| # | Funcionalidad | Descripción |
|---|---|---|
| 1 | 🔐 Registro e inicio de sesión | Autenticación con JWT y contraseñas protegidas con BCrypt. |
| 2 | 👤 Datos del usuario | Devuelve id, nombre, email y rol del usuario autenticado, sin exponer la contraseña. |
| 3 | 📦 Catálogo | Consulta pública de productos activos; el administrador puede consultar el catálogo completo. |
| 4 | 🏷️ Categorías | Consulta, creación y eliminación de categorías. |
| 5 | 🗂️ Gestión de productos (Admin) | Alta, edición y activación/desactivación de productos. La baja es lógica: no se agrega un endpoint para borrar productos. |
| 6 | 🖼️ Carga de imágenes (Admin) | Acepta imágenes JPG, JPEG, PNG y WEBP de hasta 5 MB y devuelve su URL. |
| 7 | 🛒 Creación de pedidos | Calcula el total con los precios vigentes, valida el stock y lo descuenta de forma transaccional. |
| 8 | 📜 Mis pedidos | Cada usuario autenticado puede consultar su propio historial. |
| 9 | ✅ Gestión de pedidos (Admin) | Consulta pedidos, filtra por estado y actualiza su estado. |
| 10 | 💸 Datos para transferencia | Consulta pública del CBU, alias, titular y WhatsApp del negocio. |

Los pedidos se crean inicialmente en estado `PENDIENTE`. La API informa los datos para transferir; no procesa pagos mediante una pasarela externa.

---

## 🔌 Endpoints principales

Los endpoints protegidos requieren el encabezado `Authorization: Bearer <token>`.

| Método | Endpoint | Acceso | Respuesta de éxito |
|---|---|---|---|
| `POST` | `/api/v1/auth/register` | Público | `201 Created` |
| `POST` | `/api/v1/auth/login` | Público | `200 OK` |
| `GET` | `/api/v1/auth/datosusuario` | Autenticado | `200 OK` |
| `GET` | `/api/productos/activos` | Público | `200 OK` |
| `GET` | `/api/productos` | `ADMIN` | `200 OK` |
| `GET` | `/api/productos/{id}` | `ADMIN` | `200 OK` |
| `POST` | `/api/productos` | `ADMIN` | `201 Created` |
| `PUT` | `/api/productos/{id}` | `ADMIN` | `200 OK` |
| `PATCH` | `/api/productos/{id}/activar` | `ADMIN` | `200 OK` |
| `PATCH` | `/api/productos/{id}/desactivar` | `ADMIN` | `200 OK` |
| `GET` | `/api/categorias` | Autenticado | `200 OK` |
| `GET` | `/api/categorias/{id}` | `ADMIN` | `200 OK` |
| `POST` | `/api/categorias` | `ADMIN` | `201 Created` |
| `DELETE` | `/api/categorias/{id}` | `ADMIN` | `200 OK` |
| `POST` | `/api/pedidos` | Autenticado | `201 Created` |
| `GET` | `/api/pedidos/mis-pedidos` | Autenticado | `200 OK` |
| `GET` | `/api/admin/pedidos?estado=PENDIENTE` | `ADMIN` | `200 OK` |
| `PATCH` | `/api/admin/pedidos/{id}/estado?estadoPedido=PAGADO` | `ADMIN` | `200 OK` |
| `POST` | `/api/imagenes/subir` | `ADMIN` | `201 Created` |
| `GET` | `/api/datos-transferencia` | Público | `200 OK` |
| `PUT` | `/api/admin/datos-transferencia` | `ADMIN` | `200 OK` |

Los endpoints de productos no incluyen `DELETE`: los productos se conservan y se pueden activar o desactivar.

---

## 📖 Documentación de la API

Con el servidor iniciado, podés consultar Swagger UI en:

```text
http://localhost:8080/swagger-ui/index.html
```

La especificación OpenAPI está disponible en:

```text
http://localhost:8080/v3/api-docs
```

---

## ⚙️ Configuración

La aplicación lee estas variables de entorno:

| Variable | Descripción | Valor de desarrollo |
|---|---|---|
| `DB_URL` | URL JDBC de MySQL | `jdbc:mysql://localhost:3306/buenmate_db?createDatabaseIfNotExist=true` |
| `DB_USERNAME` | Usuario de la base | `root` |
| `DB_PASSWORD` | Contraseña de la base | Configurar localmente |
| `JWT_SECRET` | Clave Base64 para firmar tokens | Configurar localmente |
| `JWT_EXPIRATION` | Duración del token en milisegundos | `86400000` |

`JWT_SECRET` debe ser una clave Base64 válida. Configurá credenciales propias y una clave segura antes de desplegar; no uses valores de desarrollo en producción.

El CORS del backend permite actualmente `http://localhost:4200`. Cambialo en `SecurityConfig` si el frontend se despliega en otro dominio.

---

## 🐳 Cómo levantar el proyecto con Docker

Requiere Docker Desktop o Docker Engine con Docker Compose. Definí `MYSQL_ROOT_PASSWORD` y una clave `JWT_SECRET` Base64 válida en un archivo `.env` local; no lo subas al repositorio.

```bash
docker compose up --build
```

- API: `http://localhost:8080`
- MySQL desde tu equipo: `localhost:3307`
- Swagger UI: `http://localhost:8080/swagger-ui/index.html`

Docker Compose conserva la base de datos y las imágenes subidas en volúmenes persistentes.

Para detener los servicios:

```bash
docker compose down
```

---

## 🧪 Tests

Los tests usan H2 en memoria con el perfil `test`, sin requerir una instancia local de MySQL.

En Windows:

```powershell
.\mvnw.cmd test
```

En Linux o macOS:

```bash
./mvnw test
```

---

## 👨‍💻 Autor

| Nombre | Rol |
|---|---|
| Gabriel Rivero | Desarrollador Full Stack |

---

<p align="center">ISP63 · Tecnicatura Superior en Desarrollo de Software · 2026</p>
