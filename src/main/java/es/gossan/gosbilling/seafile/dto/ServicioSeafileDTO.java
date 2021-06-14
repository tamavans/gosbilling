package es.gossan.gosbilling.seafile.dto;

import es.gossan.core.dto.BasicDTO;

public class ServicioSeafileDTO extends BasicDTO {

    /**
     * serial uid
     */
    private static final long serialVersionUID = 3125555252723722263L;

    // id --> cod servicio
    // name --> seafileName
    private String storage;

    public ServicioSeafileDTO() {
    }

    public String getStorage() {
        return storage;
    }

    public void setStorage(String storage) {
        this.storage = storage;
    }

}
