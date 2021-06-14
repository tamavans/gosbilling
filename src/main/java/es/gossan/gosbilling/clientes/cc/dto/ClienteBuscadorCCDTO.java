package es.gossan.gosbilling.clientes.cc.dto;

import java.text.SimpleDateFormat;

import javax.faces.context.FacesContext;

import es.gossan.core.dto.BasicDTO;
import es.gossan.gosbilling.direccion.cc.constantes.TipoDireccionEnum;
import es.gossan.gosbilling.direccion.cc.converter.DireccionCCConverter;

public class ClienteBuscadorCCDTO extends BasicDTO {

    /**
     * 
     */
    private static final long serialVersionUID = -9214623043404664297L;

    /** CLIENTE --> id **/
    /** NOMBRE --> name **/
    private String primerApellido;
    private String segundoApellido;
    private String direccion;
    private String fecAlta;
    private String fecBaja;
    private Integer facturable;
    private String tipoImpresion;
    private String diasVencimiento;
    private String formaPago;
    private String ccc;
    private String dni;
    private String catCliente;
    private String telefono1;
    private String telefono2;
    private String grupo;// será una columna cuyo nombre dependerá del cliente --> grupo de llamada, etc ...
    private String fax;
    private String mail;
    private String observaciones;
    private String obsFactura;
    private String usuario;
    private String passwd;
    private String localidad;

    public ClienteBuscadorCCDTO() {
    }

    public static final ClienteBuscadorCCDTO clienteCC2ClienteBuscador(ClienteCCDTO cliente) {
        ClienteBuscadorCCDTO dto = new ClienteBuscadorCCDTO();
        DireccionCCConverter dconv = new DireccionCCConverter(true);

        SimpleDateFormat sdf = new SimpleDateFormat("yyyy/MM/dd"); //new SimpleDateFormat("dd/MM/yyyy");

        if (cliente != null) {
            dto.setId(cliente.getId());
            dto.setName(cliente.getTxtNombre());
            dto.primerApellido = cliente.getTxtApellido();
            dto.segundoApellido = cliente.getTxtLastApellido();

            if (cliente.getDirecciones() != null && !cliente.getDirecciones().isEmpty()) {
                for (DireccionClienteCCDTO item : cliente.getDirecciones()) {
                    if (item.getDireccion() != null
                            && (item.getDireccion().getTipoDireccion().getId().longValue() == TipoDireccionEnum.FACTURACION.getValor() || item
                                    .getDireccion().getTipoDireccion().getId().longValue() == TipoDireccionEnum.INSTALACION.getValor())) {
                        dto.direccion = dconv.getAsString(FacesContext.getCurrentInstance(), null, item.getDireccion());
                    }
                }
            }

            if (cliente.getFecAlta() != null) {
                dto.fecAlta = sdf.format(cliente.getFecAlta());
            }
            if (cliente.getFecBaja() != null) {
                dto.fecBaja = sdf.format(cliente.getFecBaja());
            }
            dto.facturable = cliente.getIndFacturable();
            if (cliente.getTipoImpresion() != null) {
                dto.tipoImpresion = cliente.getTipoImpresion().getName();
            }

            dto.diasVencimiento = cliente.getNumDiasvenc();

            if (cliente.getFormapago() != null) {
                dto.formaPago = cliente.getFormapago().getName();
            }
            dto.ccc = cliente.getTxtNumformatopago();
            dto.dni = cliente.getTxtIndfiscal();

            if (cliente.getCatCliente() != null) {
                dto.catCliente = cliente.getCatCliente().getName();
            }
            dto.telefono1 = cliente.getTxtNumtelf1();
            dto.telefono2 = cliente.getTxtNumtelf2();
            if (cliente.getGrpImpresion() != null) {
                dto.grupo = cliente.getGrpImpresion().getName();
            }
            dto.fax = cliente.getTxtNumfax();
            dto.mail = cliente.getTxtEmail();
            dto.observaciones = cliente.getTxtObservaciones();
            dto.obsFactura = cliente.getTxtObsFactura();
            dto.usuario = cliente.getTxtUsuarioWeb();
            dto.passwd = cliente.getTxtPasswordWeb();
            dto.localidad = cliente.getLocalidad();
        }

        return dto;
    }

    /**
     * @return the primerApellido
     */
    public String getPrimerApellido() {
        return primerApellido;
    }

    /**
     * @param primerApellido
     *            the primerApellido to set
     */
    public void setPrimerApellido(String primerApellido) {
        this.primerApellido = primerApellido;
    }

    /**
     * @return the segundoApellido
     */
    public String getSegundoApellido() {
        return segundoApellido;
    }

    /**
     * @param segundoApellido
     *            the segundoApellido to set
     */
    public void setSegundoApellido(String segundoApellido) {
        this.segundoApellido = segundoApellido;
    }

    /**
     * @return the direccion
     */
    public String getDireccion() {
        return direccion;
    }

