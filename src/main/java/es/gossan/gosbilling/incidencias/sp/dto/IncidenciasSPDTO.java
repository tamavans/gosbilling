package es.gossan.gosbilling.incidencias.sp.dto;

import es.gossan.core.dto.BasicDTO;
import es.gossan.gosbilling.abonado.cc.dto.AbonadosCCDTO;
import es.gossan.gosbilling.clientes.cc.dto.ClienteCCDTO;

/**
 * 
 * @author jmsanchezmartagon
 * 
 */
public class IncidenciasSPDTO extends BasicDTO {

    /**
     * serial uid
     */
    private static final long serialVersionUID = -6192408532625921655L;

    // private Long codIncidencia; --> id
    private Integer indBloqueo;
    private Integer indVisibleCliente;
    private Long numFactinterno;
    private String numFactura;

    private ClienteCCDTO cliente;
    private AbonadosCCDTO abonado;
    private Long codPlantilla;

    public IncidenciasSPDTO() {
    }

    public IncidenciasSPDTO(Long id) {
        this.setId(id);
    }

    /**
     * @return the indBloqueo
     */
    public Integer getIndBloqueo() {
        return indBloqueo;
    }

    /**
     * @param indBloqueo
     *            the indBloqueo to set
     */
    public void setIndBloqueo(Integer indBloqueo) {
        this.indBloqueo = indBloqueo;
    }

    /**
     * @return the indVisibleCliente
     */
    public Integer getIndVisibleCliente() {
        return indVisibleCliente;
    }

    /**
     * @param indVisibleCliente
     *            the indVisibleCliente to set
     */
    public void setIndVisibleCliente(Integer indVisibleCliente) {
        this.indVisibleCliente = indVisibleCliente;
    }

    /**
     * @return the numFactinterno
     */
    public Long getNumFactinterno() {
        return numFactinterno;
    }

    /**
     * @param numFactinterno
     *            the numFactinterno to set
     */
    public void setNumFactinterno(Long numFactinterno) {
        this.numFactinterno = numFactinterno;
    }

    /**
     * @return the cliente
     */
    public ClienteCCDTO getCliente() {
        return cliente;
    }

    /**
     * @param cliente
     *            the cliente to set
     */
    public void setCliente(ClienteCCDTO cliente) {
        this.cliente = cliente;
    }

    /**
     * @return the abonado
     */
    public AbonadosCCDTO getAbonado() {
        return abonado;
    }

    /**
     * @param abonado
     *            the abonado to set
     */
    public void setAbonado(AbonadosCCDTO abonado) {
        this.abonado = abonado;
    }

    /**
     * @return the codPlantilla
     */
    public final Long getCodPlantilla() {
        return codPlantilla;
    }

    /**
     * @param codPlantilla
     *            the codPlantilla to set
     */
    public final void setCodPlantilla(Long codPlantilla) {
        this.codPlantilla = codPlantilla;
    }

    public String getNumFactura() {
        return numFactura;
    }

    public void setNumFactura(String numFactura) {
        this.numFactura = numFactura;
    }

}