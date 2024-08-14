package es.gossan.gosbilling.abonado.cc.dto;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

import org.apache.commons.beanutils.BeanUtils;
import org.apache.log4j.Logger;
import org.primefaces.model.menu.MenuModel;

import es.gossan.gosbilling.provision.pr.bean.GolixStatusEnum;
import es.gossan.it.golix.client.model.Cliente;
import es.gossan.it.golix.client.model.DeviceConfiguration;
import es.gossan.it.telecom.ptv.rest.movil.client.model.Linea;
import es.gossan.services.dto.calix.cms.GPONONTDTO;
import es.gossan.services.dto.krillws.KrillCPEDTO;

public class AbonadosSClientesDTO extends AbonadosCCDTO {

    /**
     * serial uid
     */
    private static final long serialVersionUID = 1615111342521570680L;
    private static final Logger logger = Logger.getLogger(AbonadosSClientesDTO.class);

    private String numeroSerieOnt = null;
    private Boolean felixActive = null;
    private String PPGID; // id fexlix;
    private String felixTemplate;
    private Boolean ontActiva;
    private String felixURLPPG;
    private Boolean radius = null; // null radius no está configurado, true existe el usuario en radius, false no existe en radius.
    private Boolean radiusActive = null; // indica que radius esta activo
    private String aleaXemaServiceName;// serviceName
    private transient boolean clpExiste;// indica si existe en clearpass.
    private transient boolean clpEnable; // indica si está activo en clearpass
    private transient boolean mostrarEliminarEndPoint = false;

    private transient String xemaVincular = null;
    private transient String xemaDesvincular = null;

    private transient String pppoeUsu = null;
    private transient String pppoePass = null;

    private transient MenuModel menu;
    private transient boolean iptvExiste = false;
    private transient boolean iptvActivo = false;
    private boolean suspendido;
    private Date fechaSuspension;

    private boolean tipeseafile;
    private boolean existseafile;
    private boolean activeSeafile;
    private boolean activeAire;
    private boolean enAire;
    private boolean activeMasMovil;
    private String refrenciaClienteMasMovil;
    private boolean enMasMovil;
    private String estadoLinea;
    private boolean solicitud;
    private String tarifaAire;
    private boolean envioSMS;
    private List<String> descuentosTarifarios;

    private String idTvPlus;
    private String tvPlus;
    private String tvPlusStatus;
    private Boolean existeTVPlus;
    private Boolean activoTVPlus;

    private String idTvPlusExtra;
    private String tvPlusExtra;
    private String tvPlusExtraStatus;
    private Boolean existeTvPlusExtra;
    private Boolean activoTvPlusExtra;

    private GPONONTDTO ontCalix;
    private KrillCPEDTO ontKrill;

    private String contratoPortabilidad;

    private boolean zapi = false;

    private GolixStatusEnum golixProvisionStatus = null;
    private DeviceConfiguration golixDeviceConfiguration = null;
    private Cliente golixCliente = null;

    private Linea ptvMovilLinea = null;
    /**
     * Estilo que se aplicará a la cabecera del abonado.
     */
    private String txtStyleClassBaja;

    public AbonadosSClientesDTO() {
        envioSMS = false;
    }

    public static final List<AbonadosSClientesDTO> toAbonadosSClientes(List<AbonadosCCDTO> items) {
        List<AbonadosSClientesDTO> abonadosSClientes = null;
        if (items != null && !items.isEmpty()) {
            abonadosSClientes = new ArrayList<AbonadosSClientesDTO>();
            AbonadosSClientesDTO ab = null;
            for (AbonadosCCDTO ele : items) {
                try {
                    ab = new AbonadosSClientesDTO();
                    BeanUtils.copyProperties(ab, ele);
                    abonadosSClientes.add(ab);
                } catch (Exception ex) {
                    logger.error(ex.getMessage(), ex);
                }
            }
        }
        return abonadosSClientes;
    }

