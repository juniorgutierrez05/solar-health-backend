package com.solarhealth.backend;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import org.springframework.transaction.annotation.Transactional;
import javax.persistence.EntityManager;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;
import java.util.List;

@RestController
@RequestMapping("/api/registro")
@CrossOrigin(origins = "*")
@Transactional 
public class RegistroController {
    
    @Autowired
    private EntityManager entityManager;
    
    // CONSTANTES PARA CÁLCULOS
    private static final BigDecimal COSTO_KWH = new BigDecimal("0.18"); // Costo promedio por kWh en $
    private static final int VIDA_UTIL_SISTEMA = 25; // Años
    private static final BigDecimal TASA_DESCUENTO = new BigDecimal("0.08"); // 8% anual
    private static final BigDecimal EFICIENCIA_SISTEMA = new BigDecimal("0.85"); // 85% de eficiencia
    private static final BigDecimal AREA_PANEL = new BigDecimal("1.6"); // m² por panel
    private static final BigDecimal POTENCIA_PANEL = new BigDecimal("0.5"); // kW por panel
    
    // ENDPOINT PRINCIPAL: Registro completo
    @PostMapping("/completo")
    public Map<String, Object> registroCompleto(@RequestBody Map<String, Object> datos) {
        Map<String, Object> respuesta = new HashMap<>();
        
        try {
            // 1. REGISTRAR IPS
            IPS ips = registrarIPS(datos);
            
            // 2. REGISTRAR CONSUMO
            Consumo consumo = registrarConsumo(datos, ips.getId());
            
            // 3. OBTENER IRRADIACIÓN REAL DE LA BD
            BigDecimal irradiacion = obtenerIrradiacionReal(ips.getIdCiudad(), consumo.getMes());
            
            // 4. CALCULAR Y REGISTRAR ENERGÍA GENERADA CON DATOS REALES
            BigDecimal energiaGenerada = calcularEnergiaGeneradaReal(ips, consumo, irradiacion);
            SistemaFV sistemaFV = registrarSistemaFV(ips.getId(), energiaGenerada);
            
            // 5. CALCULAR Y REGISTRAR RESULTADOS FINANCIEROS
            Map<String, Object> resultados = calcularResultadosFinancierosReales(ips, consumo, energiaGenerada, irradiacion);
            registrarResultadosFinancieros(sistemaFV.getId(), resultados);
            
            // 6. PREPARAR RESPUESTA COMPLETA
            respuesta.put("success", true);
            respuesta.put("id_ips", ips.getId());
            respuesta.put("ips_registrada", ips);
            respuesta.put("consumo_registrado", consumo);
            respuesta.put("irradiacion_kwh_m2", irradiacion);
            respuesta.put("energia_generada_kwh_mes", energiaGenerada);
            respuesta.put("resultados_financieros", resultados);
            
            // Comparar BigDecimal correctamente
            boolean esViable = energiaGenerada.compareTo(consumo.getConsumoKwh()) >= 0;
            respuesta.put("es_viable", esViable);
            
        } catch (Exception e) {
            respuesta.put("success", false);
            respuesta.put("error", "Error en el registro: " + e.getMessage());
            e.printStackTrace();
        }
        
        return respuesta;
    }
    
    // MÉTODO 1: REGISTRAR IPS
    private IPS registrarIPS(Map<String, Object> datos) {
        IPS ips = new IPS();
        ips.setNombre((String) datos.get("nombre_ips"));
        ips.setTipo((String) datos.get("tipo_ips"));
        ips.setNumConsultorios(Integer.parseInt(datos.get("num_consultorios").toString()));
        ips.setNumEquipos(Integer.parseInt(datos.get("num_equipos").toString()));
        ips.setIdCiudad(Integer.parseInt(datos.get("id_ciudad").toString()));
        
        entityManager.persist(ips);
        entityManager.flush();
        
        return ips;
    }
    
    // MÉTODO 2: REGISTRAR CONSUMO
    private Consumo registrarConsumo(Map<String, Object> datos, Integer idIPS) {
        Consumo consumo = new Consumo();
        consumo.setIdIPS(idIPS);
        consumo.setMes((String) datos.get("mes_consumo"));
        consumo.setAño(Integer.parseInt(datos.get("año_consumo").toString()));
        
        // Convertir a BigDecimal
        BigDecimal consumoKwh = new BigDecimal(datos.get("consumo_kwh").toString());
        consumo.setConsumoKwh(consumoKwh);
        
        consumo.setFechaRegistro(new Date());
        
        entityManager.persist(consumo);
        return consumo;
    }
    
