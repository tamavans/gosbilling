package es.gossan.gosbilling.ge.dto;

import java.util.Date;

import es.gossan.core.dto.BasicDTO;

public class OperacionesLogGEDTO extends BasicDTO {

    /**
     * serial uid
     */
    private static final long serialVersionUID = 1320640643905593069L;

    // name -- super
    private Date fecEjecucion;
    private Long numOP;

    public OperacionesLogGEDTO() {
    }

    /**
     * @return the fecEjecucion
     */
    public Date getFecEjecucion() {
        return fecEjecucion;
    }

    /**
     * @param fecEjecucion
     *            the fecEjecucion to set
     */
    public void setFecEjecucion(Date fecEjecucion) {
        this.fecEjecucion = fecEjecucion;
    }

    /**
     * @return the numOP
     */
    public Long getNumOP() {
        return numOP;
    }

    /**
     * @param numOP
     *            the numOP to set
     */
    public void setNumOP(Long numOP) {
        this.numOP = numOP;
    }

}