    public static final AbonadosSClientesDTO of(AbonadosCCDTO subscriber) {
        try {
            AbonadosSClientesDTO abonadosSClientes = new AbonadosSClientesDTO();
            BeanUtils.copyProperties(abonadosSClientes, subscriber);
            return abonadosSClientes;

        } catch (Exception ex) {
            logger.error(ex.getMessage(), ex);
        }
        return null;
    }

    public boolean isSuspendido() {
        return suspendido;
    }

    public void setSuspendido(boolean suspendido) {
        this.suspendido = suspendido;
    }

    public Date getFechaSuspension() {
        return fechaSuspension;
    }

    public void setFechaSuspension(Date fechaSuspension) {
        this.fechaSuspension = fechaSuspension;
    }

    /**
     * @return the radius
     */
    public final Boolean getRadius() {
        return radius;
    }

    /**
     * @param radius
     *            the radius to set
     */
    public final void setRadius(Boolean radius) {
        this.radius = radius;
    }

    /**
     * @return the radiusActive
     */
    public final Boolean getRadiusActive() {
        return radiusActive;
    }

    /**
     * @param radiusActive
     *            the radiusActive to set
     */
    public final void setRadiusActive(Boolean radiusActive) {
        this.radiusActive = radiusActive;
    }

    /**
     * @return the aleaXemaServiceName
     */
    public final String getAleaXemaServiceName() {
        return aleaXemaServiceName;
    }

    /**
     * @param aleaXemaServiceName
     *            the aleaXemaServiceName to set
     */
    public final void setAleaXemaServiceName(String aleaXemaServiceName) {
        this.aleaXemaServiceName = aleaXemaServiceName;
    }

    /**
     * @return the clpExiste
     */
    public final boolean isClpExiste() {
        return clpExiste;
    }

    /**
     * @param clpExiste
     *            the clpExiste to set
     */
    public final void setClpExiste(boolean clpExiste) {
        this.clpExiste = clpExiste;
    }

    /**
     * @return the clpEnable
     */
    public final boolean isClpEnable() {
        return clpEnable;
    }

    /**
     * @param clpEnable
     *            the clpEnable to set
     */
    public final void setClpEnable(boolean clpEnable) {
        this.clpEnable = clpEnable;
    }

    /**
     * @return the xemaVincular
     */
    public final String getXemaVincular() {
        return xemaVincular;
    }

    /**
     * @param xemaVincular
     *            the xemaVincular to set
     */
    public final void setXemaVincular(String xemaVincular) {
        this.xemaVincular = xemaVincular;
    }

    /**
     * @return the xemaDesvincular
     */
    public final String getXemaDesvincular() {
        return xemaDesvincular;
    }

    /**
     * @param xemaDesvincular
     *            the xemaDesvincular to set
     */
    public final void setXemaDesvincular(String xemaDesvincular) {
        this.xemaDesvincular = xemaDesvincular;
    }

    /**
     * @return the pppoeUsu
     */
    public final String getPppoeUsu() {
        return pppoeUsu;
    }

    /**
     * @param pppoeUsu
     *            the pppoeUsu to set
     */
    public final void setPppoeUsu(String pppoeUsu) {
        this.pppoeUsu = pppoeUsu;
    }

    /**
     * @return the pppoePass
     */
    public final String getPppoePass() {
        return pppoePass;
    }

    /**
     * @param pppoePass
     *            the pppoePass to set
     */
    public final void setPppoePass(String pppoePass) {
        this.pppoePass = pppoePass;
    }

    /**
     * @return the menu
     */
    public final MenuModel getMenu() {
        return menu;
    }

    /**
     * @param menu
     *            the menu to set
     */
    public final void setMenu(MenuModel menu) {
        this.menu = menu;
    }

    /**
     * @return the iptvExiste
     */
    public final boolean isIptvExiste() {
        return iptvExiste;
    }

    /**
     * @param iptvExiste
     *            the iptvExiste to set
     */
    public final void setIptvExiste(boolean iptvExiste) {
        this.iptvExiste = iptvExiste;
    }

    /**
     * @return the iptvActivo
     */
    public final boolean isIptvActivo() {
        return iptvActivo;
    }

