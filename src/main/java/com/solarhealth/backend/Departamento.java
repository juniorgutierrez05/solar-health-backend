package com.solarhealth.backend;

import javax.persistence.*;

@Entity
@Table(name = "departamento")
public class Departamento {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    private Integer id;
    
    @Column(name = "nombre", length = 50)
    private String nombre;
    
    // Constructor vacío (OBLIGATORIO para JPA)
    public Departamento() {}
    
    // Constructor con parámetros
    public Departamento(String nombre) {
        this.nombre = nombre;
    }
    
    // GETTERS Y SETTERS - Estos son métodos para acceder a los datos
    
    public Integer getId() { 
        return id; 
    }
    
    public void setId(Integer id) { 
        this.id = id; 
    }
    
    public String getNombre() { 
        return nombre; 
    }
    
    public void setNombre(String nombre) { 
        this.nombre = nombre; 
    }
}
