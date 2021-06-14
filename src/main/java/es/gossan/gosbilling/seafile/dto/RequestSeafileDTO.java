package es.gossan.gosbilling.seafile.dto;

public class RequestSeafileDTO {

    private String tokenId = null;
    private String urlBase = null;
    private SeafileDTO dto = null;

    public RequestSeafileDTO() {
    }

    public String getTokenId() {
        return tokenId;
    }

    public void setTokenId(String tokenId) {
        this.tokenId = tokenId;
    }

    public String getUrlBase() {
        return urlBase;
    }

    public void setUrlBase(String urlBase) {
        this.urlBase = urlBase;
    }

    public SeafileDTO getDto() {
        return dto;
    }

    public void setDto(SeafileDTO dto) {
        this.dto = dto;
    }

}