    /**
     * @param iptvActivo
     *            the iptvActivo to set
     */
    public final void setIptvActivo(boolean iptvActivo) {
        this.iptvActivo = iptvActivo;
    }

    public boolean isTipeseafile() {
        return tipeseafile;
    }

    public void setTipeseafile(boolean tipeseafile) {
        this.tipeseafile = tipeseafile;
    }

    public boolean isActiveSeafile() {
        return activeSeafile;
    }

    public void setActiveSeafile(boolean activeSeafile) {
        this.activeSeafile = activeSeafile;
    }

    public boolean isExistseafile() {
        return existseafile;
    }

    public void setExistseafile(boolean existseafile) {
        this.existseafile = existseafile;
    }

    public Boolean getFelixActive() {
        return felixActive;
    }

    public void setFelixActive(Boolean felixActive) {
        this.felixActive = felixActive;
    }

    public boolean isActiveAire() {
        return activeAire;
    }

    public void setActiveAire(boolean activeAire) {
        this.activeAire = activeAire;
    }

    public boolean isEnAire() {
        return enAire;
    }

    public void setEnAire(boolean enAire) {
        this.enAire = enAire;
    }

    public String getEstadoLinea() {
        return estadoLinea;
    }

    public void setEstadoLinea(String estadoLinea) {
        this.estadoLinea = estadoLinea;
    }

    public boolean isSolicitud() {
        return solicitud;
    }

    public void setSolicitud(boolean solicitud) {
        this.solicitud = solicitud;
    }

    public String getTarifaAire() {
        return tarifaAire;
    }

    public void setTarifaAire(String tarifaAire) {
        this.tarifaAire = tarifaAire;
    }

    public String getPPGID() {
        return PPGID;
    }

    public void setPPGID(String pPGID) {
        PPGID = pPGID;
    }

    public String getFelixTemplate() {
        return felixTemplate;
    }

    public void setFelixTemplate(String felixTemplate) {
        this.felixTemplate = felixTemplate;
    }

    public boolean isEnvioSMS() {
        return envioSMS;
    }

    public void setEnvioSMS(boolean envioSMS) {
        this.envioSMS = envioSMS;
    }

    public List<String> getDescuentosTarifarios() {
        return descuentosTarifarios;
    }

    public void setDescuentosTarifarios(List<String> descuentosTarifarios) {
        this.descuentosTarifarios = descuentosTarifarios;
    }

    public GPONONTDTO getOntCalix() {
        return ontCalix;
    }

    public void setOntCalix(GPONONTDTO ontCalix) {
        this.ontCalix = ontCalix;
    }

    public KrillCPEDTO getOntKrill() {
        return ontKrill;
    }

    public void setOntKrill(KrillCPEDTO ontKrill) {
        this.ontKrill = ontKrill;
    }

    public boolean isMostrarEliminarEndPoint() {
        return mostrarEliminarEndPoint;
    }

    public void setMostrarEliminarEndPoint(boolean mostrarEliminarEndPoint) {
        this.mostrarEliminarEndPoint = mostrarEliminarEndPoint;
    }

    public String getTvPlus() {
        return tvPlus;
    }

    public void setTvPlus(String tvPlus) {
        this.tvPlus = tvPlus;
    }

    public Boolean getExisteTVPlus() {
        return existeTVPlus;
    }

    public void setExisteTVPlus(Boolean existeTVPlus) {
        this.existeTVPlus = existeTVPlus;
    }

    public Boolean getActivoTVPlus() {
        return activoTVPlus;
    }

    public void setActivoTVPlus(Boolean activoTVPlus) {
        this.activoTVPlus = activoTVPlus;
    }

    public String getIdTvPlus() {
        return idTvPlus;
    }

    public void setIdTvPlus(String idTvPlus) {
        this.idTvPlus = idTvPlus;
    }

    public String getIdTvPlusExtra() {
        return idTvPlusExtra;
    }

    public void setIdTvPlusExtra(String idTvPlusExtra) {
        this.idTvPlusExtra = idTvPlusExtra;
    }

