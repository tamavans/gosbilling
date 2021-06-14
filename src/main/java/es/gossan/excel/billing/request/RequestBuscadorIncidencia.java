package es.gossan.excel.billing.request;

import java.util.List;

import es.gossan.excel.RequestExcel;
import es.gossan.gosbilling.incidencias.sp.dto.IncidenciasPasosSPDTO;

public class RequestBuscadorIncidencia extends RequestExcel {

    private List<IncidenciasPasosSPDTO> list = null;

    /**
     * @return the list
     */
    public List<IncidenciasPasosSPDTO> getList() {
        return list;
    }

    /**
     * @param list
     *            the list to set
     */
    public void setList(List<IncidenciasPasosSPDTO> list) {
        this.list = list;
    }

}
