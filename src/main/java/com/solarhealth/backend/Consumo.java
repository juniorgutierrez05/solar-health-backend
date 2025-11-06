package com.solarhealth.backend;

import javax.persistence.*;
import java.math.BigDecimal;
import java.util.Date;

@Entity
@Table(name = "consumo")
public class Consumo {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    private Integer id;
    
    @Column(name = "id_ips")
    private Integer idIPS;
    
    @Column(name = "mes", length = 15)
    private String mes;
    
    @Column(name = "año")
    private Integer año;
    
    @Column(name = "consumo_kwh", precision = 10, scale = 2)
    private BigDecimal consumoKwh;
    
    @Column(name = "fecha_registro")
    private Date fechaRegistro;
    
    public Consumo() {}
    
    // Getters y Setters
    public Integer getId() { return id; }
    public void setId(Integer id) { this.id = id; }
    
    public Integer getIdIPS() { return idIPS; }
    public void setIdIPS(Integer idIPS) { this.idIPS = idIPS; }
    
    public String getMes() { return mes; }
    public void setMes(String mes) { this.mes = mes; }
    
    public Integer getAño() { return año; }
    public void setAño(Integer año) { this.año = año; }
    
    public BigDecimal getConsumoKwh() { return consumoKwh; }
    public void setConsumoKwh(BigDecimal consumoKwh) { this.consumoKwh = consumoKwh; }
    
    public Date getFechaRegistro() { return fechaRegistro; }
    public void setFechaRegistro(Date fechaRegistro) { this.fechaRegistro = fechaRegistro; }
}