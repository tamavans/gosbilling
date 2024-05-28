package es.gossan.gosbilling.incidencias.sp.dto;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;

import org.apache.commons.lang3.StringUtils;

import es.gossan.core.dto.BasicDTO;
import es.gossan.core.utils.Constantes;
import es.gossan.core.utils.UtilsEnum;
import es.gossan.gosbilling.alarmas.ra.dto.AlarmasRADTO;
import es.gossan.gosbilling.clientes.cc.dto.GestionDocumentalCCDTO;
import es.gossan.gosbilling.param.sp.dto.AsignacionesSPDTO;
import es.gossan.gosbilling.param.sp.dto.EstadosSPDTO;
import es.gossan.gosbilling.param.sp.dto.PrioridadesSPDTO;
import es.gossan.gosbilling.param.sp.dto.TiposSPDTO;
import es.gossan.gosbilling.param.sp.dto.TrabajosSPDTO;

public class IncidenciasPasosSPDTO extends BasicDTO {

    /**
     * 
     */
    private static final long serialVersionUID = 6086972148254040772L;

    private Long codAsignacion;
    private IncidenciasSPDTO incidencia;
    // private Long codIncidencia;
    private Long codSeq;
    private Date fecCita;
    private Date fecIntroduccion;
    private Date fecHasta;
    private String horaCita;
    private String txtDescripcion;
    private String txtDurcita;
    private String txtFinCita;
    private String txtInicioCita;
    private String usuario;
    private String localidad;
    private String usuCreacion;
    private Date fecCreacion;
    private String txtAsignaciones;
    private String txtAccion;

    // private Long codTipo;
    private TiposSPDTO tipo;
    // private Long codTrabajo;
    private TrabajosSPDTO trabajo;
    // private Long codPrioridad;
    private PrioridadesSPDTO prioridad;
    // private Integer indEstado;
    private EstadosSPDTO estado;
    // cod_resultado
    private ResultadoFinalSPDTO resultadoFinal;

    // fecha de inicio del calendario
    private Date iniCal;
    // fecha fin del calendario.
    private Date finCal;

    private List<AsignacionesSPDTO> asignaciones;

    private Long codlocalidad;

    private AlarmasRADTO alarma;

    private Long numdias;

    private Date fecCreacionDesde;
    private Date fecCreacionHasta;
    private Date fecCitaDesde;
    private Date fecCitaHasta;

    private List<IncidenciasAtributosSPDTO> atributos = null;

    private transient IncidenciasAtributosSPDTO filtroAtributos = null;

    // indica si el original ha sido modidficado o no
    private Boolean modificado;

    // indica qeu sus datos han sido actualizados
    private Boolean actualizado = null;

    private List<GestionDocumentalCCDTO> documentos = null;
    private List<GestionDocumentalCCDTO> documentosEliminados = null;

    // listado de subincidencias.
    private List<IncidenciasPasosSPDTO> subIncidencias = null;

    private transient Boolean filtroSubIncidencias = null; // filtro find, buscar subincidencias dada una incidencia padre.

    private transient Boolean checkEstado = null; // solo para pantalla

    private String txtLocalidadCliente;
    private String txtLocalidadAbonado;

    private List<Long> filtrarTipos = null;

    private transient List<Long> filtroVariosEstados = null;
    private transient Long filterNotStatus;

    public IncidenciasPasosSPDTO() {
    }

