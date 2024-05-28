package es.gossan.gosbilling.clientes.cc.dto;

import java.util.Date;

import es.gossan.core.dto.BasicDTO;
import es.gossan.gosbilling.direccion.cc.constantes.TipoDireccionEnum;
import es.gossan.gosbilling.direccion.cc.converter.DireccionCCConverter;
import jakarta.faces.context.FacesContext;

public class ClienteBuscadorCCDTO extends BasicDTO {

    private static final long serialVersionUID = -9214623043404664297L;

    /** CLIENTE --> id **/
    /** NOMBRE --> name **/
    private String primerApellido;
    private String segundoApellido;
    private String direccion;
    private Date fecAlta;
    private Date fecBaja;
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
        // No hacemos nada
    }

    public static final ClienteBuscadorCCDTO clienteCC2ClienteBuscador(ClienteCCDTO cliente) {
        ClienteBuscadorCCDTO dto = new ClienteBuscadorCCDTO();
        DireccionCCConverter dconv = new DireccionCCConverter(true);

        if (cliente != null) {
            dto.setId(cliente.getId());
            dto.setName(cliente.getTxtNombre());
            dto.primerApellido = cliente.getTxtApellido();
            dto.segundoApellido = cliente.getTxtLastApellido();

            if (cliente.getDirecciones() != null && !cliente.getDirecciones().isEmpty()) {
                for (DireccionClienteCCDTO item : cliente.getDirecciones()) {
                    if (item.getDireccion() != null
                            && (item.getDireccion().getTipoDireccion().getId().longValue() == TipoDireccionEnum.FACTURACION.getValor()
                                    || item.getDireccion().getTipoDireccion().getId().longValue() == TipoDireccionEnum.INSTALACION.getValor())) {
                        dto.direccion = dconv.getAsString(FacesContext.getCurrentInstance(), null, item.getDireccion());
                    }
                }
            }

            dto.fecAlta = cliente.getFecAlta();
            dto.fecBaja = cliente.getFecBaja();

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

    public String getPrimerApellido() {
        return primerApellido;
    }

    public void setPrimerApellido(String primerApellido) {
        this.primerApellido = primerApellido;
    }

    public String getSegundoApellido() {
        return segundoApellido;
    }

    public void setSegundoApellido(String segundoApellido) {
        this.segundoApellido = segundoApellido;
    }

    public String getDireccion() {
        return direccion;
    }

    public void setDireccion(String direccion) {
        this.direccion = direccion;
    }

    public Date getFecAlta() {
        return fecAlta;
    }

    public void setFecAlta(Date fecAlta) {
        this.fecAlta = fecAlta;
    }

    public Date getFecBaja() {
        return fecBaja;
    }

    public void setFecBaja(Date fecBaja) {
        this.fecBaja = fecBaja;
    }

    public Integer getFacturable() {
        return facturable;
    }

    public void setFacturable(Integer facturable) {
        this.facturable = facturable;
    }

    public String getTipoImpresion() {
        return tipoImpresion;
    }

    public void setTipoImpresion(String tipoImpresion) {
        this.tipoImpresion = tipoImpresion;
    }

    public String getDiasVencimiento() {
        return diasVencimiento;
    }

    public void setDiasVencimiento(String diasVencimiento) {
        this.diasVencimiento = diasVencimiento;
    }

    public String getFormaPago() {
        return formaPago;
    }

    public void setFormaPago(String formaPago) {
        this.formaPago = formaPago;
    }

    public String getCcc() {
        return ccc;
    }

    public void setCcc(String ccc) {
        this.ccc = ccc;
    }

    public String getDni() {
        return dni;
    }

    public void setDni(String dni) {
        this.dni = dni;
    }

    public String getCatCliente() {
        return catCliente;
    }

    public void setCatCliente(String catCliente) {
        this.catCliente = catCliente;
    }

    public String getTelefono1() {
        return telefono1;
    }

    public void setTelefono1(String telefono1) {
        this.telefono1 = telefono1;
    }

    public String getTelefono2() {
        return telefono2;
    }

    public void setTelefono2(String telefono2) {
        this.telefono2 = telefono2;
    }

    public String getGrupo() {
        return grupo;
    }

    public void setGrupo(String grupo) {
        this.grupo = grupo;
    }

    public String getFax() {
        return fax;
    }

    public void setFax(String fax) {
        this.fax = fax;
    }

    public String getMail() {
        return mail;
    }

    public void setMail(String mail) {
        this.mail = mail;
    }

    public String getObservaciones() {
        return observaciones;
    }

    public void setObservaciones(String observaciones) {
        this.observaciones = observaciones;
    }

    public String getObsFactura() {
        return obsFactura;
    }

    public void setObsFactura(String obsFactura) {
        this.obsFactura = obsFactura;
    }

    public String getUsuario() {
        return usuario;
    }

    public void setUsuario(String usuario) {
        this.usuario = usuario;
    }

    public String getPasswd() {
        return passwd;
    }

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
