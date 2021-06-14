package es.gossan.gosbilling.direccion.cc.dto;

import java.util.List;

import org.apache.commons.lang3.StringUtils;

import es.gossan.core.dto.BasicDTO;
import es.gossan.gosbilling.direccion.ge.dto.LocalidadGEDTO;

public class DireccionCCDTO extends BasicDTO {

    /**
     * 
     */
    private static final long serialVersionUID = 7465531874659741782L;

    // private Long codDireccion; id del super
    private TipoDireccionCCDTO tipoDireccion;
    private TipoCalleCCDTO tipoCalle;
    private String txtCalle;
    private LocalidadGEDTO localidad; // provincia y pais están contenidos en este objeto.
    private String codPostal;
    private String txtObservaciones;
    private String txtEscalera;
    private String txtPlanta;
    private String txtPuerta;
    private String txtNumero;
    private String txtBloque;
    private CallejeroCCDTO callejero; // sólo para el caso de catastro.
    // private String txtCoordenadas;
    private String txtCoordenadasX;
    private String txtCoordenadasY;
    private String txtFormatoCalle;
    private String txtLetra;

    /**
     * listado de tipos de dirección seleccionadas por el usuario en form de alta / modif.
     */
    private List<Long> idTiposDireccion;

    public DireccionCCDTO() {
        localidad = new LocalidadGEDTO();
        tipoCalle = new TipoCalleCCDTO();
        tipoDireccion = new TipoDireccionCCDTO();
        callejero = new CallejeroCCDTO();
    }

    public DireccionCCDTO(Long id) {
        setId(id);
    }

    public DireccionCCDTO setTipoDireccionObject(TipoDireccionCCDTO tipoDireccion) {
        this.tipoDireccion = tipoDireccion;
        return this;
    }

    // indica si la dirección es valida
    public boolean isValida() {
        return this.getLocalidad() != null && this.getLocalidad().getId() != null && !StringUtils.isBlank(this.getTxtCalle());
    }

    /**
     * @return the tipoDireccion
     */
    public TipoDireccionCCDTO getTipoDireccion() {
        return tipoDireccion;
    }

    /**
     * @param tipoDireccion
     *            the tipoDireccion to set
     */
    public void setTipoDireccion(TipoDireccionCCDTO tipoDireccion) {
        this.tipoDireccion = tipoDireccion;
    }

    /**
     * @return the tipoCalle
     */
    public TipoCalleCCDTO getTipoCalle() {
        return tipoCalle;
    }

    /**
     * @param tipoCalle
     *            the tipoCalle to set
     */
    public void setTipoCalle(TipoCalleCCDTO tipoCalle) {
        this.tipoCalle = tipoCalle;
    }

    /**
     * @return the txtCalle
     */
    public String getTxtCalle() {
        return txtCalle;
    }

    /**
     * @param txtCalle
     *            the txtCalle to set
     */
    public void setTxtCalle(String txtCalle) {
        this.txtCalle = txtCalle;
    }

    /**
     * @return the localidad
     */
    public LocalidadGEDTO getLocalidad() {
        return localidad;
    }

    /**
     * @param localidad
     *            the localidad to set
     */
    public void setLocalidad(LocalidadGEDTO localidad) {
        this.localidad = localidad;
    }

    /**
     * @return the codPostal
     */
    public String getCodPostal() {
        return codPostal;
    }

    /**
     * @param codPostal
     *            the codPostal to set
     */
    public void setCodPostal(String codPostal) {
        this.codPostal = codPostal;
    }

    /**
     * @return the txtObservaciones
     */
    public String getTxtObservaciones() {
        return txtObservaciones;
    }

    /**
     * @param txtObservaciones
     *            the txtObservaciones to set
     */
    public void setTxtObservaciones(String txtObservaciones) {
        this.txtObservaciones = txtObservaciones;
    }

    /**
     * @return the txtEscalera
     */
    public String getTxtEscalera() {
        return txtEscalera;
    }

    /**
     * @param txtEscalera
     *            the txtEscalera to set
     */
    public void setTxtEscalera(String txtEscalera) {
        this.txtEscalera = txtEscalera;
    }

    /**
     * @return the txtPlanta
     */
    public String getTxtPlanta() {
        return txtPlanta;
    }

    /**
     * @param txtPlanta
     *            the txtPlanta to set
     */
    public void setTxtPlanta(String txtPlanta) {
        this.txtPlanta = txtPlanta;
    }

    /**
     * @return the txtPuerta
     */
    public String getTxtPuerta() {
        return txtPuerta;
    }

    /**
     * @param txtPuerta
     *            the txtPuerta to set
     */
    public void setTxtPuerta(String txtPuerta) {
        this.txtPuerta = txtPuerta;
    }

    /**
     * @return the txtNumero
     */
    public String getTxtNumero() {
        return txtNumero;
    }

    /**
     * @param txtNumero
     *            the txtNumero to set
     */
    public void setTxtNumero(String txtNumero) {
        this.txtNumero = txtNumero;
    }

    /**
     * @return the txtBloque
     */
    public String getTxtBloque() {
        return txtBloque;
    }

    /**
     * @param txtBloque
     *            the txtBloque to set
     */
    public void setTxtBloque(String txtBloque) {
        this.txtBloque = txtBloque;
    }

    /**
     * @return the callejero
     */
    public CallejeroCCDTO getCallejero() {
        return callejero;
    }

    /**
     * @param callejero
     *            the callejero to set
     */
    public void setCallejero(CallejeroCCDTO callejero) {
        this.callejero = callejero;
    }

    /**
     * @return the idTiposDireccion
     */
    public List<Long> getIdTiposDireccion() {
        return idTiposDireccion;
    }

    /**
     * @param idTiposDireccion
     *            the idTiposDireccion to set
     */
    public void setIdTiposDireccion(List<Long> idTiposDireccion) {
        this.idTiposDireccion = idTiposDireccion;
    }

    /**
     * @return the txtFormatoCalle
     */
    public String getTxtFormatoCalle() {
        return txtFormatoCalle;
    }

    /**
     * @param txtFormatoCalle
     *            the txtFormatoCalle to set
     */
    public void setTxtFormatoCalle(String txtFormatoCalle) {
        this.txtFormatoCalle = txtFormatoCalle;
    }

    /**
     * @return the txtLetra
     */
    public String getTxtLetra() {
        return txtLetra;
    }

    /**
     * @param txtLetra
     *            the txtLetra to set
     */
    public void setTxtLetra(String txtLetra) {
        this.txtLetra = txtLetra;
    }

    public String getTxtCoordenadasX() {
        return txtCoordenadasX;
    }

    public void setTxtCoordenadasX(String txtCoordenadasX) {
        this.txtCoordenadasX = txtCoordenadasX;
    }

    public String getTxtCoordenadasY() {
        return txtCoordenadasY;
    }

    public void setTxtCoordenadasY(String txtCoordenadasY) {
        this.txtCoordenadasY = txtCoordenadasY;
    }

}