    public static boolean equalIncidencias(IncidenciasPasosSPDTO incidenciaOrig, IncidenciasPasosSPDTO incidenciaActual) {
        if (incidenciaOrig == incidenciaActual) {
            return true;
        }

        if (incidenciaOrig != null && incidenciaActual == null || incidenciaActual != null && incidenciaOrig == null) {
            return false;
        }

        if (UtilsEnum.instance.equalsBASICDTO(incidenciaActual.getIncidencia().getAbonado(), incidenciaOrig.getIncidencia().getAbonado())) {
            if (UtilsEnum.instance.equalsBASICDTO(incidenciaActual.getTipo(), incidenciaOrig.getTipo())) {
                if (StringUtils.equals(incidenciaActual.getTxtDescripcion(), incidenciaOrig.getTxtDescripcion())) {
                    if (StringUtils.equals(incidenciaActual.getTxtAccion(), incidenciaOrig.getTxtAccion())) {
                        if (UtilsEnum.instance.equalsBASICDTO(incidenciaActual.getEstado(), incidenciaOrig.getEstado())) {
                            if (UtilsEnum.instance.equalsBASICDTO(incidenciaActual.getResultadoFinal(), incidenciaOrig.getResultadoFinal())) {
                                if (UtilsEnum.instance.equalsBASICDTO(incidenciaActual.getTrabajo(), incidenciaOrig.getTrabajo())) {
                                    if (UtilsEnum.instance.equalsBASICDTO(incidenciaActual.getPrioridad(), incidenciaOrig.getPrioridad())) {
                                        if (StringUtils.equals(incidenciaActual.horaCita, incidenciaOrig.horaCita)) {
                                            if (UtilsEnum.instance.compararFechas(incidenciaActual.fecCita, incidenciaOrig.fecCita) == 0) {
                                                if (StringUtils.equals(incidenciaActual.txtInicioCita, incidenciaOrig.txtInicioCita)) {
                                                    if (StringUtils.equals(incidenciaActual.txtFinCita, incidenciaOrig.txtFinCita)) {
                                                        if (StringUtils.equals(incidenciaActual.txtDurcita, incidenciaOrig.txtDurcita)) {

                                                            boolean mismasAsignaciones = true;
                                                            if (incidenciaActual.asignaciones != incidenciaOrig.asignaciones) {
                                                                boolean encontrado = false;

                                                                if (incidenciaActual.asignaciones != null && incidenciaOrig.asignaciones != null
                                                                        && incidenciaActual.asignaciones.size() == incidenciaOrig.asignaciones.size()
                                                                        && !incidenciaActual.asignaciones.isEmpty()) {

                                                                    for (AsignacionesSPDTO item : incidenciaActual.asignaciones) {
                                                                        encontrado = false;
                                                                        if (incidenciaOrig.asignaciones != null
                                                                                && !incidenciaOrig.asignaciones.isEmpty()) {
                                                                            for (AsignacionesSPDTO ele : incidenciaOrig.asignaciones) {
                                                                                if (ele.getId().equals(item.getId())) {
                                                                                    encontrado = true;
                                                                                }
                                                                            }
                                                                        }
                                                                        if (!encontrado) {
                                                                            mismasAsignaciones = false;
                                                                            break;
                                                                        }
                                                                    }
                                                                } else {
                                                                    mismasAsignaciones = incidenciaActual.asignaciones != null
                                                                            && incidenciaActual.asignaciones.isEmpty()
                                                                            && incidenciaOrig.asignaciones != null
                                                                            && incidenciaOrig.asignaciones.isEmpty();
                                                                }
                                                            }

                                                            if (mismasAsignaciones) {
                                                                return true;
                                                            }
                                                        }
                                                    }
                                                }
                                            }
                                        }
                                    }
                                }
                            }

                        }
                    }
                }
            }
        }
        return false;
    }

    public IncidenciasPasosSPDTO(Long id) {
        incidencia = new IncidenciasSPDTO(id);
    }

    /**
     * @return the codAsignacion
     */
    public Long getCodAsignacion() {
        return codAsignacion;
    }

    /**
     * @param codAsignacion
     *            the codAsignacion to set
     */
    public void setCodAsignacion(Long codAsignacion) {
        this.codAsignacion = codAsignacion;
    }

    /**
     * @return the incidencia
     */
    public IncidenciasSPDTO getIncidencia() {
        return incidencia;
    }

