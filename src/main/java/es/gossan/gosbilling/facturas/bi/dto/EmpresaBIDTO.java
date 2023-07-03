package es.gossan.gosbilling.facturas.bi.dto;

import es.gossan.core.dto.BasicDTO;

public class EmpresaBIDTO extends BasicDTO {

    private static final long serialVersionUID = 2003701387564340291L;

    // COD_EMPRESA NUMBER(10,0) --> id
    // TXT_RAZON_SOCIAL VARCHAR2(200 BYTE) --> name

    // TXT_CIF VARCHAR2(20 BYTE)
    private String cif;

    // TXT_DOMICILIO VARCHAR2(500 BYTE)
    private String domicilio;

    // TXT_WEB VARCHAR2(200 BYTE)
    private String web;

    // TXT_EMAIL VARCHAR2(200 BYTE)
    private String mail;

    // TXT_TELEF VARCHAR2(20 BYTE)
    private String telefono;

    // TXT_FAX VARCHAR2(20 BYTE)
    private String fax;

    // TXT_PERSONA_CONTACTO VARCHAR2(20 BYTE)
    private String personaContacto;

    // LOGO VARCHAR2 (200 BYTE)
    private String logo;

    // TXT_TIPO_RESIDENCIA VARCHAR2 (1 Byte)
    private TipoResidenciaEnum tipoResidencia;

    // TXT_NOMBRE_CORPORATIVO VARCHAR2 (200 Byte)
    private String nombreCorporativo;

    // TXT_CALLE VARCHAR2 (200 BYTE)
    private String calle;

    // TXT_CODIGO_POSTAL VARCHAR2 (10 BYTE)
    private String codigoPostal;

    // TXT_PROVINCIA VARCHAR2 (20 BYTE)
    private String provincia;

    // TXT_LOCALIDAD VARCHAR2 (20 BYTE)
    private String localidad;

    // TXT_PAIS VARCHAR2 (20 BYTE)
    private String pais;

    // TXT_TIPO_PERSONA VARCHAR2 (20 BYTE) VALUES IN TipoPersonaEnum
    private TipoPersonaEnum tipoPersona;

    // TXT_XML_CONFIG_MAIL VARCHAR2 (500 BYTE)
    private String txtXmlConfigMail;

    // JOIN TABLA NUM_SERIE
    private Long numSerie;

    public EmpresaBIDTO() {
    }

    public EmpresaBIDTO(Long id) {
        this();
        this.setId(id);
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

    public String getWeb() {
        return web;
    }

    public void setWeb(String web) {
        this.web = web;
    }

    public String getMail() {
        return mail;
    }

    public void setMail(String mail) {
        this.mail = mail;
    }

    public String getTelefono() {
        return telefono;
    }

    public void setTelefono(String telefono) {
        this.telefono = telefono;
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

    public String getLogo() {
        return logo;
    }

    public void setLogo(String logo) {
        this.logo = logo;
    }

    public Long getNumSerie() {
        return numSerie;
    }

    public void setNumSerie(Long numSerie) {
        this.numSerie = numSerie;
    }

    public String getTxtTipoResidencia() {
        return (tipoResidencia != null) ? tipoResidencia.getValue() : null;
    }

    public void setTxtTipoResidencia(String tipoResidencia) {
        this.tipoResidencia = TipoResidenciaEnum.fromValue(tipoResidencia);
    }

    public TipoResidenciaEnum getTipoResidencia() {
        return tipoResidencia;
    }

    public void setTipoResidencia(TipoResidenciaEnum tipoResidencia) {
        this.tipoResidencia = tipoResidencia;
    }

    public String getNombreCorporativo() {
        return nombreCorporativo;
    }

    public void setNombreCorporativo(String nombreCorporativo) {
        this.nombreCorporativo = nombreCorporativo;
    }

    public String getCalle() {
        return calle;
    }

    public void setCalle(String calle) {
        this.calle = calle;
    }

    public String getCodigoPostal() {
        return codigoPostal;
    }

    public void setCodigoPostal(String codigoPostal) {
        this.codigoPostal = codigoPostal;
    }

    public String getProvincia() {
        return provincia;
    }

    public void setProvincia(String provincia) {
        this.provincia = provincia;
    }

    public String getLocalidad() {
        return localidad;
    }

    public void setLocalidad(String localidad) {
        this.localidad = localidad;
    }

    public String getPais() {
        return pais;
    }

    public void setPais(String pais) {
        this.pais = pais;
    }

    public String getTxtTipoPersona() {
        return (tipoPersona != null) ? tipoPersona.getValue() : null;
    }

    public void setTxtTipoPersona(String txtTipoPersona) {
        this.tipoPersona = TipoPersonaEnum.fromValue(txtTipoPersona);
    }

    public TipoPersonaEnum getTipoPersona() {
        return tipoPersona;
    }

    public void setTipoPersona(TipoPersonaEnum tipoPersona) {
        this.tipoPersona = tipoPersona;
    }

    public String getTxtXmlConfigMail() {
        return txtXmlConfigMail;
    }

    public void setTxtXmlConfigMail(String txtXmlConfigMail) {
        this.txtXmlConfigMail = txtXmlConfigMail;
    }
}
