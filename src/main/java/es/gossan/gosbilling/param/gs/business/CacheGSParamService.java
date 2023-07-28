
package es.gossan.gosbilling.param.gs.business;

import java.io.Serializable;
import java.util.Date;
import java.util.Optional;

import es.gossan.gosbilling.param.gs.dto.ParamGSDTO;

public interface CacheGSParamService extends Serializable {

    public static class Filters {
        private Long codNumSerie; // Código de serie
        private Long indTipoDocumento; // Indicador de tipo de documento en factura
        private Date fecha;
        private Long codCatCliente; // Código categoría de cliente

        public Long getCodNumSerie() {
            return codNumSerie;
        }

        public void setCodNumSerie(Long codNumSerie) {
            this.codNumSerie = codNumSerie;
        }

        public Long getIndTipoDocumento() {
            return indTipoDocumento;
        }

        public void setIndTipoDocumento(Long indTipoDocumento) {
            this.indTipoDocumento = indTipoDocumento;
        }

        public Date getFecha() {
            return fecha;
        }

        public void setFecha(Date fecha) {
            this.fecha = fecha;
        }

        public Long getCodCatCliente() {
            return codCatCliente;
        }

        public void setCodCatCliente(Long codCatCliente) {
            this.codCatCliente = codCatCliente;
        }
    }

    Optional<ParamGSDTO> getParam(String paramId);

    void setParam(ParamGSDTO value);

    Optional<ParamGSDTO> getParam(String paramId, Filters filters);
}
