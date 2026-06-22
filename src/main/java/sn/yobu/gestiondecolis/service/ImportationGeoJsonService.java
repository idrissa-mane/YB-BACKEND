package sn.yobu.gestiondecolis.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.jdbc.core.JdbcTemplate;

import java.io.File;
import java.io.IOException;
import java.io.InputStream;

/**
 * Service responsable de l'importation et du traitement des données GeoJSON.
 */
@Service
@Slf4j
@RequiredArgsConstructor
public class ImportationGeoJsonService {

    private final JdbcTemplate jdbcTemplate;
    private final ObjectMapper objectMapper;

    /**
     * Importe des données à partir d'un chemin de fichier local.
     *
     * @param filePath Chemin absolu du fichier .geojson ou .json
     */
    @Transactional
    public void importGeoJson(String filePath) {
        log.info("Début de l'importation GeoJSON depuis le fichier : {}", filePath);
        try {
            File jsonFile = new File(filePath);
            if (!jsonFile.exists()) {
                throw new IOException("Le fichier spécifié n'existe pas.");
            }
            JsonNode rootNode = objectMapper.readTree(jsonFile);
            processGeoJson(rootNode);
        } catch (IOException e) {
            log.error("Erreur lors de la lecture du fichier GeoJSON : {}", filePath, e);
            throw new RuntimeException("Échec de l'importation du fichier", e);
        }
    }

    private void processGeoJson(JsonNode rootNode) {
        // CORRECTION : On extrait le tableau "elements" depuis la racine du JSON
        JsonNode nodes = rootNode.path("elements");

        // Préparer la requête SQL
        String sql = "INSERT INTO localites (nom, type_place, pays_code, latitude, longitude) VALUES (?, ?, ?, ?, ?)";

        if (nodes.isArray()) {
            log.info("Traitement de {} entités trouvées.", nodes.size());
            for (JsonNode node : nodes) {
                JsonNode tags = node.path("tags");

                // Dans ce format, le nom et le type sont dans l'objet 'tags'
                String nom = tags.hasNonNull("name") ? tags.get("name").asText() : null;
                String typePlace = tags.hasNonNull("place") ? tags.get("place").asText() : null;

                // Ignorer les éléments sans nom pour éviter de polluer la base
                if (nom == null || nom.isEmpty()) {
                    continue;
                }

                // Les coordonnées sont des champs directs 'lat' et 'lon'
                double latitude = node.path("lat").asDouble();
                double longitude = node.path("lon").asDouble();

                // Code pays par défaut pour votre extraction actuelle
                String paysCode = "SN"; 

                // 4. Insérer dans la base de données
                jdbcTemplate.update(sql, nom, typePlace, paysCode, latitude, longitude);
            }
            log.info("Importation terminée avec succès.");
        } else {
            log.warn("Le format JSON ne semble pas contenir de tableau d'entités valide.");
        }
    }
}