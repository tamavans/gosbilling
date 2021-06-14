package es.gossan.gosbilling.clientes.cc.dto;

public class LleidaNetDTO {

    // API key única del cliente proporcionado por Lleida.net
    private String pk;
    private String id_operacion;
    private String telefono;
    private String email;
    private String documento_pdf;

    public LleidaNetDTO() {
    }

    public String getPk() {
        return pk;
    }

    public void setPk(String pk) {
        this.pk = pk;
    }

    public String getId_operacion() {
        return id_operacion;
    }

    public void setId_operacion(String id_operacion) {
        this.id_operacion = id_operacion;
    }

    public String getTelefono() {
        return telefono;
    }

    public void setTelefono(String telefono) {
        this.telefono = telefono;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getDocumento_pdf() {
        return documento_pdf;
    }

    public void setDocumento_pdf(String documento_pdf) {
        this.documento_pdf = documento_pdf;
    }

}
