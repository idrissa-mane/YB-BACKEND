package sn.yobu.gestiondecolis.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.io.InputStream;

/**
 * Runner de démarrage pour importer automatiquement les données GeoJSON au lancement de l'application.
 */
@Component
@Slf4j
@RequiredArgsConstructor
public class ImportationDataRunner implements CommandLineRunner {

    private final ImportationGeoJsonService importationGeoJsonService;

    @Override
    public void run(String... args) throws Exception {
        log.info("Vérification de la présence de données GeoJSON à importer au démarrage...");

        // Tentative de chargement du fichier depuis le classpath (src/main/resources/data/senegal.json)
        String filePath = "src/main/resources/data/senegal.geojson";
        java.io.File file = new java.io.File(filePath);

        if (file.exists()) {
            log.info("Fichier trouvé : {}. Lancement du processus d'importation...", filePath);
            //importationGeoJsonService.importGeoJson(filePath);
        } else {
            log.info("Aucun fichier trouvé à '{}'. L'importation automatique est ignorée.", filePath);
        }
    }
}