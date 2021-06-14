package es.gossan.excel.billing.request;

import java.util.List;

import es.gossan.excel.RequestExcel;
import es.gossan.gosbilling.llamadas.ra.dto.AcumuladoRADTO;
import es.gossan.gosbilling.llamadas.ra.dto.BolsasMinutosRADTO;
import es.gossan.gosbilling.llamadas.ra.dto.LlamadaRADTO;

public class RequestConsultaLlamadas extends RequestExcel {

    // datos
    private List<AcumuladoRADTO> acumulados;
    private List<LlamadaRADTO> llamadas;
    private List<BolsasMinutosRADTO> bolsas;

    public RequestConsultaLlamadas() {
    }

    public List<AcumuladoRADTO> getAcumulados() {
        return acumulados;
    }

    public void setAcumulados(List<AcumuladoRADTO> acumulados) {
        this.acumulados = acumulados;
    }

    public List<LlamadaRADTO> getLlamadas() {
        return llamadas;
    }

    public void setLlamadas(List<LlamadaRADTO> llamadas) {
        this.llamadas = llamadas;
    }

    public List<BolsasMinutosRADTO> getBolsas() {
        return bolsas;
    }

    public void setBolsas(List<BolsasMinutosRADTO> bolsas) {
        this.bolsas = bolsas;
    }

}
