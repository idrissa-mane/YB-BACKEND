package sn.yobu.gestiondecolis.controller;

import java.util.List;
import java.util.Map;

import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * Contrôleur REST pour la gestion des villes (Villes).
 */
@RestController
@RequestMapping("/api/villes")
@RequiredArgsConstructor
public class VilleController {

    private final JdbcTemplate jdbcTemplate;

    // TODO: Injecter un service pour la logique métier des villes
    // private final VilleService villeService;
    // }

    @GetMapping
    public ResponseEntity<String> getAllVilles() {
        // TODO: Implémenter la logique pour récupérer toutes les villes
        return ResponseEntity.ok("Liste de toutes les villes (à implémenter)");
    }

    @GetMapping("/autocompletion")
    public List<Map<String, Object>> autocompletion(@RequestParam String recherche) {
        // Sécurité : Si moins de 3 lettres, on renvoie une liste vide instantanément
        if (recherche == null || recherche.trim().length() < 3) {
            return List.of();
        }

        // Requête SQL optimisée avec tri par importance (Villes > Communes > Villages)
        String sql =    "SELECT nom, type_place, latitude, longitude FROM localites " +
                        "WHERE LOWER(nom) LIKE LOWER(?) " +
                        "AND type_place IN ('city', 'town', 'suburb') " +
                        "ORDER BY CASE WHEN type_place = 'city' THEN 1 " +
                        "              WHEN type_place = 'town' THEN 2 " +
                        "              WHEN type_place = 'suburb' THEN 3 " +
                        "              ELSE 4 END, nom ASC " +
                        "LIMIT 10";

        // Le symbole % permet de chercher tout ce qui commence par les lettres tapées
        String rechercheFormattee = recherche.trim() + "%";

        return jdbcTemplate.queryForList(sql, rechercheFormattee);
    }

    @GetMapping("/proches")
    public List<Map<String, Object>> getClosestVilles(
            @RequestParam double latitude,
            @RequestParam double longitude) {

        // SQL query to find the 10 closest localities using the Haversine formula
        // 6371 is the Earth's radius in kilometers
        String sql = "SELECT " +
                     "    nom, " +
                     "    type_place, " +
                     "    latitude, " +
                     "    longitude, " +
                     "    (6371 * ACOS( " +
                     "        COS(RADIANS(?)) * COS(RADIANS(latitude)) * COS(RADIANS(longitude) - RADIANS(?)) + " +
                     "        SIN(RADIANS(?)) * SIN(RADIANS(latitude)) " +
                     "    )) AS distance " +
                     "FROM " +
                     "    localites " +
                     "WHERE " +
                     "    type_place IN ('city', 'town', 'suburb') " + // Filter for relevant place types
                     "ORDER BY " +
                     "    distance " +
                     "LIMIT 10";

        // The parameters for the query are latitude, longitude, and latitude again for the Haversine formula
        return jdbcTemplate.queryForList(sql, latitude, longitude, latitude);
    }

    @GetMapping("/relais")
    public List<Map<String, Object>> getClosestRelais(
            @RequestParam double latitude,
            @RequestParam double longitude) {

        // SQL query to find the 10 closest relais using the Haversine formula
        // 6371 is the Earth's radius in kilometers
        String sql = "SELECT " +
             "    nom_point, " +
             "    type_point, " +
             "    region, " +
             "    adresse, " +
             "    telephone, " +
             "    latitude, " +
             "    longitude, " +
             "    ROUND((6371 * ACOS( " +
             "        COS(RADIANS(?)) * COS(RADIANS(latitude)) * COS(RADIANS(longitude) - RADIANS(?)) + " +
             "        SIN(RADIANS(?)) * SIN(RADIANS(latitude)) " +
             "    ))::numeric, 1) AS distance " + // Arrondi à 1 décimale
             "FROM " +
             "    points_relais " +
             "WHERE " +
             "    type_point IN ('ems', 'poste', 'commerce') " + 
             "ORDER BY " +
             "    distance " +
             "LIMIT 3";

        // The parameters for the query are latitude, longitude, and latitude again for the Haversine formula
        return jdbcTemplate.queryForList(sql, latitude, longitude, latitude);
    }
}