    // MÉTODO 3: OBTENER IRRADIACIÓN REAL DE LA BD
    private BigDecimal obtenerIrradiacionReal(Integer idCiudad, String mes) {
        try {
            String sql = "SELECT i FROM Irradiacion i WHERE i.idCiudad = :idCiudad AND i.mes = :mes";
            List<Irradiacion> resultados = entityManager.createQuery(sql, Irradiacion.class)
                    .setParameter("idCiudad", idCiudad)
                    .setParameter("mes", mes)
                    .getResultList();
            
            if (!resultados.isEmpty()) {
                return resultados.get(0).getIrradiacionKwhM2();
            } else {
                // Si no encuentra datos, usar valor por defecto
                return new BigDecimal("4.5"); // kWh/m²/día
            }
        } catch (Exception e) {
            return new BigDecimal("4.5"); // Valor por defecto en caso de error
        }
    }
    
    // MÉTODO 4: CALCULAR ENERGÍA GENERADA CON DATOS REALES
    private BigDecimal calcularEnergiaGeneradaReal(IPS ips, Consumo consumo, BigDecimal irradiacion) {
        // 1. Calcular área disponible para paneles
        BigDecimal areaDisponible = calcularAreaDisponible(ips);
        
        // 2. Calcular número máximo de paneles que caben
        int numPaneles = areaDisponible.divide(AREA_PANEL, 0, RoundingMode.DOWN).intValue();
        
        // 3. Calcular potencia instalada máxima
        BigDecimal potenciaInstalada = POTENCIA_PANEL.multiply(new BigDecimal(numPaneles));
        
        // 4. Calcular energía generada mensual REAL
        BigDecimal diasMes = new BigDecimal("30");
        BigDecimal energiaGeneradaMensual = potenciaInstalada
                .multiply(irradiacion)
                .multiply(EFICIENCIA_SISTEMA);
        
        return energiaGeneradaMensual.setScale(2, RoundingMode.HALF_UP);
    }
    
    // MÉTODO 5: REGISTRAR SISTEMA FV
    private SistemaFV registrarSistemaFV(Integer idIPS, BigDecimal energiaGenerada) {
        SistemaFV sistemaFV = new SistemaFV();
        sistemaFV.setIdIPS(idIPS);
        sistemaFV.setEnergiaGeneradaKwhMes(energiaGenerada);
        
        entityManager.persist(sistemaFV);
        entityManager.flush();
        
        return sistemaFV;
    }
    
    // MÉTODO 6: CALCULAR ÁREA DISPONIBLE PARA PANELES
    private BigDecimal calcularAreaDisponible(IPS ips) {
        // Estimación basada en el tamaño de la IPS
        BigDecimal areaBase = new BigDecimal(ips.getNumConsultorios()).multiply(new BigDecimal("20.0"));
        BigDecimal areaEquipos = new BigDecimal(ips.getNumEquipos()).multiply(new BigDecimal("5.0"));
        BigDecimal areaTotal = areaBase.add(areaEquipos);
        
        // Considerar que solo el 60% del área es usable para paneles
        return areaTotal.multiply(new BigDecimal("0.6"));
    }
    
    // MÉTODO 7: CALCULAR RESULTADOS FINANCIEROS CON DATOS REALES
    private Map<String, Object> calcularResultadosFinancierosReales(IPS ips, Consumo consumo, BigDecimal energiaGenerada, BigDecimal irradiacion) {
        Map<String, Object> resultados = new HashMap<>();
        
        // 1. Calcular potencia instalada real
        BigDecimal areaDisponible = calcularAreaDisponible(ips);
        int numPaneles = areaDisponible.divide(AREA_PANEL, 0, RoundingMode.DOWN).intValue();
        BigDecimal potenciaInstalada = POTENCIA_PANEL.multiply(new BigDecimal(numPaneles));
        
        // 2. CÁLCULO DE CAPEX REAL
        BigDecimal capex = calcularCAPEXReal(numPaneles, potenciaInstalada);
        
        // 3. CÁLCULO DE OPEX REAL
        BigDecimal opex = calcularOPEXReal(capex);
        
        // 4. CÁLCULO DE AHORRO ANUAL REAL
        BigDecimal ahorroAnual = calcularAhorroAnualReal(consumo.getConsumoKwh(), energiaGenerada);
        
        // 5. CÁLCULOS FINANCIEROS COMPLETOS
        BigDecimal vpn = calcularVPNCompleto(capex, opex, ahorroAnual);
        BigDecimal tir = calcularTIRCompleto(capex, ahorroAnual, opex);
        BigDecimal periodoRetorno = calcularPeriodoRetorno(capex, ahorroAnual, opex);
        
        // 6. DATOS TÉCNICOS
        resultados.put("capex", capex);
        resultados.put("opex", opex);
        resultados.put("vpn", vpn);
        resultados.put("tir", tir);
        resultados.put("inversion", capex);
        resultados.put("ahorro_anual", ahorroAnual);
        resultados.put("periodo_retorno", periodoRetorno);
        resultados.put("num_paneles", numPaneles);
        resultados.put("potencia_instalada_kw", potenciaInstalada.setScale(2, RoundingMode.HALF_UP));
        resultados.put("area_utilizada_m2", areaDisponible.setScale(2, RoundingMode.HALF_UP));
        resultados.put("irradiacion_utilizada", irradiacion);
        
        return resultados;
    }
    
