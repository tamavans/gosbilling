package es.gossan.gosbilling.abonado.cc.dto;

import es.gossan.core.dto.BasicDTO;

public class AbonadoGolixCCDTO extends BasicDTO {

    /**
     * 
     */
    private static final long serialVersionUID = -8641948497242969680L;

    private AbonadosCCDTO abonado;
    private String serialNumber;
    private String idHogar;
    private Integer processStatus;
    private String processStatusDetail;
    private Integer provide;

    public AbonadosCCDTO getAbonado() {
        return abonado;
    }

    public void setAbonado(AbonadosCCDTO abonado) {
        this.abonado = abonado;
    }

    public String getSerialNumber() {
        return serialNumber;
    }

    public void setSerialNumber(String serialNumber) {
        this.serialNumber = serialNumber;
    }

    public String getIdHogar() {
        return idHogar;
    }

    public void setIdHogar(String idHogar) {
        this.idHogar = idHogar;
    }

    public Integer getProcessStatus() {
        return processStatus;
    }

    public void setProcessStatus(Integer processStatus) {
        this.processStatus = processStatus;
    }

    public String getProcessStatusDetail() {
        return processStatusDetail;
    }

    public void setProcessStatusDetail(String processStatusDetail) {
        this.processStatusDetail = processStatusDetail;
    }

    public Integer getProvide() {
        return provide;
    }

    public void setProvide(Integer provide) {
        this.provide = provide;
    }

    public boolean getBprovide() {
        return provide != null && provide == 1;
    }

    public void setBprovide(boolean bprovide) {
        this.provide = bprovide ? 1 : 0;
    }

    public boolean isBprovide() {
        return provide != null && provide == 1;
    }
}
