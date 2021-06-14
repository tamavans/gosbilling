package es.gossan.gosbilling.clientes.cc.dto;

//@Data @Builder @NoArgsConstructor @AllArgsConstructor
public class GestionDocumentalMailDTO {
    private String subject;
    private String body;
    private String mail;
    private Long codCliente;
    private GestionDocumentalCCDTO doc;

    public GestionDocumentalMailDTO() {
    }

    public GestionDocumentalMailDTO(String subject, String body, String mail, Long codCliente, GestionDocumentalCCDTO doc) {
        super();
        this.subject = subject;
        this.body = body;
        this.mail = mail;
        this.codCliente = codCliente;
        this.doc = doc;
    }

    public String getSubject() {
        return subject;
    }

    public void setSubject(String subject) {
        this.subject = subject;
    }

    public String getBody() {
        return body;
    }

    public void setBody(String body) {
        this.body = body;
    }

    public String getMail() {
        return mail;
    }

    public void setMail(String mail) {
        this.mail = mail;
    }

    public Long getCodCliente() {
        return codCliente;
    }

    public void setCodCliente(Long codCliente) {
        this.codCliente = codCliente;
    }

    public GestionDocumentalCCDTO getDoc() {
        return doc;
    }

    public void setDoc(GestionDocumentalCCDTO doc) {
        this.doc = doc;
    }

}
