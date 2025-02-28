package es.gossan.gosbilling.cobros.devoluciones.co.dto;

import java.io.Serializable;
import java.util.Date;

import es.gossan.gosbilling.cobros.co.dto.CarteraCODTO;

public class DevolucionDTO implements Serializable {

    private static final long serialVersionUID = -5418194627959831305L;

    private String nombre;
    // código del movimiento de pago/ desplicado
    private String refInterna;
    private String numFactura;
    private String motivo;
    private ContextoDevolucionDTO contexto;
    private Date fecha;
    private Long codRemesa;
    private String mandato;
    private String iban;
    private Long cuentaContable;

    private CarteraCODTO cartera;

    public DevolucionDTO(String nombre, String refInterna, String numFactura, String motivo, ContextoDevolucionDTO contexto, Date fecha,
            Long cuentaContable) {
        super();

        this.nombre = nombre;
        this.refInterna = refInterna;
        this.numFactura = numFactura;
        this.motivo = motivo;
        this.contexto = contexto;
        this.fecha = fecha;
        this.cuentaContable = cuentaContable;

        cartera = null;
    }

    public DevolucionDTO() {
        this(null, null, null, null, null, null, null);
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public String getRefInterna() {
        return refInterna;
    }

    public void setRefInterna(String refInterna) {
        this.refInterna = refInterna;
    }

    public String getNumFactura() {
        return numFactura;
    }

    public void setNumFactura(String numFactura) {
        this.numFactura = numFactura;
    }

    public String getMotivo() {
        return motivo;
    }

    public void setMotivo(String motivo) {
        this.motivo = motivo;
    }

    public ContextoDevolucionDTO getContexto() {
        return contexto;
    }

    public void setContexto(ContextoDevolucionDTO contexto) {
        this.contexto = contexto;
    }

    public Date getFecha() {
        return fecha;
    }

    public void setFecha(Date fecha) {
        this.fecha = fecha;
    }

    public CarteraCODTO getCartera() {
        return cartera;
    }

    public void setCartera(CarteraCODTO cartera) {
        this.cartera = cartera;
    }

    public Long getCodRemesa() {
        return codRemesa;
    }

    public void setCodRemesa(Long codRemesa) {
        this.codRemesa = codRemesa;
    }

    public String getMandato() {
        return mandato;
    }

    public void setMandato(String mandato) {
        this.mandato = mandato;
    }

    public String getIban() {
        return iban;
    }

    public void setIban(String iban) {
        this.iban = iban;
    }

    public Long getCuentaContable() {
        return cuentaContable;
    }

    public void setCuentaContable(Long cuentaContable) {
        this.cuentaContable = cuentaContable;
    }
}
