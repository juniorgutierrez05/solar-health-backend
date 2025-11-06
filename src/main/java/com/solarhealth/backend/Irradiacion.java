package com.solarhealth.backend;

import javax.persistence.*;
import java.math.BigDecimal;

@Entity
@Table(name = "irradiacion")
public class Irradiacion {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    private Integer id;
    
    @Column(name = "id_ciudad")
    private Integer idCiudad;
    
    @Column(name = "mes", length = 15)
    private String mes;
    
    @Column(name = "irradiacion_kwh_m2_mes", precision = 6, scale = 2)
    private BigDecimal irradiacionKwhM2;
    
    public Irradiacion() {}
    
    // Getters y Setters
    public Integer getId() { return id; }
    public void setId(Integer id) { this.id = id; }
    
    public Integer getIdCiudad() { return idCiudad; }
    public void setIdCiudad(Integer idCiudad) { this.idCiudad = idCiudad; }
    
    public String getMes() { return mes; }
    public void setMes(String mes) { this.mes = mes; }
    
    public BigDecimal getIrradiacionKwhM2() { return irradiacionKwhM2; }
    public void setIrradiacionKwhM2(BigDecimal irradiacionKwhM2) { this.irradiacionKwhM2 = irradiacionKwhM2; }
}