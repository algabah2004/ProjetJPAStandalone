import java.io.IOException;
import java.net.ServerSocket;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Comparator;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.TimeUnit;

import static java.lang.ProcessBuilder.Redirect.*;

/** Exécution sans Docker, dans une instance MySQL privée et temporaire. */
class MysqlLocal {
    static final boolean WINDOWS = System.getProperty("os.name").startsWith("Windows");
    static final String BIN = trouverMysql();
    static final String ROOT = UUID.randomUUID().toString();
    static final String LECTEUR = UUID.randomUUID().toString();
    static final String GESTION = UUID.randomUUID().toString();

    static String trouverMysql() {
        if (System.getenv("MYSQL_BIN") != null)
            return Path.of(System.getenv("MYSQL_BIN")) + java.io.File.separator;
        if (WINDOWS) {
            for (String version : List.of("8.4", "8.0")) {
                var bin = Path.of(System.getenv("ProgramFiles"), "MySQL", "MySQL Server " + version, "bin");
                if (Files.exists(bin.resolve("mysqld.exe"))) return bin + "\\";
            }
        }
        if (Files.exists(Path.of("/usr/local/mysql/bin/mysqld"))) return "/usr/local/mysql/bin/";
        if (Files.exists(Path.of("/usr/sbin/mysqld"))) return "/usr/sbin/";
        return "";
    }

    static ProcessBuilder commande(String... args) {
        return new ProcessBuilder(args).inheritIO();
    }

    static void lancer(ProcessBuilder pb) throws Exception {
        if (pb.start().waitFor() != 0)
            throw new IOException("Echec de " + pb.command().getFirst());
    }

    static ProcessBuilder maven(String... args) {
        var pb = WINDOWS ? commande("cmd.exe", "/d", "/c", "mvn.cmd") : commande("mvn");
        pb.command().addAll(List.of("-B", "-ntp"));
        pb.command().addAll(List.of(args));
        return pb;
    }

    static ProcessBuilder client(int port, String outil) {
        String exe = BIN.equals("/usr/sbin/") ? outil : BIN + outil;
        var pb = commande(exe, "--no-defaults", "--host=127.0.0.1", "--port=" + port,
                "--protocol=tcp", "--user=root", "--connect-timeout=2");
        pb.environment().put("MYSQL_PWD", ROOT);
        return pb;
    }

    static void executer(ProcessBuilder pb, int port) throws Exception {
        pb.environment().put("MYSQL_HOTE", "127.0.0.1");
        pb.environment().put("MYSQL_PORT", String.valueOf(port));
        pb.environment().put("LECTEUR_PASSWORD", LECTEUR);
        pb.environment().put("MYSQL_PASSWORD", GESTION);
        lancer(pb);
    }

    static void tester(Path dossier, int port) throws Exception {
        String donnees = "--datadir=" + dossier.resolve("data");
        lancer(commande(BIN + "mysqld", "--no-defaults", "--initialize-insecure", donnees));
        // Le mot de passe aléatoire est fixé avant la première connexion réseau.
        Path init = Files.writeString(dossier.resolve("init.sql"),
                "ALTER USER 'root'@'localhost' IDENTIFIED BY '" + ROOT + "';\n");
        Process serveur = commande(BIN + "mysqld", "--no-defaults", donnees, "--bind-address=127.0.0.1",
                "--port=" + port, "--mysqlx=OFF", "--skip-log-bin", "--secure-file-priv=NULL",
                "--init-file=" + init, "--log-error=" + dossier.resolve("mysql.log")).start();
        try {
            var sql = client(port, "mysql");
            sql.command().add("--default-character-set=utf8mb4");
            var sonde = client(port, "mysql").redirectOutput(DISCARD).redirectError(DISCARD);
            sonde.command().add("--execute=SELECT 1");
            for (int n = 0; sonde.start().waitFor() != 0; n++) {
                if (!serveur.isAlive() || n >= 60)
                    throw new IOException("Demarrage de MySQL impossible. " + Files.readString(dossier.resolve("mysql.log")));
                Thread.sleep(500);
            }
            Files.delete(init);
            for (String nom : List.of("01_schema.sql", "02_data.sql", "03_film.sql")) {
                System.out.println("Restauration de " + nom);
                lancer(sql.redirectInput(Path.of("sql", nom).toFile()));
            }
            var droits = Files.writeString(dossier.resolve("droits.sql"), """
                CREATE DATABASE reseau_dvd;
                CREATE USER 'gestion'@'localhost' IDENTIFIED BY '%s';
                GRANT ALL ON reseau_dvd.* TO 'gestion'@'localhost';
                CREATE USER 'lecteur'@'localhost' IDENTIFIED BY '%s';
                GRANT SELECT ON stock.* TO 'lecteur'@'localhost';
                GRANT SELECT ON client.* TO 'lecteur'@'localhost';
                GRANT SELECT ON boutique.* TO 'lecteur'@'localhost';
                """.formatted(GESTION, LECTEUR));
            lancer(sql.redirectInput(droits.toFile()));
            Files.delete(droits);
            lancer(sql.redirectInput(Path.of("sql", "controles.sql").toFile()));
            executer(maven("-q", "-pl", "TestJpa", "exec:java", "-Dexec.args=--verifier"), port);
            executer(commande("java", "-jar", "GestionBoutiques/target/GestionBoutiques-1.0.0.jar"), port);
        } finally {
            if (serveur.isAlive()) {
                var stop = client(port, "mysqladmin");
                stop.command().add("shutdown");
                stop.start().waitFor(15, TimeUnit.SECONDS);
                if (!serveur.waitFor(10, TimeUnit.SECONDS)) serveur.destroyForcibly().waitFor();
            }
        }
    }

    public static void main(String[] args) throws Exception {
        System.out.println("Verification de MySQL, compilation et tests...");
        lancer(commande(BIN + "mysqld", "--no-defaults", "--version"));
        lancer(maven("clean", "verify"));
        int port;
        try (var libre = new ServerSocket(0)) { port = libre.getLocalPort(); }
        Path dossier = Files.createTempDirectory("ept-jpa-");
        try {
            tester(dossier, port);
        } finally {
            try (var fichiers = Files.walk(dossier)) {
                for (Path f : fichiers.sorted(Comparator.reverseOrder()).toList()) Files.deleteIfExists(f);
            }
        }
    }
}
