package es.gossan.excel.billing.request;

import java.util.Date;
import java.util.List;

import es.gossan.excel.RequestExcel;
import es.gossan.gosbilling.tarificacion.ra.dto.AsigImportesRADTO;

public class RequestPlanTarifario extends RequestExcel {

    private List<PlanTarifExcel> list = null;

    public RequestPlanTarifario() {
    }

    /**
     * @return the list
     */
    public List<PlanTarifExcel> getList() {
        return list;
    }

    /**
     * @param list
     *            the list to set
     */
    public void setList(List<PlanTarifExcel> list) {
        this.list = list;
    }

    public PlanTarifExcel crearItem(String codigo, AsigImportesRADTO item, Date vigencia) {
        PlanTarifExcel exceldata = new PlanTarifExcel();
        exceldata.setCodigo(codigo);
        exceldata.setCodTipLlamada(item.getTipollamada().getId());
        exceldata.setCodTarifa(item.getTarifa().getCodTarifa());
        exceldata.setCodFranjaAsociada(item.getFranHorariaAsociada().getId());
        exceldata.setNombreFranjaAsociada(item.getFranHorariaAsociada().getName());
        exceldata.setVigencia(vigencia);
        exceldata.setImpFraccion(item.getImpFraccion());
        exceldata.setPorcentVenta(item.getNumPorcentVenta());
        exceldata.setCodVigencia(item.getCodVigencia());
        exceldata.setCodTipoImporte(item.getCodTipImporte());
        return exceldata;
    }

    public class PlanTarifExcel {

        private String codigo;
        private Long codTipLlamada;
        private String codTarifa;
        private Long codFranjaAsociada;
        private String nombreFranjaAsociada;
        private Date vigencia;
        private Double impFraccion;
        private Double porcentVenta;
        private Integer codVigencia;
        private Long codTipoImporte;

        /**
         * @return the codigo
         */
        public String getCodigo() {
            return codigo;
        }

        /**
         * @param codigo
         *            the codigo to set
         */
        public void setCodigo(String codigo) {
            this.codigo = codigo;
        }

        /**
         * @return the codTipLlamada
         */
        public Long getCodTipLlamada() {
            return codTipLlamada;
        }

        /**
         * @param codTipLlamada
         *            the codTipLlamada to set
         */
        public void setCodTipLlamada(Long codTipLlamada) {
            this.codTipLlamada = codTipLlamada;
        }

        /**
         * @return the codTarifa
         */
        public String getCodTarifa() {
            return codTarifa;
        }

        /**
         * @param codTarifa
         *            the codTarifa to set
         */
        public void setCodTarifa(String codTarifa) {
            this.codTarifa = codTarifa;
        }

        /**
         * @return the codFranjaAsociada
         */
        public Long getCodFranjaAsociada() {
            return codFranjaAsociada;
        }

        /**
         * @param codFranjaAsociada
         *            the codFranjaAsociada to set
         */
        public void setCodFranjaAsociada(Long codFranjaAsociada) {
            this.codFranjaAsociada = codFranjaAsociada;
        }

        /**
         * @return the nombreFranjaAsociada
         */
        public String getNombreFranjaAsociada() {
            return nombreFranjaAsociada;
        }

        /**
         * @param nombreFranjaAsociada
         *            the nombreFranjaAsociada to set
         */
        public void setNombreFranjaAsociada(String nombreFranjaAsociada) {
            this.nombreFranjaAsociada = nombreFranjaAsociada;
        }

        /**
         * @return the vigencia
         */
        public Date getVigencia() {
            return vigencia;
        }

        /**
         * @param vigencia
         *            the vigencia to set
         */
        public void setVigencia(Date vigencia) {
            this.vigencia = vigencia;
        }

        /**
         * @return the impFraccion
         */
        public Double getImpFraccion() {
            return impFraccion;
        }

        /**
         * @param impFraccion
         *            the impFraccion to set
         */
        public void setImpFraccion(Double impFraccion) {
            this.impFraccion = impFraccion;
        }

        /**
         * @return the porcentVenta
         */
        public Double getPorcentVenta() {
            return porcentVenta;
        }

        /**
         * @param porcentVenta
         *            the porcentVenta to set
         */
        public void setPorcentVenta(Double porcentVenta) {
            this.porcentVenta = porcentVenta;
        }

        /**
         * @return the codVigencia
         */
        public Integer getCodVigencia() {
            return codVigencia;
        }

        /**
         * @param codVigencia
         *            the codVigencia to set
         */
        public void setCodVigencia(Integer codVigencia) {
            this.codVigencia = codVigencia;
        }

        /**
         * @return the codTipoImporte
         */
        public Long getCodTipoImporte() {
            return codTipoImporte;
        }

        /**
         * @param codTipoImporte
         *            the codTipoImporte to set
         */
        public void setCodTipoImporte(Long codTipoImporte) {
            this.codTipoImporte = codTipoImporte;
        }

    }
}
