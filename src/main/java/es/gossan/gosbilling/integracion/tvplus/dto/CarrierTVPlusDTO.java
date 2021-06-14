package es.gossan.gosbilling.integracion.tvplus.dto;

/*
 * "carrier": {
    "id": "5a14b01d455a5953cb882987",
    "code": "emagina",
    "name": "Emagina",
    "logo": "http://media.tvup.cloud/carriers/5a14b01d455a5953cb882987logo.png",
    "logoGris": "http://media.tvup.cloud/carriers/5a14b01d455a5953cb882987logoGris.png",
    "logoBlanco": "http://media.tvup.cloud/carriers/5a14b01d455a5953cb882987logoBlanco.png"
  }
 */
public class CarrierTVPlusDTO {
    private String id;
    private String code;
    private String name;

    public CarrierTVPlusDTO() {
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getCode() {
        return code;
    }

    public void setCode(String code) {
        this.code = code;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

}
