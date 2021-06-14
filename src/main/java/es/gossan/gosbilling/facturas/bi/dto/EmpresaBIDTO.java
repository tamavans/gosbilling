package es.gossan.gosbilling.facturas.bi.dto;

import es.gossan.core.dto.BasicDTO;

public class EmpresaBIDTO extends BasicDTO {

    /**
     * 
     */
    private static final long serialVersionUID = 2003701387564340291L;

    // COD_EMPRESA NUMBER(10,0) --> id
    // TXT_RAZON_SOCIAL VARCHAR2(200 BYTE) --> name

    // TXT_CIF VARCHAR2(20 BYTE)
    private String cif;

    // TXT_DOMICILIO VARCHAR2(500 BYTE)
    private String domicilio;

    // TXT_EMAIL VARCHAR2(200 BYTE)
    private String mail;

    // TXT_FAX VARCHAR2(20 BYTE)
    private String fax;

    // TXT_PERSONA_CONTACTO VARCHAR2(20 BYTE)
    private String personaContacto;

    // TXT_TELEF VARCHAR2(20 BYTE)
    private String telefono;

    // TXT_WEB VARCHAR2(200 BYTE)
    private String web;

    private Long numSerie;

    private String txtXmlConfigMail;

    public Long getNumSerie() {
        return numSerie;
    }

    public void setNumSerie(Long numSerie) {
        this.numSerie = numSerie;
    }

    public String getCif() {
        return cif;
    }

    public void setCif(String cif) {
        this.cif = cif;
    }

    public String getDomicilio() {
        return domicilio;
    }

    public void setDomicilio(String domicilio) {
        this.domicilio = domicilio;
    }

    public String getMail() {
        return mail;
    }

    public void setMail(String mail) {
        this.mail = mail;
    }

    public String getFax() {
        return fax;
    }

    public void setFax(String fax) {
        this.fax = fax;
    }

    public String getPersonaContacto() {
        return personaContacto;
    }

    public void setPersonaContacto(String personaContacto) {
        this.personaContacto = personaContacto;
    }

    public String getTelefono() {
        return telefono;
    }

    public void setTelefono(String telefono) {
        this.telefono = telefono;
    }

    public String getWeb() {
        return web;
    }

    public void setWeb(String web) {
        this.web = web;
    }

    public String getTxtXmlConfigMail() {
        return txtXmlConfigMail;
    }

    public void setTxtXmlConfigMail(String txtXmlConfigMail) {
        this.txtXmlConfigMail = txtXmlConfigMail;
    }

}
