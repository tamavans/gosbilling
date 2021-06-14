package es.gossan.gosbilling.direccion.cc.bean;

import es.gossan.core.bean.BasicBean;

public class DireccionGranollersDTO extends BasicBean {

    /**
     * serial uid
     */
    private static final long serialVersionUID = 7545664421503359559L;

    private String pais;
    private String provincia;
    private String localidad;
    private String tipoCalle;
    private String calle;
    private String codigoPostal;
    private String numero;
    private String escalera;
    private String planta;
    private String puerta;

    @Override
    public void init() {
    }

    /**
     * @return the pais
     */
    public final String getPais() {
        return pais;
    }

    /**
     * @param pais
     *            the pais to set
     */
    public final DireccionGranollersDTO setPais(String pais) {
        this.pais = pais;
        return this;
    }

    /**
     * @return the provincia
     */
    public final String getProvincia() {
        return provincia;
    }

    /**
     * @param provincia
     *            the provincia to set
     */
    public final DireccionGranollersDTO setProvincia(String provincia) {
        this.provincia = provincia;
        return this;
    }

    /**
     * @return the localidad
     */
    public final String getLocalidad() {
        return localidad;
    }

    /**
     * @param localidad
     *            the localidad to set
     */
    public final DireccionGranollersDTO setLocalidad(String localidad) {
        this.localidad = localidad;
        return this;
    }

    /**
     * @return the tipoCalle
     */
    public final String getTipoCalle() {
        return tipoCalle;
    }

    /**
     * @param tipoCalle
     *            the tipoCalle to set
     */
    public final DireccionGranollersDTO setTipoCalle(String tipoCalle) {
        this.tipoCalle = tipoCalle;
        return this;
    }

    /**
     * @return the calle
     */
    public final String getCalle() {
        return calle;
    }

    /**
     * @param calle
     *            the calle to set
     */
    public final DireccionGranollersDTO setCalle(String calle) {
        this.calle = calle;
        return this;
    }

    /**
     * @return the codigoPostal
     */
    public final String getCodigoPostal() {
        return codigoPostal;
    }

    /**
     * @param codigoPostal
     *            the codigoPostal to set
     */
    public final DireccionGranollersDTO setCodigoPostal(String codigoPostal) {
        this.codigoPostal = codigoPostal;
        return this;
    }

    public final String getNumero() {
        return numero;
    }

    public final String getEscalera() {
        return escalera;
    }

    public final String getPlanta() {
        return planta;
    }

    public final String getPuerta() {
        return puerta;
    }

    public final DireccionGranollersDTO setNumero(String numero) {
        this.numero = numero;
        return this;
    }

    public final DireccionGranollersDTO setEscalera(String escalera) {
        this.escalera = escalera;
        return this;
    }

    public final DireccionGranollersDTO setPlanta(String planta) {
        this.planta = planta;
        return this;
    }

    public final DireccionGranollersDTO setPuerta(String puerta) {
        this.puerta = puerta;
        return this;
    }

}
