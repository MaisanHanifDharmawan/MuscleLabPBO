# MuscleLab

Aplikasi gym MuscleLab. Project ini dikerjakan bertahap per modul anggota;
modul Anggota 3 (booking, konfirmasi sesi, AI chatbot) mengikuti `AGENTS.md`.

## Setup pengembangan (Fase 0)

Prasyarat: JDK 21 LTS, Maven 3.9+, database MariaDB/MySQL lokal.

1. Buat database + user aplikasi (jangan commit kredensial; pakai env var):

   ```sql
   CREATE DATABASE musclelab CHARACTER SET utf8mb4;
   CREATE USER 'musclelab_app'@'127.0.0.1' IDENTIFIED BY '<ganti>';
   CREATE USER 'musclelab_app'@'localhost' IDENTIFIED BY '<ganti>';
   GRANT ALL PRIVILEGES ON musclelab.* TO 'musclelab_app'@'127.0.0.1';
   GRANT ALL PRIVILEGES ON musclelab.* TO 'musclelab_app'@'localhost';
   ```

2. Set environment variable (PowerShell):

   ```powershell
   [Environment]::SetEnvironmentVariable('SPRING_DATASOURCE_URL','jdbc:mariadb://127.0.0.1:3306/musclelab','User')
   [Environment]::SetEnvironmentVariable('SPRING_DATASOURCE_USERNAME','musclelab_app','User')
   [Environment]::SetEnvironmentVariable('SPRING_DATASOURCE_PASSWORD','<password>','User')
   ```

   Untuk MySQL asli gunakan URL `jdbc:mysql://127.0.0.1:3306/musclelab` dan
   driver `com.mysql:mysql-connector-j` di `pom.xml`.

3. Jalankan & uji:

   ```powershell
   mvn -q test              # memakai H2 in-memory untuk test
   mvn spring-boot:run      # http://localhost:8080 (perlu MariaDB/MySQL menyala)
   ```

## Status

Lihat Progress Tracker dan Progress Log di `AGENTS.md`.
