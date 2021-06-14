package es.gossan.gosbilling.comercial.mk.dto;

import es.gossan.core.dto.BasicDTO;
import es.gossan.gosbilling.direccion.cc.dto.DireccionCCDTO;

public class ComercialMKDTO extends BasicDTO {

    /**
     * serail uid
     */
    private static final long serialVersionUID = 4797975659700331409L;

    /**
     * private String codComercial; sera el campo id del padre.
     */
    /**
     * private String txtNombre; sera campo name del padre.
     */
    private PlanComisionesMKDTO plan;
    private String txtContacto;
    private String txtDepto;
    private String txtTelefono;
    private String txtFax;
    private String txtEmail;
    private String txtCcc;
    private DireccionCCDTO direccion;
    private String txtNotas;

    public ComercialMKDTO() {
    }

    public String getTxtContacto() {
        return txtContacto;
    }

    public void setTxtContacto(String txtContacto) {
        this.txtContacto = txtContacto;
    }

    public String getTxtDepto() {
        return txtDepto;
    }

    public void setTxtDepto(String txtDepto) {
        this.txtDepto = txtDepto;
    }

    public String getTxtTelefono() {
        return txtTelefono;
    }

    public void setTxtTelefono(String txtTelefono) {
        this.txtTelefono = txtTelefono;
    }

    public String getTxtFax() {
        return txtFax;
    }

    public void setTxtFax(String txtFax) {
        this.txtFax = txtFax;
    }

    public String getTxtEmail() {
        return txtEmail;
    }

    public void setTxtEmail(String txtEmail) {
        this.txtEmail = txtEmail;
    }

    public String getTxtCcc() {
        return txtCcc;
    }

    public void setTxtCcc(String txtCcc) {
        this.txtCcc = txtCcc;
    }

    public DireccionCCDTO getDireccion() {
        return direccion;
    }

    public void setDireccion(DireccionCCDTO direccion) {
        this.direccion = direccion;
    }

    public String getTxtNotas() {
        return txtNotas;
    }

    public void setTxtNotas(String txtNotas) {
        this.txtNotas = txtNotas;
    }

    public PlanComisionesMKDTO getPlan() {
        return plan;
    }

    public void setPlan(PlanComisionesMKDTO plan) {
        this.plan = plan;
    }

}