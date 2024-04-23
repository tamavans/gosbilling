package es.gossan.gosbilling.almacen.cc.dto;

import es.gossan.core.dto.BasicDTO;
import es.gossan.gosbilling.direccion.cc.dto.DireccionCCDTO;

public class IVProveedorCCDTO extends BasicDTO {

    /**
     * serial uid
     */
    private static final long serialVersionUID = -6805782025294603044L;

    /**
     * private String codProveedor; sera el campo id del padre.
     */

    /**
     * private String txtNombre; sera campo name del padre.
     */
    private transient Integer filterName;

    private String txtContacto;
    private transient Integer filtertxtContacto;

    private String txtDepto;
    private transient Integer filtertxtDepto;

    private String txtTelefono;
    private transient Integer filtertxtTelefono;

    private String txtFax;
    private transient Integer filtertxtFax;

    private String txtEmail;
    private transient Integer filtertxtEmail;

    private String txtCcc;
    private transient Integer filtertxtCcc;

    private DireccionCCDTO direccion;

    private String txtNotas;
    private transient Integer filtertxtNotas;

    /**
     * xdefecto
     */
    public IVProveedorCCDTO() {
        txtContacto = null;
        txtDepto = null;
        txtTelefono = null;
        txtFax = null;
        txtEmail = null;
        txtCcc = null;
        direccion = null;
        txtNotas = null;
    }

    public IVProveedorCCDTO(Long id) {
        this();
        setId(id);
    }

    /**
     * xdefecto
     */
    public IVProveedorCCDTO(Long id, String name) {
        setId(id);
        setName(name);
    }

    /**
     * xdefecto
     */
    public IVProveedorCCDTO(Long id, String name, String contacto, String dpto, String tlf, String fax, String mail, String ccc, Long codDir,
            String notas) {
        this(id, name, contacto, dpto, tlf, fax, mail, ccc, new DireccionCCDTO(codDir), notas);
    }

    /**
     * xdefecto
     */
    public IVProveedorCCDTO(Long id, String name, String contacto, String dpto, String tlf, String fax, String mail, String ccc, DireccionCCDTO dir,
            String notas) {
        setId(id);
        setName(name);
        this.txtContacto = contacto;
        this.txtDepto = dpto;
        this.txtTelefono = tlf;
        this.txtFax = fax;
        this.txtEmail = mail;
        this.txtCcc = ccc;
        this.direccion = dir;
        this.txtNotas = notas;
    }

    /**
     * @return the txtContacto
     */
    public String getTxtContacto() {
        return txtContacto;
    }

    /**
     * @param txtContacto
     *            the txtContacto to set
     */
    public void setTxtContacto(String txtContacto) {
        this.txtContacto = txtContacto;
    }

    /**
     * @return the txtDepto
     */
    public String getTxtDepto() {
        return txtDepto;
    }

    /**
     * @param txtDepto
     *            the txtDepto to set
     */
    public void setTxtDepto(String txtDepto) {
        this.txtDepto = txtDepto;
    }

    /**
     * @return the txtTelefono
     */
    public String getTxtTelefono() {
        return txtTelefono;
    }

    /**
     * @param txtTelefono
     *            the txtTelefono to set
     */
    public void setTxtTelefono(String txtTelefono) {
        this.txtTelefono = txtTelefono;
    }

    /**
     * @return the txtFax
     */
    public String getTxtFax() {
        return txtFax;
    }

    /**
     * @param txtFax
     *            the txtFax to set
     */
    public void setTxtFax(String txtFax) {
        this.txtFax = txtFax;
    }

    /**
     * @return the txtEmail
     */
    public String getTxtEmail() {
        return txtEmail;
    }

    /**
     * @param txtEmail
     *            the txtEmail to set
     */
    public void setTxtEmail(String txtEmail) {
        this.txtEmail = txtEmail;
    }

    /**
     * @return the txtCcc
     */
    public String getTxtCcc() {
        return txtCcc;
    }

    /**
     * @param txtCcc
     *            the txtCcc to set
     */
    public void setTxtCcc(String txtCcc) {
        this.txtCcc = txtCcc;
    }

    /**
     * @return the direccion
     */
    public DireccionCCDTO getDireccion() {
        return direccion;
    }

    /**
     * @param direccion
     *            the direccion to set
     */
    public void setDireccion(DireccionCCDTO direccion) {
        this.direccion = direccion;
    }

    /**
     * @return the txtNotas
     */
    public String getTxtNotas() {
        return txtNotas;
    }

    /**
     * @param txtNotas
     *            the txtNotas to set
     */
    public void setTxtNotas(String txtNotas) {
        this.txtNotas = txtNotas;
    }

    /**
     * @return the filtertxtContacto
     */
    public Integer getFiltertxtContacto() {
        return filtertxtContacto;
    }

    /**
     * @param filtertxtContacto
     *            the filtertxtContacto to set
     */
    public void setFiltertxtContacto(Integer filtertxtContacto) {
        this.filtertxtContacto = filtertxtContacto;
    }

    /**
     * @return the filtertxtDepto
     */
    public Integer getFiltertxtDepto() {
        return filtertxtDepto;
    }

    /**
     * @param filtertxtDepto
     *            the filtertxtDepto to set
     */
    public void setFiltertxtDepto(Integer filtertxtDepto) {
        this.filtertxtDepto = filtertxtDepto;
    }

    /**
     * @return the filtertxtTelefono
     */
    public Integer getFiltertxtTelefono() {
        return filtertxtTelefono;
    }

    /**
     * @param filtertxtTelefono
     *            the filtertxtTelefono to set
     */
    public void setFiltertxtTelefono(Integer filtertxtTelefono) {
        this.filtertxtTelefono = filtertxtTelefono;
    }

    /**
     * @return the filtertxtFax
     */
    public Integer getFiltertxtFax() {
        return filtertxtFax;
    }

    /**
     * @param filtertxtFax
     *            the filtertxtFax to set
     */
    public void setFiltertxtFax(Integer filtertxtFax) {
        this.filtertxtFax = filtertxtFax;
    }

    /**
     * @return the filtertxtEmail
     */
    public Integer getFiltertxtEmail() {
        return filtertxtEmail;
    }

    /**
     * @param filtertxtEmail
     *            the filtertxtEmail to set
     */
    public void setFiltertxtEmail(Integer filtertxtEmail) {
        this.filtertxtEmail = filtertxtEmail;
    }

    /**
     * @return the filtertxtCcc
     */
    public Integer getFiltertxtCcc() {
        return filtertxtCcc;
    }

    /**
     * @param filtertxtCcc
     *            the filtertxtCcc to set
     */
    public void setFiltertxtCcc(Integer filtertxtCcc) {
        this.filtertxtCcc = filtertxtCcc;
    }

    /**
     * @return the filtertxtNotas
     */
    public Integer getFiltertxtNotas() {
        return filtertxtNotas;
    }

    /**
     * @param filtertxtNotas
     *            the filtertxtNotas to set
     */
    public void setFiltertxtNotas(Integer filtertxtNotas) {
        this.filtertxtNotas = filtertxtNotas;
    }

    /**
     * @return the filterName
     */
    public Integer getFilterName() {
        return filterName;
    }

    /**
     * @param filterName
     *            the filterName to set
     */
    public void setFilterName(Integer filterName) {
        this.filterName = filterName;
    }

}
