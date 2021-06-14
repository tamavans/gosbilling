package es.gossan.gosbilling.pda.sp.dto;

import java.util.Date;

import es.gossan.core.dto.BasicDTO;
import es.gossan.gosbilling.param.sp.dto.AsignacionesSPDTO;

public class GeoPositionPDASPDTO extends BasicDTO {

    /**
     * serial uid
     */
    private static final long serialVersionUID = 8341457344970035854L;

    private Date fecFecha;
    private Long codTecnico;
    private Double numLatitud;
    private Double numLongitud;

    private AsignacionesSPDTO tecnico;

    public GeoPositionPDASPDTO(Date fecha, Long tecnico) {
        fecFecha = fecha;
        codTecnico = tecnico;
    }

    public GeoPositionPDASPDTO(Date fecha) {
        this(fecha, null);
    }

    public GeoPositionPDASPDTO(Long tecnico) {
        this(null, tecnico);
    }

    public GeoPositionPDASPDTO() {
        this(null, null);
    }

    /**
     * @return the fecFecha
     */
    public Date getFecFecha() {
        return fecFecha;
    }

    /**
     * @param fecFecha
     *            the fecFecha to set
     */
    public void setFecFecha(Date fecFecha) {
        this.fecFecha = fecFecha;
    }

    /**
     * @return the codTecnico
     */
    public Long getCodTecnico() {
        return codTecnico;
    }

    /**
     * @param codTecnico
     *            the codTecnico to set
     */
    public void setCodTecnico(Long codTecnico) {
        this.codTecnico = codTecnico;
    }

    /**
     * @return the numLatitud
     */
    public Double getNumLatitud() {
        return numLatitud;
    }

    /**
     * @param numLatitud
     *            the numLatitud to set
     */
    public void setNumLatitud(Double numLatitud) {
        this.numLatitud = numLatitud;
    }

    /**
     * @return the numLongitud
     */
    public Double getNumLongitud() {
        return numLongitud;
    }

    /**
     * @param numLongitud
     *            the numLongitud to set
     */
    public void setNumLongitud(Double numLongitud) {
        this.numLongitud = numLongitud;
    }

    /**
     * @return the tecnico
     */
    public final AsignacionesSPDTO getTecnico() {
        return tecnico;
    }

    /**
     * @param tecnico
     *            the tecnico to set
     */
    public final void setTecnico(AsignacionesSPDTO tecnico) {
        this.tecnico = tecnico;
    }

}