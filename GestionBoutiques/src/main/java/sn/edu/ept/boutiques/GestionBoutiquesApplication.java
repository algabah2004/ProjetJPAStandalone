package sn.edu.ept.boutiques;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.jdbc.core.JdbcTemplate;

@SpringBootApplication
public class GestionBoutiquesApplication {
    public static void main(String[] args) {
        try (var contexte = SpringApplication.run(GestionBoutiquesApplication.class, args)) {
            // Après la création du schéma par Hibernate, interroger le catalogue MySQL.
            var jdbc = contexte.getBean(JdbcTemplate.class);
            var tables = jdbc.queryForList("""
                SELECT table_name FROM information_schema.tables
                WHERE table_schema = DATABASE() AND table_type = 'BASE TABLE'
                ORDER BY table_name
                """, String.class);
            var cles = jdbc.queryForObject("""
                SELECT COUNT(*) FROM information_schema.referential_constraints
                WHERE constraint_schema = DATABASE()
                """, Integer.class);
            System.out.println("Tables de reseau_dvd : " + String.join(", ", tables));
            System.out.printf("Total : %d tables et %d clés étrangères.%n", tables.size(), cles);
            if (tables.size() != 14 || cles != 15) {
                throw new IllegalStateException("Schéma incomplet ou différent du modèle attendu.");
            }
        }
    }
}