    public String getTvPlusExtra() {
        return tvPlusExtra;
    }

    public void setTvPlusExtra(String tvPlusExtra) {
        this.tvPlusExtra = tvPlusExtra;
    }

    public String getTvPlusExtraStatus() {
        return tvPlusExtraStatus;
    }

    public void setTvPlusExtraStatus(String tvPlusExtraStatus) {
        this.tvPlusExtraStatus = tvPlusExtraStatus;
    }

    public Boolean getExisteTvPlusExtra() {
        return existeTvPlusExtra;
    }

    public void setExisteTvPlusExtra(Boolean existeTvPlusExtra) {
        this.existeTvPlusExtra = existeTvPlusExtra;
    }

    public Boolean getActivoTvPlusExtra() {
        return activoTvPlusExtra;
    }

    public void setActivoTvPlusExtra(Boolean activoTvPlusExtra) {
        this.activoTvPlusExtra = activoTvPlusExtra;
    }

    public Boolean getOntActiva() {
        return ontActiva;
    }

    public void setOntActiva(Boolean ontActiva) {
        this.ontActiva = ontActiva;
    }

    public String getFelixURLPPG() {
        return felixURLPPG;
    }

    public void setFelixURLPPG(String felixURLPPG) {
        this.felixURLPPG = felixURLPPG;
    }

    public String getTvPlusStatus() {
        return tvPlusStatus;
    }

    public void setTvPlusStatus(String tvPlusStatus) {
        this.tvPlusStatus = tvPlusStatus;
    }

    public boolean isActiveMasMovil() {
        return activeMasMovil;
    }

    public void setActiveMasMovil(boolean activeMasMovil) {
        this.activeMasMovil = activeMasMovil;
    }

    public boolean isEnMasMovil() {
        return enMasMovil;
    }

    public void setEnMasMovil(boolean enMasMovil) {
        this.enMasMovil = enMasMovil;
    }

    public String getRefrenciaClienteMasMovil() {
        return refrenciaClienteMasMovil;
    }

    public void setRefrenciaClienteMasMovil(String refrenciaClienteMasMovil) {
        this.refrenciaClienteMasMovil = refrenciaClienteMasMovil;
    }

    public String getContratoPortabilidad() {
        return contratoPortabilidad;
    }

    public void setContratoPortabilidad(String contratoPortabilidad) {
        this.contratoPortabilidad = contratoPortabilidad;
    }

    public String getNumeroSerieOnt() {
        return numeroSerieOnt;
    }

    public void setNumeroSerieOnt(String numeroSerieOnt) {
        this.numeroSerieOnt = numeroSerieOnt;
    }

    public boolean isZapi() {
        return zapi;
    }

    public void setZapi(boolean zapi) {
        this.zapi = zapi;
    }

    public GolixStatusEnum getGolixProvisionStatus() {
        return golixProvisionStatus;
    }

    public void setGolixProvisionStatus(GolixStatusEnum golixProvisionStatus) {
        this.golixProvisionStatus = golixProvisionStatus;
    }

    public DeviceConfiguration getGolixDeviceConfiguration() {
        return golixDeviceConfiguration;
    }

    public void setGolixDeviceConfiguration(DeviceConfiguration golixDeviceConfiguration) {
        this.golixDeviceConfiguration = golixDeviceConfiguration;
    }

    public Cliente getGolixCliente() {
        return golixCliente;
    }

    public void setGolixCliente(Cliente golixCliente) {
        this.golixCliente = golixCliente;
    }

    public Linea getPtvMovilLinea() {
        return ptvMovilLinea;
    }

    public void setPtvMovilLinea(Linea ptvMovilLinea) {
        this.ptvMovilLinea = ptvMovilLinea;
    }

    public String getTxtStyleClassBaja() {
        return txtStyleClassBaja;
    }

    public void setTxtStyleClassBaja(String txtStyleClassBaja) {
        this.txtStyleClassBaja = txtStyleClassBaja;
    }
}
