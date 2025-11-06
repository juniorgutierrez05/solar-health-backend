package com.solarhealth.backend;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import javax.persistence.EntityManager;
import java.util.List;

@RestController
@RequestMapping("/api/departamentos")
@CrossOrigin(origins = "*")
public class DepartamentoController {
    
    @Autowired
    private EntityManager entityManager;
    
    // ENDPOINT 1: Obtener todos los departamentos
    @GetMapping
    public List<Departamento> getAllDepartamentos() {
        String sql = "SELECT d FROM Departamento d";
        return entityManager.createQuery(sql, Departamento.class).getResultList();
    }
    
    // ENDPOINT 2: Obtener un departamento por ID
    @GetMapping("/{id}")
    public Departamento getDepartamentoById(@PathVariable Integer id) {
        return entityManager.find(Departamento.class, id);
    }
    
    
    
}