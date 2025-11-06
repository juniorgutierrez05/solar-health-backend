package com.solarhealth.backend;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import javax.persistence.EntityManager;
import java.util.List;

@RestController
@RequestMapping("/api/ips")
@CrossOrigin(origins = "*")
public class IPSController {
    
    @Autowired
    private EntityManager entityManager;
    
    // ENDPOINT 1: Obtener todas las IPS
    @GetMapping
    public List<IPS> getAllIPS() {
        String sql = "SELECT i FROM IPS i";
        return entityManager.createQuery(sql, IPS.class).getResultList();
    }
    
    // ENDPOINT 2: Obtener una IPS por ID
    @GetMapping("/{id}")
    public IPS getIPSById(@PathVariable Integer id) {
        return entityManager.find(IPS.class, id);
    }
    
     // ENDPOINT 3: REGISTRAR NUEVA IPS (esto es lo importante)
    @PostMapping("/registrar")
    public String registrarIPS(@RequestBody IPS ips) {
        try {
            entityManager.persist(ips);
            return "IPS registrada exitosamente con ID: " + ips.getId();
        } catch (Exception e) {
            return "Error al registrar IPS: " + e.getMessage();
        }
    }
}