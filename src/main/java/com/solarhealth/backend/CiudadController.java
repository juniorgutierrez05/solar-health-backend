package com.solarhealth.backend;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import javax.persistence.EntityManager;
import java.util.List;

@RestController
@RequestMapping("/api/ciudades")
@CrossOrigin(origins = "*")
public class CiudadController {
    
    @Autowired
    private EntityManager entityManager;
    
    @GetMapping
    public List<Ciudad> getAllCiudades() {
        String sql = "SELECT c FROM Ciudad c";
        return entityManager.createQuery(sql, Ciudad.class).getResultList();
    }
}
