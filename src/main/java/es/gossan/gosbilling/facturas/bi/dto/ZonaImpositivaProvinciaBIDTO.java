package es.gossan.gosbilling.facturas.bi.dto;

import java.util.Date;

import es.gossan.core.dto.BasicDTO;

public class ZonaImpositivaProvinciaBIDTO extends BasicDTO {

    /**
     * 
     */
    private static final long serialVersionUID = -8454354328080210531L;

    private Long codProvincia;
    private Long codSec;
    private Date fecDesde;
    private Date fecHasta;
    private Long codZonaImpositiva;

    public ZonaImpositivaProvinciaBIDTO() {
        super();
        this.setId(0l);
    }

    public final Long getCodProvincia() {
        return codProvincia;
    }

    public final Long getCodSec() {
        return codSec;
    }

    public final Date getFecDesde() {
        return fecDesde;
    }

    public final Date getFecHasta() {
        return fecHasta;
    }

    public final Long getCodZonaImpositiva() {
        return codZonaImpositiva;
    }

    public final void setCodProvincia(Long codProvincia) {
        this.codProvincia = codProvincia;
    }

    public final void setCodSec(Long codSec) {
        this.codSec = codSec;
    }

    public final void setFecDesde(Date fecDesde) {
        this.fecDesde = fecDesde;
    }

    public final void setFecHasta(Date fecHasta) {
        this.fecHasta = fecHasta;
    }

    public final void setCodZonaImpositiva(Long codZonaImpositiva) {
        this.codZonaImpositiva = codZonaImpositiva;
    }
}