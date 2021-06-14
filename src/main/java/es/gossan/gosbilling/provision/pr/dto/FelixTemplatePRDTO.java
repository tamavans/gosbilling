package es.gossan.gosbilling.provision.pr.dto;

import es.gossan.core.dto.BasicDTO;

public class FelixTemplatePRDTO extends BasicDTO {

    /**
     * serial uid
     */
    private static final long serialVersionUID = 474434841323579583L;

    // id -->basic.id
    private String felixName;
    private String gossanName;

    public FelixTemplatePRDTO() {
        this(null, null);
    }

    public FelixTemplatePRDTO(Long id, String felixName) {
        setId(id);
        this.felixName = felixName;
    }

    public String getFelixName() {
        return felixName;
    }

    public void setFelixName(String felixName) {
        this.felixName = felixName;
    }

    public String getGossanName() {
        return gossanName;
    }

    public void setGossanName(String gossanName) {
        this.gossanName = gossanName;
    }

}
