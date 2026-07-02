# 🐳 Guía Docker — Sistema de Matrículas (TechStore)

Todo lo que necesitas ejecutar en la terminal para levantar los contenedores,
subir la imagen a Docker Hub y conectarte a las 3 instancias de AWS EC2.

---

## 📁 Estructura de archivos Docker en este proyecto

```
Camila/
├── Dockerfile                              ← construye el backend Spring Boot
├── docker-compose-camila/
│   ├── docker-compose-db.yml               ← levanta SQL Server 2022
│   └── docker-compose-be.yml               ← levanta el backend
```

---

## 🔑 Credenciales importantes

| Cosa             | Valor                     |
|------------------|---------------------------|
| DB usuario       | `sa`                      |
| DB contraseña    | `TechStore123!`           |
| DB nombre        | `matriculas_db`           |
| Puerto DB        | `1433`                    |
| Puerto Backend   | `8080`                    |
| Docker Hub user  | `camila0814`              |
| Imagen backend   | `camila0814/techstore-backend:latest` |

---

## 🖥️ PARTE 1 — En tu máquina local (salón)

### Paso 1 — Abrir terminal en la carpeta del proyecto

```cmd
cd C:\Users\Camila\Downloads\Camila\Camila
```

---

### Paso 2 — Levantar la base de datos (SQL Server)

```cmd
docker compose -f docker-compose-camila/docker-compose-db.yml up -d
```

Espera ~30 segundos para que SQL Server arranque completamente.

**Verificar que está corriendo:**
```cmd
docker ps
```
Debes ver el contenedor `techstore-sqlserver` con estado `Up`.

**Ver los logs si algo falla:**
```cmd
docker logs techstore-sqlserver
```

---

### Paso 3 — Cargar el script SQL en la base de datos

Una vez que el contenedor de SQL Server esté corriendo, copia y ejecuta el script:

```cmd
docker exec -i techstore-sqlserver /opt/mssql-tools18/bin/sqlcmd -S localhost -U sa -P "TechStore123!" -No -i /dev/stdin < src/main/resources/db/techstore_db.sql
```

> Si el comando de arriba falla, usa SSMS con estos datos:
> - Servidor: `localhost,1433`
> - Usuario: `sa`
> - Contraseña: `TechStore123!`
> - Luego abre el archivo `src/main/resources/db/techstore_db.sql` y ejecuta con F5.

---

### Paso 4 — Construir y levantar el backend

```cmd
docker compose -f docker-compose-camila/docker-compose-be.yml up --build -d
```

Esto compila el JAR con Maven adentro del contenedor (tarda unos minutos la primera vez).

**Verificar que el backend responde:**
```cmd
curl http://localhost:8080/api/estudiantes
```

**Swagger UI disponible en:**
```
http://localhost:8080/swagger-ui/index.html
```

---

### Paso 5 — Detener todo cuando termines

```cmd
docker compose -f docker-compose-camila/docker-compose-be.yml down
docker compose -f docker-compose-camila/docker-compose-db.yml down
```

> Los datos de la BD **no se pierden** porque están en el volumen `techstore_sqlserver_data`.

---

## 🚀 PARTE 2 — Subir imagen al Docker Hub

### Paso 1 — Iniciar sesión en Docker Hub

```cmd
docker login
```

Ingresa tu usuario `camila0814` y tu contraseña cuando te lo pida.

---

### Paso 2 — Construir la imagen con tu tag

```cmd
docker build -t camila0814/techstore-backend:latest .
```

---

### Paso 3 — Subir la imagen

```cmd
docker push camila0814/techstore-backend:latest
```

Listo. Tu imagen queda pública en:
`https://hub.docker.com/r/camila0814/techstore-backend`

---

### Paso 4 — Subir cambios al repositorio Git

```cmd
git add .
git commit -m "feat: CRUD estudiantes + swagger + exportar/importar"
git push origin main
```

---

## ☁️ PARTE 3 — Conectarte a las 3 instancias AWS EC2

Tu arquitectura tiene **3 instancias separadas** según el esquema del curso:

| Instancia | Rol         | Qué corre                  |
|-----------|-------------|----------------------------|
| EC2 #1    | Base de datos | SQL Server en Docker     |
| EC2 #2    | Backend       | Spring Boot en Docker    |
| EC2 #3    | Frontend      | Angular en Nginx/Docker  |

---

### Conectarte a cada instancia (SSH)

Reemplaza `TU-IP-EC2` con la IP pública de cada instancia y `tu-clave.pem` con tu archivo de llave:

**EC2 Base de datos:**
```bash
ssh -i "tu-clave.pem" ec2-user@IP-EC2-BASE-DE-DATOS
```

**EC2 Backend:**
```bash
ssh -i "tu-clave.pem" ec2-user@IP-EC2-BACKEND
```

**EC2 Frontend:**
```bash
ssh -i "tu-clave.pem" ec2-user@IP-EC2-FRONTEND
```

