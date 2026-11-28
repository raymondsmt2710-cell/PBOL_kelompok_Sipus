# lib/

Library JAR (tanpa Maven/Gradle). Semua jar di folder ini otomatis masuk classpath lewat `-cp "lib/*"`.

| File | Wajib | Keterangan |
|---|---|---|
| `postgresql-42.7.2.jar` | Ya | Driver JDBC PostgreSQL. Versi lain 42.x juga bisa, unduh dari https://jdbc.postgresql.org/download/ bila perlu. |
| `flatlaf-3.x.jar` | Opsional | Tampilan modern + menu **Tampilan → Tema gelap**. Unduh dari https://central.sonatype.com/artifact/com.formdev/flatlaf. Tanpa jar ini aplikasi memakai Nimbus. |