    // MÉTODOS DE CÁLCULO ESPECÍFICOS CON BIGDECIMAL
    
    private BigDecimal calcularCAPEXReal(int numPaneles, BigDecimal potenciaInstalada) {
        BigDecimal costoPaneles = new BigDecimal(numPaneles).multiply(new BigDecimal("300")); // $300 por panel
        BigDecimal costoInversor = potenciaInstalada.multiply(new BigDecimal("800")); // $800 por kW
        BigDecimal costoInstalacion = (costoPaneles.add(costoInversor)).multiply(new BigDecimal("0.3")); // 30% adicional
        BigDecimal capex = costoPaneles.add(costoInversor).add(costoInstalacion);
        return capex.setScale(2, RoundingMode.HALF_UP);
    }
    
    private BigDecimal calcularOPEXReal(BigDecimal capex) {
        return capex.multiply(new BigDecimal("0.015")).setScale(2, RoundingMode.HALF_UP); // 1.5% del CAPEX anual
    }
    
    private BigDecimal calcularAhorroAnualReal(BigDecimal consumo, BigDecimal generacion) {
        // Usar el mínimo entre consumo y generación
        BigDecimal energiaAutoconsumida = consumo.min(generacion);
        BigDecimal mesesAnual = new BigDecimal("12");
        BigDecimal ahorroAnual = energiaAutoconsumida.multiply(COSTO_KWH).multiply(mesesAnual);
        return ahorroAnual.setScale(2, RoundingMode.HALF_UP);
    }
    
    // CALCULAR VPN COMPLETO
    private BigDecimal calcularVPNCompleto(BigDecimal capex, BigDecimal opex, BigDecimal ahorroAnual) {
        BigDecimal vpn = capex.negate(); // Inversión inicial (negativa)
        
        for (int año = 1; año <= VIDA_UTIL_SISTEMA; año++) {
            BigDecimal flujoAnual = ahorroAnual.subtract(opex);
            BigDecimal factorDescuento = BigDecimal.ONE.add(TASA_DESCUENTO).pow(año);
            BigDecimal flujoDescontado = flujoAnual.divide(factorDescuento, 10, RoundingMode.HALF_UP);
            vpn = vpn.add(flujoDescontado);
        }
        
        return vpn.setScale(2, RoundingMode.HALF_UP);
    }
    
    // CALCULAR TIR COMPLETA (simplificada)
    private BigDecimal calcularTIRCompleto(BigDecimal capex, BigDecimal ahorroAnual, BigDecimal opex) {
        BigDecimal flujoAnualNeto = ahorroAnual.subtract(opex);
        BigDecimal tir = flujoAnualNeto.divide(capex, 10, RoundingMode.HALF_UP)
                                     .multiply(new BigDecimal("100"));
        return tir.setScale(2, RoundingMode.HALF_UP);
    }
    
    // CALCULAR PERIODO DE RETORNO
    private BigDecimal calcularPeriodoRetorno(BigDecimal capex, BigDecimal ahorroAnual, BigDecimal opex) {
        BigDecimal flujoAnualNeto = ahorroAnual.subtract(opex);
        if (flujoAnualNeto.compareTo(BigDecimal.ZERO) <= 0) {
            return new BigDecimal("999"); // No retorna
        }
        BigDecimal periodoRetorno = capex.divide(flujoAnualNeto, 2, RoundingMode.HALF_UP);
        return periodoRetorno;
    }
    
    // MÉTODO PARA REGISTRAR RESULTADOS FINANCIEROS
    private void registrarResultadosFinancieros(Integer idSistemaFV, Map<String, Object> resultados) {
        ResultadosFinancieros resultadosFin = new ResultadosFinancieros();
        resultadosFin.setIdSistemaFV(idSistemaFV);
        resultadosFin.setCapex((BigDecimal) resultados.get("capex"));
        resultadosFin.setOpex((BigDecimal) resultados.get("opex"));
        resultadosFin.setVpn((BigDecimal) resultados.get("vpn"));
        resultadosFin.setTir((BigDecimal) resultados.get("tir"));
        resultadosFin.setInversionInicial((BigDecimal) resultados.get("inversion"));
        
        entityManager.persist(resultadosFin);
    }
}