> Si usas Ubuntu en vez de Amazon Linux, el usuario es `ubuntu` en lugar de `ec2-user`.

---

### En EC2 #1 — Instalar Docker y levantar SQL Server

```bash
# Instalar Docker
sudo yum update -y
sudo yum install docker -y
sudo service docker start
sudo usermod -aG docker ec2-user

# Levantar SQL Server
docker run -d \
  --name techstore-sqlserver \
  -e SA_PASSWORD="TechStore123!" \
  -e ACCEPT_EULA="Y" \
  -e MSSQL_PID="Developer" \
  -p 1433:1433 \
  --restart unless-stopped \
  mcr.microsoft.com/mssql/server:2022-latest
```

**Cargar el script SQL (copia el archivo primero con scp):**
```bash
# Desde tu máquina local, copia el script:
scp -i "tu-clave.pem" src/main/resources/db/techstore_db.sql ec2-user@IP-EC2-BASE-DE-DATOS:~

# Luego en la EC2 de base de datos:
docker exec -i techstore-sqlserver /opt/mssql-tools18/bin/sqlcmd \
  -S localhost -U sa -P "TechStore123!" -No < ~/techstore_db.sql
```

---

### En EC2 #2 — Instalar Docker y levantar el Backend

```bash
# Instalar Docker
sudo yum update -y
sudo yum install docker -y
sudo service docker start
sudo usermod -aG docker ec2-user

# Descargar tu imagen desde Docker Hub
docker pull camila0814/techstore-backend:latest

# Levantar el backend apuntando a la IP privada de EC2 #1
docker run -d \
  --name techstore-backend \
  -p 8080:8080 \
  -e DB_URL="jdbc:sqlserver://IP-PRIVADA-EC2-DB:1433;databaseName=matriculas_db;encrypt=true;trustServerCertificate=true" \
  -e DB_USER="sa" \
  -e DB_PASSWORD="TechStore123!" \
  -e DB_DRIVER="com.microsoft.sqlserver.jdbc.SQLServerDriver" \
  --restart on-failure \
  camila0814/techstore-backend:latest
```

> ⚠️ Reemplaza `IP-PRIVADA-EC2-DB` con la IP **privada** (no pública) de tu EC2 de base de datos.
> Las IPs privadas dentro de la misma VPC se ven entre sí.

**Verificar que funciona:**
```bash
curl http://localhost:8080/api/estudiantes
```

---

### En EC2 #3 — Frontend Angular con Nginx

```bash
# Instalar Docker
sudo yum update -y
sudo yum install docker -y
sudo service docker start
sudo usermod -aG docker ec2-user

# Levantar el frontend (si tienes la imagen en Docker Hub)
docker run -d \
  --name techstore-frontend \
  -p 80:80 \
  --restart unless-stopped \
  camila0814/techstore-frontend:latest
```

> Si aún no tienes imagen del frontend, primero construye y sube desde tu máquina:
> ```cmd
> cd C:\Users\Camila\Downloads\Camila\techstore-frontend
> docker build -t camila0814/techstore-frontend:latest .
> docker push camila0814/techstore-frontend:latest
> ```

---

## 🔒 Puertos que debes abrir en los Security Groups de AWS

| EC2        | Puerto | Protocolo | Desde                    |
|------------|--------|-----------|--------------------------|
| EC2 DB     | 1433   | TCP       | IP privada de EC2 Backend |
| EC2 Backend| 8080   | TCP       | IP privada de EC2 Frontend + tu IP |
| EC2 Frontend| 80   | TCP       | 0.0.0.0/0 (todo internet) |
| Todas      | 22     | TCP       | Tu IP (para SSH)         |

---

## 🧹 Comandos útiles de Docker

```bash
# Ver todos los contenedores corriendo
docker ps

# Ver logs de un contenedor
docker logs techstore-backend
docker logs techstore-sqlserver

# Entrar al contenedor del backend
docker exec -it techstore-backend sh

# Detener y eliminar un contenedor
docker stop techstore-backend
docker rm techstore-backend

# Ver imágenes descargadas
docker images

# Eliminar imagen local
docker rmi camila0814/techstore-backend:latest

# Ver volúmenes (datos persistentes de la BD)
docker volume ls
```

---

## ✅ Checklist para el día de la presentación

- [ ] Docker Desktop corriendo en tu laptop
- [ ] `docker compose -f docker-compose-camila/docker-compose-db.yml up -d` ejecutado
- [ ] Script SQL cargado en la BD
- [ ] `docker compose -f docker-compose-camila/docker-compose-be.yml up --build -d` ejecutado
- [ ] Swagger UI abre en `http://localhost:8080/swagger-ui/index.html`
- [ ] Frontend Angular corriendo con `ng serve` o en Docker
- [ ] Imagen subida a Docker Hub con `docker push`
- [ ] Git push con todos los cambios

---

*Cualquier duda: revisa los logs con `docker logs <nombre-contenedor>`*
