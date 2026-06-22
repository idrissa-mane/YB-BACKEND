package sn.yobu.gestiondecolis;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import java.util.HashMap;
import java.util.Map;

@RestController // Indique que cette classe est un contrôleur API REST
public class MessageController {

    @GetMapping("/api/hello") // Définit l'URL d'accès
    public Map<String, String> sayHello(@RequestParam(value = "name", defaultValue = "World") String name) {
        HashMap<String, String> map = new HashMap<>();
        map.put("message", "Bonjour " + name);
        map.put("status", "success");
        return map; // Spring convertit automatiquement la Map en format JSON
    }
}
