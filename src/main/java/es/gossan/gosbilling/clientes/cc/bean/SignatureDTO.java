package es.gossan.gosbilling.clientes.cc.bean;

import java.io.Serializable;

public class SignatureDTO implements Serializable {

    /**
     * 
     */
    private static final long serialVersionUID = 6608460549875577765L;
    private String base64;
    private String contentType;
    private String text;

    public SignatureDTO() {
    }

    public String getBase64() {
        return base64;
    }

    public void setBase64(String base64) {
        this.base64 = base64;
    }

    public String getText() {
        return text;
    }

    public void setText(String text) {
        this.text = text;
    }

    public String getContentType() {
        return contentType;
    }

    public void setContentType(String contentType) {
        this.contentType = contentType;
    }
}
