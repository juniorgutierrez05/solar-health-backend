package com.solarhealth.backend;

import javax.persistence.*;
import java.math.BigDecimal;

@Entity
@Table(name = "resultados_financieros")
public class ResultadosFinancieros {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    private Integer id;
    
    @Column(name = "id_sistema_fv")
    private Integer idSistemaFV;
    
    @Column(name = "capex", precision = 12, scale = 2)
    private BigDecimal capex;
    
    @Column(name = "opex", precision = 12, scale = 2)
    private BigDecimal opex;
    
    @Column(name = "vpn", precision = 15, scale = 2)
    private BigDecimal vpn;
    
    @Column(name = "tir", precision = 6, scale = 2)
    private BigDecimal tir;
    
    @Column(name = "inversion_inicial", precision = 12, scale = 2)
    private BigDecimal inversionInicial;
    
    public ResultadosFinancieros() {}
    
    // Getters y Setters
    public Integer getId() { return id; }
    public void setId(Integer id) { this.id = id; }
    
    public Integer getIdSistemaFV() { return idSistemaFV; }
    public void setIdSistemaFV(Integer idSistemaFV) { this.idSistemaFV = idSistemaFV; }
    
    public BigDecimal getCapex() { return capex; }
    public void setCapex(BigDecimal capex) { this.capex = capex; }
    
    public BigDecimal getOpex() { return opex; }
    public void setOpex(BigDecimal opex) { this.opex = opex; }
    
    public BigDecimal getVpn() { return vpn; }
    public void setVpn(BigDecimal vpn) { this.vpn = vpn; }
    
    public BigDecimal getTir() { return tir; }
    public void setTir(BigDecimal tir) { this.tir = tir; }
    
    public BigDecimal getInversionInicial() { return inversionInicial; }
    public void setInversionInicial(BigDecimal inversionInicial) { this.inversionInicial = inversionInicial; }
}