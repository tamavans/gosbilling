package es.gossan.gosbilling.llamadas.ra.dto;

import es.gossan.core.dto.BasicDTO;

public class CDRClaseRADTO extends BasicDTO {

    /**
    * 
    */
    private static final long serialVersionUID = -5754492360170297078L;
    private String clase;
    private Integer indPeriodo;

    public CDRClaseRADTO() {
    }

    public String getClase() {
        return clase;
    }

    public void setClase(String clase) {
        this.clase = clase;
    }

    public Integer getIndPeriodo() {
        return indPeriodo;
    }

    public void setIndPeriodo(Integer indPeriodo) {
        this.indPeriodo = indPeriodo;
    }

}
