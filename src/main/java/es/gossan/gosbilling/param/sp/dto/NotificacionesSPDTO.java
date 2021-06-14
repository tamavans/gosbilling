package es.gossan.gosbilling.param.sp.dto;

import es.gossan.core.dto.BasicDTO;
import es.gossan.gosbilling.param.re.dto.InformesREDTO;

public class NotificacionesSPDTO extends BasicDTO {

    /**
     * serial uid
     */
    private static final long serialVersionUID = 2560794708047575898L;

    /**
     * tipo de notificación
     */
    private TiposSPDTO tipo;
    /**
     * estado
     */
    private EstadosSPDTO estado;
    /**
     * Tipo trabajo
     */
    private TrabajosSPDTO trabajo;

    /**
     * numero de pagina del informe
     */
    private Integer numPag;

    /**
     * referencia al tipo de informe
     */
    private InformesREDTO informe;

    private Boolean incluirNulos;

    private Integer indCliente;

    private String plantilla;

    private String asunto;

    /**
     * Constructor por defecto
     */
    public NotificacionesSPDTO() {
    }

    /**
     * Constructor por defecto
     */
    public NotificacionesSPDTO(Long id, Long idTipo, Long idEstado, Long idTrabajo, String txtInforme, Integer numPagina, Integer indCliente,
            String plantilla, String asunto) {
        this(id, new TiposSPDTO(idTipo, "", null), new EstadosSPDTO(idEstado, "", null), new TrabajosSPDTO(idTrabajo, "", null, null),
                new InformesREDTO(txtInforme, null), numPagina, indCliente, plantilla, asunto);
    }

    /**
     * Query --> completeNotificaionesSP
     * 
     * Constructor por defecto
     */
    public NotificacionesSPDTO(Long id, Long idTipo, String stipo, Long idEstado, String sestado, Long idTrabajo, String sTrabajo, String txtInforme,
            String sinforme, Integer numPagina, Integer indCliente, String plantilla, String asunto) {
        this(id, new TiposSPDTO(idTipo, stipo, null), new EstadosSPDTO(idEstado, sestado, null), new TrabajosSPDTO(idTrabajo, sTrabajo, null, null),
                new InformesREDTO(txtInforme, sinforme), numPagina, indCliente, plantilla, asunto);
    }

    /**
     * Constructor por defecto
     */
    public NotificacionesSPDTO(Long id, TiposSPDTO tipo, EstadosSPDTO estado, TrabajosSPDTO trabajo, InformesREDTO informe, Integer numPagina,
            Integer indCliente, String plantilla, String asunto) {
        this.estado = estado;
        this.tipo = tipo;
        this.trabajo = trabajo;
        setId(id);
        this.numPag = numPagina;
        setInforme(informe);
        this.indCliente = indCliente;
        this.plantilla = plantilla;
        this.asunto = asunto;
    }

    /**
     * @return the informe
     */
    public InformesREDTO getInforme() {
        return informe;
    }

    /**
     * 
     * @param informe
     *            the informe to set
     */
    public void setInforme(InformesREDTO informe) {
        this.informe = informe;
    }

    /**
     * @return the tipo
     */
    public TiposSPDTO getTipo() {
        return tipo;
    }

    /**
     * @param tipo
     *            the tipo to set
     */
    public void setTipo(TiposSPDTO tipo) {
        this.tipo = tipo;
    }

    /**
     * @return the estado
     */
    public EstadosSPDTO getEstado() {
        return estado;
    }

    /**
     * @param estado
     *            the estado to set
     */
    public void setEstado(EstadosSPDTO estado) {
        this.estado = estado;
    }

    /**
     * @return the trabajo
     */
    public TrabajosSPDTO getTrabajo() {
        return trabajo;
    }

    /**
     * @param trabajo
     *            the trabajo to set
     */
    public void setTrabajo(TrabajosSPDTO trabajo) {
        this.trabajo = trabajo;
    }

    /**
     * @return the numPag
     */
    public Integer getNumPag() {
        return numPag;
    }

    /**
     * @param numPag
     *            the numPag to set
     */
    public void setNumPag(Integer numPag) {
        this.numPag = numPag;
    }

    public Boolean getIncluirNulos() {
        return incluirNulos;
    }

    public void setIncluirNulos(Boolean incluirNulos) {
        this.incluirNulos = incluirNulos;
    }

    public Boolean getBindCliente() {
        return indCliente != null && indCliente.intValue() == 1;
    }

    public void setBindCliente(Boolean bindCliente) {
        indCliente = Boolean.TRUE.equals(bindCliente) ? 1 : 0;
    }

    public Integer getIndCliente() {
        return indCliente;
    }

    public void setIndCliente(Integer indCliente) {
        this.indCliente = indCliente;
    }

    public final String getPlantilla() {
        return plantilla;
    }

    public final String getAsunto() {
        return asunto;
    }

    public final void setPlantilla(String plantilla) {
        this.plantilla = plantilla;
    }

    public final void setAsunto(String asunto) {
        this.asunto = asunto;
    }

}