    /**
     * @param direccion
     *            the direccion to set
     */
    public void setDireccion(String direccion) {
        this.direccion = direccion;
    }

    /**
     * @return the fecAlta
     */
    public String getFecAlta() {
        return fecAlta;
    }

    /**
     * @param fecAlta
     *            the fecAlta to set
     */
    public void setFecAlta(String fecAlta) {
        this.fecAlta = fecAlta;
    }

    /**
     * @return the fecBaja
     */
    public String getFecBaja() {
        return fecBaja;
    }

    /**
     * @param fecBaja
     *            the fecBaja to set
     */
    public void setFecBaja(String fecBaja) {
        this.fecBaja = fecBaja;
    }

    /**
     * @return the facturable
     */
    public Integer getFacturable() {
        return facturable;
    }

    /**
     * @param facturable
     *            the facturable to set
     */
    public void setFacturable(Integer facturable) {
        this.facturable = facturable;
    }

    /**
     * @return the tipoImpresion
     */
    public String getTipoImpresion() {
        return tipoImpresion;
    }

    /**
     * @param tipoImpresion
     *            the tipoImpresion to set
     */
    public void setTipoImpresion(String tipoImpresion) {
        this.tipoImpresion = tipoImpresion;
    }

    /**
     * @return the diasVencimiento
     */
    public String getDiasVencimiento() {
        return diasVencimiento;
    }

    /**
     * @param diasVencimiento
     *            the diasVencimiento to set
     */
    public void setDiasVencimiento(String diasVencimiento) {
        this.diasVencimiento = diasVencimiento;
    }

    /**
     * @return the formaPago
     */
    public String getFormaPago() {
        return formaPago;
    }

    /**
     * @param formaPago
     *            the formaPago to set
     */
    public void setFormaPago(String formaPago) {
        this.formaPago = formaPago;
    }

    /**
     * @return the ccc
     */
    public String getCcc() {
        return ccc;
    }

    /**
     * @param ccc
     *            the ccc to set
     */
    public void setCcc(String ccc) {
        this.ccc = ccc;
    }

    /**
     * @return the dni
     */
    public String getDni() {
        return dni;
    }

    /**
     * @param dni
     *            the dni to set
     */
    public void setDni(String dni) {
        this.dni = dni;
    }

    /**
     * @return the catCliente
     */
    public String getCatCliente() {
        return catCliente;
    }

    /**
     * @param catCliente
     *            the catCliente to set
     */
    public void setCatCliente(String catCliente) {
        this.catCliente = catCliente;
    }

    /**
     * @return the telefono1
     */
    public String getTelefono1() {
        return telefono1;
    }

    /**
     * @param telefono1
     *            the telefono1 to set
     */
    public void setTelefono1(String telefono1) {
        this.telefono1 = telefono1;
    }

    /**
     * @return the telefono2
     */
    public String getTelefono2() {
        return telefono2;
    }

    /**
     * @param telefono2
     *            the telefono2 to set
     */
    public void setTelefono2(String telefono2) {
        this.telefono2 = telefono2;
    }

    /**
     * @return the grupo
     */
    public String getGrupo() {
        return grupo;
    }

    /**
     * @param grupo
     *            the grupo to set
     */
    public void setGrupo(String grupo) {
        this.grupo = grupo;
    }

    /**
     * @return the fax
     */
    public String getFax() {
        return fax;
    }

    /**
     * @param fax
     *            the fax to set
     */
    public void setFax(String fax) {
        this.fax = fax;
    }

    /**
     * @return the mail
     */
    public String getMail() {
        return mail;
    }

    /**
     * @param mail
     *            the mail to set
     */
    public void setMail(String mail) {
        this.mail = mail;
    }

    /**
     * @return the observaciones
     */
    public String getObservaciones() {
        return observaciones;
    }

    /**
     * @param observaciones
     *            the observaciones to set
     */
    public void setObservaciones(String observaciones) {
        this.observaciones = observaciones;
    }

    /**
     * @return the obsFactura
     */
    public String getObsFactura() {
        return obsFactura;
    }

    /**
     * @param obsFactura
     *            the obsFactura to set
     */
    public void setObsFactura(String obsFactura) {
        this.obsFactura = obsFactura;
    }

    /**
     * @return the usuario
     */
    public String getUsuario() {
        return usuario;
    }

    /**
     * @param usuario
     *            the usuario to set
     */
    public void setUsuario(String usuario) {
        this.usuario = usuario;
    }

    /**
     * @return the passwd
     */
    public String getPasswd() {
        return passwd;
    }

    /**
     * @param passwd
     *            the passwd to set
     */
    public void setPasswd(String passwd) {
        this.passwd = passwd;
    }

    public final String getLocalidad() {
        return localidad;
    }

    public final void setLocalidad(String localidad) {
        this.localidad = localidad;
    }

}
