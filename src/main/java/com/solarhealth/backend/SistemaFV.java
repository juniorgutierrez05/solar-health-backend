package com.solarhealth.backend;

import javax.persistence.*;
import java.math.BigDecimal;

@Entity
@Table(name = "sistema_fv")
public class SistemaFV {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    private Integer id;
    
    @Column(name = "id_ips")
    private Integer idIPS;
    
    @Column(name = "energia_generada_kwh_mes", precision = 10, scale = 2)
    private BigDecimal energiaGeneradaKwhMes;
    
    public SistemaFV() {}
    
    // Getters y Setters
    public Integer getId() { return id; }
    public void setId(Integer id) { this.id = id; }
    
    public Integer getIdIPS() { return idIPS; }
    public void setIdIPS(Integer idIPS) { this.idIPS = idIPS; }
    
    public BigDecimal getEnergiaGeneradaKwhMes() { return energiaGeneradaKwhMes; }
    public void setEnergiaGeneradaKwhMes(BigDecimal energiaGeneradaKwhMes) { this.energiaGeneradaKwhMes = energiaGeneradaKwhMes; }
}