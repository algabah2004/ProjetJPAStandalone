package sn.edu.ept.testjpa;

import jakarta.persistence.EntityManager;
import jakarta.persistence.Persistence;
import sn.edu.ept.testjpa.entites.Actor;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.HashMap;
import java.util.Properties;

public class ListActeur {
    public static void main(String[] args) throws IOException {
        var options = new HashMap<String, String>();
        options.put("jakarta.persistence.jdbc.password", motDePasse());
        if (System.getenv("MYSQL_HOTE") != null || System.getenv("MYSQL_PORT") != null) {
            String hote = System.getenv().getOrDefault("MYSQL_HOTE", "127.0.0.1");
            String port = System.getenv().getOrDefault("MYSQL_PORT", "33316");
            options.put("jakarta.persistence.jdbc.url", "jdbc:mysql://" + hote + ":" + port
                + "/stock?sslMode=DISABLED&allowPublicKeyRetrieval=true");
        }
        try (var factory = Persistence.createEntityManagerFactory("DvdPU", options);
             var em = factory.createEntityManager()) {
            if (List.of(args).contains("--verifier")) {
                verifierMapping(em);
            }
            List<Actor> acteurs = em.createQuery(
                "select a from Actor a order by a.id", Actor.class
            ).getResultList();
            System.out.printf("%3s  %-18s %s%n", "ID", "Prénom", "Nom");
            for (Actor acteur : acteurs) {
                System.out.printf("%3d  %-18s %s%n",
                    acteur.getId(), acteur.getFirstName(), acteur.getLastName());
            }
            System.out.println("Total des acteurs = " + acteurs.size());
        }
    }

    private static void verifierMapping(EntityManager em) {
        var types = em.getMetamodel().getEntities();
        if (types.size() != 16) {
            throw new IllegalStateException("16 entités attendues, " + types.size() + " trouvées");
        }
        for (var type : types) {
            em.createQuery("select e from " + type.getName() + " e", type.getJavaType())
                .setMaxResults(1).getSingleResult();
        }
        System.out.println("Lecture des 16 entités réussie.");
    }

    private static String motDePasse() throws IOException {
        String valeur = System.getenv("LECTEUR_PASSWORD");
        if (valeur != null) return valeur;
        // Le dossier de travail dépend du lanceur (IntelliJ ou Maven).
        for (Path fichier : List.of(Path.of(".env"), Path.of("../.env"))) {
            if (!Files.isRegularFile(fichier)) continue;
            var config = new Properties();
            try (var flux = Files.newInputStream(fichier)) {
                config.load(flux);
            }
            if (config.containsKey("LECTEUR_PASSWORD")) return config.getProperty("LECTEUR_PASSWORD");
        }
        throw new IllegalStateException("Utiliser le lanceur indiqué dans README.md.");
    }
}
