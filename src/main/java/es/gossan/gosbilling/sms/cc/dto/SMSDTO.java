package es.gossan.gosbilling.sms.cc.dto;

import java.io.Serializable;
import java.util.List;

import es.gossan.gosbilling.sms.cc.business.TipoProveedorSMS;

public class SMSDTO implements Serializable {

    /**
     * serial uid
     */
    private static final long serialVersionUID = -1823781616035504259L;

    private String cliente;
    private String destinatario;
    private String mensaje;

    private TipoProveedorSMS tipo = null;
    private List<String> resultadoConsulta = null;
    private boolean certificado = false; // envio certificado

    /**
     * @return the cliente
     */
    public String getCliente() {
        return cliente;
    }

    /**
     * @param cliente
     *            the cliente to set
     */
    public void setCliente(String cliente) {
        this.cliente = cliente;
    }

    /**
     * @return the destinatario
     */
    public String getDestinatario() {
        return destinatario;
    }

    /**
     * @param destinatario
     *            the destinatario to set
     */
    public void setDestinatario(String destinatario) {
        this.destinatario = destinatario;
    }

    /**
     * @param destinatario
     *            the destinatario to set
     */
    public SMSDTO setDestinatarioObject(String destinatario) {
        this.destinatario = destinatario;
        return this;
    }

    /**
     * @return the mensaje
     */
    public String getMensaje() {
        return mensaje;
    }

    /**
     * @param mensaje
     *            the mensaje to set
     */
    public void setMensaje(String mensaje) {
        this.mensaje = mensaje;
    }

    public SMSDTO setMensajeObject(String mensaje) {
        this.mensaje = mensaje;
        return this;
    }

    /**
     * @return the tipo
     */
    public TipoProveedorSMS getTipo() {
        return tipo;
    }

    /**
     * @param tipo
     *            the tipo to set
     */
    public void setTipo(TipoProveedorSMS tipo) {
        this.tipo = tipo;
    }

    /**
     * @return the resultadoConsulta
     */
    public List<String> getResultadoConsulta() {
        return resultadoConsulta;
    }

    /**
     * @param resultadoConsulta
     *            the resultadoConsulta to set
     */
    public void setResultadoConsulta(List<String> resultadoConsulta) {
        this.resultadoConsulta = resultadoConsulta;
    }

    public boolean isCertificado() {
        return certificado;
    }

    public void setCertificado(boolean certificado) {
        this.certificado = certificado;
    }

    public SMSDTO setCertificadoObject(boolean certificado) {
        this.certificado = certificado;
        return this;
    }

}
