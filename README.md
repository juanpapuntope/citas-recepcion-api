# citas-recepcion-api

Web services del **Recepcionista** del centro de terapias (Spring Boot · Java 21 · base `citas_db`).
El equipo construye todo el código siguiendo su guía.

Ramas: `rama-1-login-agenda-atencion`, `rama-2-pagos`, `rama-3-comprobantes`, `rama-4-cobros-caja`.

## Ejecutar en la PC (perfil dev, MySQL de XAMPP)

1. XAMPP: Start en Apache y MySQL. phpMyAdmin → Importar → `database/citas_db.sql`.
2. `.\mvnw spring-boot:run` y abrir http://localhost:8080/

## Ejecutar en Codespaces (perfil demo, H2 en memoria)

Code → Codespaces → crear sobre la rama. Arranca solo. Puerto 8080 en **Public**.

> Los datos iniciales incluyen `Clave123` como contraseña de prueba. Al iniciar la API, las contraseñas que aún estén en texto plano se migran a hashes BCrypt; el login compara la contraseña recibida con ese hash.
