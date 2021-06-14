package es.gossan.gosbilling.param.sp.dto;

import es.gossan.core.dto.BasicDTO;

public class AsignacionesSPDTO extends BasicDTO {

    /**
     * serial uid.
     */
    private static final long serialVersionUID = 5108157426773509061L;

    /**
     * email del asignado;
     */
    private String email;

    /**
     * responsable del asignado.
     */
    private AsignacionesSPDTO manager;

    // solo para filtrar
    private Long codIncidencia;
    private Long codSeq;

    private String calendario;
    private Integer indVisible;

    /**
     * Constructor por defecto
     */
    public AsignacionesSPDTO() {
    }

    /**
     * Constructor por defecto
     */
    public AsignacionesSPDTO(Long id) {
        setId(id);
    }

    /**
     * Constructor basico
     */
    public AsignacionesSPDTO(Long id, String name, String mail) {
        setId(id);
        setName(name);
        this.email = mail;
    }

    /**
     * Nota: Cuidado con la recursividad Constructor por defecto
     */
    public AsignacionesSPDTO(Long id, String name, String mail, Long manager) {
        this(id, name, mail, new AsignacionesSPDTO(manager, null, null));
    }

    /**
     * basicAsigSP
     * 
     * Nota: Cuidado con la recursividad Constructor por defecto
     */
    public AsignacionesSPDTO(Long id, String name, String mail, Long manager, String txtManager, String managerMail) {
        this(id, name, mail, new AsignacionesSPDTO(manager, txtManager, managerMail));
    }

    /**
     * Nota: Cuidado con la recursividad Constructor por defecto
     */
    public AsignacionesSPDTO(Long id, String name, String mail, AsignacionesSPDTO manager) {
        setId(id);
        setName(name);
        this.email = mail;
        this.manager = manager;
    }

    public Boolean getVisible() {
        return indVisible != null && indVisible.intValue() == 1;
    }

    public void setVisible(Boolean visible) {
        this.indVisible = Boolean.TRUE.equals(visible) ? 1 : 0;
    }

    /**
     * @return the email
     */
    public String getEmail() {
        return email;
    }

    /**
     * @param email
     *            the email to set
     */
    public void setEmail(String email) {
        this.email = email;
    }

    /**
     * @return the manager
     */
    public AsignacionesSPDTO getManager() {
        return manager;
    }

    /**
     * @param manager
     *            the manager to set
     */
    public void setManager(AsignacionesSPDTO manager) {
        this.manager = manager;
    }

    /**
     * @return the codIncidencia
     */
    public Long getCodIncidencia() {
        return codIncidencia;
    }

    /**
     * @param codIncidencia
     *            the codIncidencia to set
     */
    public AsignacionesSPDTO setCodIncidencia(Long codIncidencia) {
        this.codIncidencia = codIncidencia;
        return this;
    }

    /**
     * @return the codSeq
     */
    public Long getCodSeq() {
        return codSeq;
    }

    /**
     * @param codSeq
     *            the codSeq to set
     */
    public AsignacionesSPDTO setCodSeq(Long codSeq) {
        this.codSeq = codSeq;
        return this;
    }

    /**
     * @return the calendario
     */
    public String getCalendario() {
        return calendario;
    }

    /**
     * @param calendario
     *            the calendario to set
     */
    public void setCalendario(String calendario) {
        this.calendario = calendario;
    }

    public Integer getIndVisible() {
        return indVisible;
    }

    public void setIndVisible(Integer indVisible) {
        this.indVisible = indVisible;
    }

}