    /**
     * @param incidencia
     *            the incidencia to set
     */
    public void setIncidencia(IncidenciasSPDTO incidencia) {
        this.incidencia = incidencia;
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
    public void setCodSeq(Long codSeq) {
        this.codSeq = codSeq;
    }

    /**
     * @return the fecCita
     */
    public Date getFecCita() {
        return fecCita;
    }

    /**
     * @param fecCita
     *            the fecCita to set
     */
    public void setFecCita(Date fecCita) {
        this.fecCita = fecCita;
    }

    /**
     * @return the fecIntroduccion
     */
    public Date getFecIntroduccion() {
        return fecIntroduccion;
    }

    /**
     * @param fecIntroduccion
     *            the fecIntroduccion to set
     */
    public void setFecIntroduccion(Date fecIntroduccion) {
        this.fecIntroduccion = fecIntroduccion;
    }

    /**
     * @return the horaCita
     */
    public String getHoraCita() {
        return horaCita;
    }

    /**
     * @param horaCita
     *            the horaCita to set
     */
    public void setHoraCita(String horaCita) {
        this.horaCita = horaCita;
    }

    /**
     * @return the txtDescripcion
     */
    public String getTxtDescripcion() {
        return txtDescripcion;
    }

    /**
     * @param txtDescripcion
     *            the txtDescripcion to set
     */
    public void setTxtDescripcion(String txtDescripcion) {
        this.txtDescripcion = txtDescripcion;
    }

    /**
     * @return the txtDurcita
     */
    public String getTxtDurcita() {
        return txtDurcita;
    }

    /**
     * @param txtDurcita
     *            the txtDurcita to set
     */
    public void setTxtDurcita(String txtDurcita) {
        this.txtDurcita = txtDurcita;
    }

    /**
     * @return the txtFinCita
     */
    public String getTxtFinCita() {
        return txtFinCita;
    }

    /**
     * @param txtFinCita
     *            the txtFinCita to set
     */
    public void setTxtFinCita(String txtFinCita) {
        this.txtFinCita = txtFinCita;
    }

    /**
     * @return the txtInicioCita
     */
    public String getTxtInicioCita() {
        return txtInicioCita;
    }

    /**
     * @param txtInicioCita
     *            the txtInicioCita to set
     */
    public void setTxtInicioCita(String txtInicioCita) {
        this.txtInicioCita = txtInicioCita;
    }

    /**
     * @return the usuario
     */
    public String getUsuario() {
        return usuario;
    }

    /**
     * @param usuario
     *            the usuario to set
     */
    public void setUsuario(String usuario) {
        this.usuario = usuario;
    }

    /**
     * @return the asignaciones
     */
    public List<AsignacionesSPDTO> getAsignaciones() {
        return asignaciones;
    }

    /**
     * @param asignaciones
     *            the asignaciones to set
     */
    public void setAsignaciones(List<AsignacionesSPDTO> asignaciones) {
        this.asignaciones = asignaciones;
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
     * @return the prioridad
     */
    public PrioridadesSPDTO getPrioridad() {
        return prioridad;
    }

    /**
     * @param prioridad
     *            the prioridad to set
     */
    public void setPrioridad(PrioridadesSPDTO prioridad) {
        this.prioridad = prioridad;
    }

    /**
     * @return the estados
     */
    public EstadosSPDTO getEstado() {
        return estado;
    }

    /**
     * @param estados
     *            the estados to set
     */
    public void setEstado(EstadosSPDTO estado) {
        this.estado = estado;
    }

    /**
     * @return the fecHasta
     */
    public Date getFecHasta() {
        return fecHasta;
    }

    /**
     * @param fecHasta
     *            the fecHasta to set
     */
    public void setFecHasta(Date fecHasta) {
        this.fecHasta = fecHasta;
    }

    /**
     * @return the iniCal
     */
    public Date getIniCal() {
        return iniCal;
    }

    /**
     * @param iniCal
     *            the iniCal to set
     */
    public void setIniCal(Date iniCal) {
        this.iniCal = iniCal;
    }

    /**
     * @return the finCal
     */
    public Date getFinCal() {
        return finCal;
    }

    /**
     * @param finCal
     *            the finCal to set
     */
    public void setFinCal(Date finCal) {
        this.finCal = finCal;
    }

    /**
     * @return the localidad
     */
    public String getLocalidad() {
        return localidad;
    }

    /**
     * @param localidad
     *            the localidad to set
     */
    public void setLocalidad(String localidad) {
        this.localidad = localidad;
    }

    /**
     * @return the usuCreacion
     */
    public String getUsuCreacion() {
        return usuCreacion;
    }

    /**
     * @param usuCreacion
     *            the usuCreacion to set
     */
    public void setUsuCreacion(String usuCreacion) {
        this.usuCreacion = usuCreacion;
    }

    /**
     * @return the fecCreacion
     */
    public Date getFecCreacion() {
        return fecCreacion;
    }

    /**
     * @param fecCreacion
     *            the fecCreacion to set
     */
    public void setFecCreacion(Date fecCreacion) {
        this.fecCreacion = fecCreacion;
    }

    /**
     * @return the resultadoFinal
     */
    public ResultadoFinalSPDTO getResultadoFinal() {
        return resultadoFinal;
    }

    /**
     * @param resultadoFinal
     *            the resultadoFinal to set
     */
    public void setResultadoFinal(ResultadoFinalSPDTO resultadoFinal) {
        this.resultadoFinal = resultadoFinal;
    }

    /**
     * @return the codlocalidad
     */
    public Long getCodlocalidad() {
        return codlocalidad;
    }

    /**
     * @param codlocalidad
     *            the codlocalidad to set
     */
    public void setCodlocalidad(Long codlocalidad) {
        this.codlocalidad = codlocalidad;
    }

    /**
     * @return the alarma
     */
    public AlarmasRADTO getAlarma() {
        return alarma;
    }

    /**
     * @param alarma
     *            the alarma to set
     */
    public void setAlarma(AlarmasRADTO alarma) {
        this.alarma = alarma;
    }

    /**
     * @return the numdias
     */
    public Long getNumdias() {
        return numdias;
    }

    /**
     * @param numdias
     *            the numdias to set
     */
    public void setNumdias(Long numdias) {
        this.numdias = numdias;
    }

    /**
     * @return the txtAsignaciones
     */
    public String getTxtAsignaciones() {
        return txtAsignaciones;
    }

    /**
     * @param txtAsignaciones
     *            the txtAsignaciones to set
     */
    public void setTxtAsignaciones(String txtAsignaciones) {
        this.txtAsignaciones = txtAsignaciones;
    }

    /**
     * @return the fecCreacionDesde
     */
    public Date getFecCreacionDesde() {
        return fecCreacionDesde;
    }

    /**
     * @param fecCreacionDesde
     *            the fecCreacionDesde to set
     */
    public void setFecCreacionDesde(Date fecCreacionDesde) {
        this.fecCreacionDesde = fecCreacionDesde;
    }

    /**
     * @return the fecCreacionHasta
     */
    public Date getFecCreacionHasta() {
        return fecCreacionHasta;
    }

    /**
     * @param fecCreacionHasta
     *            the fecCreacionHasta to set
     */
    public void setFecCreacionHasta(Date fecCreacionHasta) {
        this.fecCreacionHasta = fecCreacionHasta;
    }

    /**
     * @return the txtAccion
     */
    public final String getTxtAccion() {
        return txtAccion;
    }

    /**
     * @param txtAccion
     *            the txtAccion to set
     */
    public final void setTxtAccion(String txtAccion) {
        this.txtAccion = txtAccion;
    }

    /**
     * @return the atributos
     */
    public final List<IncidenciasAtributosSPDTO> getAtributos() {
        return atributos;
    }

    /**
     * @param atributos
     *            the atributos to set
     */
    public final void setAtributos(List<IncidenciasAtributosSPDTO> atributos) {
        this.atributos = atributos;
    }

    /**
     * @return the modificado
     */
    public final Boolean getModificado() {
        return modificado;
    }

    /**
     * @param modificado
     *            the modificado to set
     */
    public final void setModificado(Boolean modificado) {
        this.modificado = modificado;
    }

    /**
     * @return the fecCitaDesde
     */
    public final Date getFecCitaDesde() {
        return fecCitaDesde;
    }

    /**
     * @param fecCitaDesde
     *            the fecCitaDesde to set
     */
    public final void setFecCitaDesde(Date fecCitaDesde) {
        this.fecCitaDesde = fecCitaDesde;
    }

    /**
     * @return the fecCitaHasta
     */
    public final Date getFecCitaHasta() {
        return fecCitaHasta;
    }

    /**
     * @param fecCitaHasta
     *            the fecCitaHasta to set
     */
    public final void setFecCitaHasta(Date fecCitaHasta) {
        this.fecCitaHasta = fecCitaHasta;
    }

    /**
     * @return the actualizado
     */
    public final Boolean getActualizado() {
        return actualizado;
    }

    /**
     * @param actualizado
     *            the actualizado to set
     */
    public final void setActualizado(Boolean actualizado) {
        this.actualizado = actualizado;
    }

    /**
     * @return the documentos
     */
    public final List<GestionDocumentalCCDTO> getDocumentos() {
        return documentos;
    }

    /**
     * @param documentos
     *            the documentos to set
     */
    public final void setDocumentos(List<GestionDocumentalCCDTO> documentos) {
        this.documentos = documentos;
    }

    /**
     * @return the documentosEliminados
     */
    public final List<GestionDocumentalCCDTO> getDocumentosEliminados() {
        return documentosEliminados;
    }

    /**
     * @param documentosEliminados
     *            the documentosEliminados to set
     */
    public final void setDocumentosEliminados(List<GestionDocumentalCCDTO> documentosEliminados) {
        this.documentosEliminados = documentosEliminados;
    }

    /**
     * @return the subIncidencias
     */
    public final List<IncidenciasPasosSPDTO> getSubIncidencias() {
        return subIncidencias;
    }

    /**
     * @param subIncidencias
     *            the subIncidencias to set
     */
    public final void setSubIncidencias(List<IncidenciasPasosSPDTO> subIncidencias) {
        this.subIncidencias = subIncidencias;
    }

    /**
     * @return the filtroSubIncidencias
     */
    public final Boolean getFiltroSubIncidencias() {
        return filtroSubIncidencias;
    }

    /**
     * @param filtroSubIncidencias
     *            the filtroSubIncidencias to set
     */
    public final IncidenciasPasosSPDTO setFiltroSubIncidencias(Boolean filtroSubIncidencias) {
        this.filtroSubIncidencias = filtroSubIncidencias;
        return this;
    }

    /**
     * @return the checkEstado
     */
    public final Boolean getCheckEstado() {
        return checkEstado;
    }

    /**
     * @param checkEstado
     *            the checkEstado to set
     */
    public final void setCheckEstado(Boolean checkEstado) {
        this.checkEstado = checkEstado;
    }

    public final String getTxtLocalidadCliente() {
        return txtLocalidadCliente;
    }

    public final String getTxtLocalidadAbonado() {
        return txtLocalidadAbonado;
    }

    public final void setTxtLocalidadCliente(String txtLocalidadCliente) {
        this.txtLocalidadCliente = txtLocalidadCliente;
    }

    public final void setTxtLocalidadAbonado(String txtLocalidadAbonado) {
        this.txtLocalidadAbonado = txtLocalidadAbonado;
    }

    public List<Long> getFiltrarTipos() {
        return filtrarTipos;
    }

    public void setFiltrarTipos(List<Long> filtrarTipos) {
        this.filtrarTipos = filtrarTipos;
    }

    public IncidenciasAtributosSPDTO getFiltroAtributos() {
        return filtroAtributos;
    }

    public void setFiltroAtributos(IncidenciasAtributosSPDTO filtroAtributos) {
        this.filtroAtributos = filtroAtributos;
    }

    public List<Long> getFiltroVariosEstados() {
        return filtroVariosEstados;
    }

    public void setFiltroVariosEstados(List<Long> filtroVariosEstados) {
        this.filtroVariosEstados = filtroVariosEstados;
    }

    public Long getFilterNotStatus() {
        return filterNotStatus;
    }

    public void setFilterNotStatus(Long filterNotStatus) {
        this.filterNotStatus = filterNotStatus;
    }

    public String toString() {
        StringBuilder sbuild = new StringBuilder();
        SimpleDateFormat sdf = new SimpleDateFormat(Constantes.DateFormat.SHORT);

        if (incidencia != null && incidencia.getId() != null) {
            sbuild.append("#incidencia:" + incidencia.getId());
        }

        if (codSeq != null) {
            sbuild.append("#codSeq:" + codSeq);
        }

        if (estado != null && estado.getId() != null) {
            sbuild.append("#estado.id:" + estado.getId());
        }

        if (fecIntroduccion != null) {
            sbuild.append("#fecIntroduccion" + sdf.format(fecIntroduccion));
        }

        if (asignaciones != null && !asignaciones.isEmpty()) {
            sbuild.append("#asignaciones:");

            for (AsignacionesSPDTO asignacionLoop : asignaciones) {
                sbuild.append(asignacionLoop.getId());
            }
        }

        if (trabajo != null && trabajo.getId() != null) {
            sbuild.append("#trabajo.id:" + trabajo.getId());
        }

        if (prioridad != null && prioridad.getId() != null) {
            sbuild.append("#prioridad.id:" + prioridad.getId());
        }

        if (tipo != null && tipo.getId() != null) {
            sbuild.append("#tipo.id:" + tipo.getId());
        }

        if (fecCita != null) {
            sbuild.append("#fecCita:" + fecCita);
        }

        if (horaCita != null) {
            sbuild.append("#horaCita:" + horaCita);
        }

        if (txtDurcita != null) {
            sbuild.append("txtDurcita:" + txtDurcita);
        }

        if (txtFinCita != null) {
            sbuild.append("#txtFinCita:" + txtFinCita);
        }

        if (txtInicioCita != null) {
            sbuild.append("#txtInicioCita:" + txtInicioCita);
        }

        if (resultadoFinal != null && resultadoFinal.getId() != null) {
            sbuild.append("#resultadoFinal.id:" + resultadoFinal.getId());
        }

        if (txtAccion != null) {
            sbuild.append("#txtAccion:" + txtAccion);
        }

        if (txtDescripcion != null) {
            sbuild.append("#txtDescripcion:" + txtDescripcion);
        }

        return sbuild.toString();
    }
}