package com.solarhealth.backend;

import javax.persistence.*;

@Entity
@Table(name = "ips")
public class IPS {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    private Integer id;
    
    @Column(name = "nombre", length = 100)
    private String nombre;
    
    @Column(name = "tipo", length = 30)
    private String tipo;
    
    @Column(name = "num_consultorios")
    private Integer numConsultorios;
    
    @Column(name = "num_equipos")
    private Integer numEquipos;
    
    @Column(name = "id_ciudad")
    private Integer idCiudad;
    
    // Constructor vacío
    public IPS() {}
    
    // Getters y Setters
    public Integer getId() { return id; }
    public void setId(Integer id) { this.id = id; }
    
    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }
    
    public String getTipo() { return tipo; }
    public void setTipo(String tipo) { this.tipo = tipo; }
    
    public Integer getNumConsultorios() { return numConsultorios; }
    public void setNumConsultorios(Integer numConsultorios) { this.numConsultorios = numConsultorios; }
    
    public Integer getNumEquipos() { return numEquipos; }
    public void setNumEquipos(Integer numEquipos) { this.numEquipos = numEquipos; }
    
    public Integer getIdCiudad() { return idCiudad; }
    public void setIdCiudad(Integer idCiudad) { this.idCiudad = idCiudad; }
}