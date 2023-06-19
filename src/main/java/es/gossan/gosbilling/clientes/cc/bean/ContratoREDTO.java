package es.gossan.gosbilling.clientes.cc.bean;

import java.io.Serializable;
import java.util.List;

public class ContratoREDTO implements Serializable {

    /**
     * 
     */
    private static final long serialVersionUID = -956834134849939944L;
    private Long codCliente;
    private Long codSecCliente;
    private Long codAbonado;
    private Long codSecAbonado;
    private String name;
    private String contrato;
    private SignatureDTO signature;
    private Boolean almacenar; // Indica si se tienen que almacenar en la gestión documental
    private String email; // Si se indica una cuenta de correo será enviado
    private String user;
    private List<Long> codAbonados; // Al solicita la generación del contrato por el cliente permite filtrar por los códigos de abonados indicados

    public ContratoREDTO() {
        this.almacenar = false;
    }

    public Long getCodCliente() {
        return codCliente;
    }

    public void setCodCliente(Long codCliente) {
        this.codCliente = codCliente;
    }

    public Long getCodSecCliente() {
        return codSecCliente;
    }

    public void setCodSecCliente(Long codSecCliente) {
        this.codSecCliente = codSecCliente;
    }

    public Long getCodAbonado() {
        return codAbonado;
    }

    public void setCodAbonado(Long codAbonado) {
        this.codAbonado = codAbonado;
    }

    public Long getCodSecAbonado() {
        return codSecAbonado;
    }

    public void setCodSecAbonado(Long codSecAbonado) {
        this.codSecAbonado = codSecAbonado;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getContrato() {
        return contrato;
    }

    public void setContrato(String contrato) {
        this.contrato = contrato;
    }

    public SignatureDTO getSignature() {
        return signature;
    }

    public void setSignature(SignatureDTO signature) {
        this.signature = signature;
    }

    public Boolean getAlmacenar() {
        return almacenar;
    }

    public void setAlmacenar(Boolean almacenar) {
        this.almacenar = almacenar;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getUser() {
        return user;
    }

    public void setUser(String user) {
        this.user = user;
    }

    public List<Long> getCodAbonados() {
        return codAbonados;
    }

    public void setCodAbonados(List<Long> codAbonados) {
        this.codAbonados = codAbonados;
    }

}
