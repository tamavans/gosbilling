package es.gossan.gosbilling.integracion.masmovil.bean;

import java.net.URLEncoder;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import jakarta.faces.application.FacesMessage;
import jakarta.faces.context.FacesContext;
import jakarta.faces.model.SelectItem;

import org.apache.commons.lang3.StringUtils;
import org.apache.log4j.Logger;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;

import es.gossan.core.bean.BasicBean;
import es.gossan.core.business.exception.BusinessException;
import es.gossan.core.business.exception.RuleException;
import es.gossan.core.jsf.utils.AttributeEnum;
import es.gossan.core.jsf.utils.JSFUtils;
import es.gossan.core.jsf.utils.StaticRed;
import es.gossan.core.utils.FinalKeyPropertiesEnum;
import es.gossan.core.utils.UtilsMessagesEnum;
import es.gossan.gosbilling.abonado.cc.business.IAbonadosCCBusiness;
import es.gossan.gosbilling.abonado.cc.dto.AbonadosCCDTO;
import es.gossan.gosbilling.clientes.cc.business.IClienteCCBusiness;
import es.gossan.gosbilling.clientes.cc.dto.ClienteCCDTO;
import es.gossan.gosbilling.clientes.cc.dto.DireccionClienteCCDTO;
import es.gossan.gosbilling.direccion.cc.constantes.TipoDireccionEnum;
import es.gossan.gosbilling.facturas.bi.dto.CiclosBIDTO;
import es.gossan.gosbilling.integracion.masmovil.IMasMovilBusiness;
import es.gossan.gosbilling.param.gs.business.IParamGSBusiness;
import es.gossan.gosbilling.param.gs.dto.FinalParamGSEnum;
import es.gossan.gosbilling.param.gs.dto.ParamGSDTO;
import es.gossan.gosbilling.provision.pr.bean.ProvisionEnum;
import es.gossan.gosbilling.provision.pr.bean.TipoAccionProgramada;
import es.gossan.gosbilling.provision.pr.business.IAccionesProgramadasPRBusiness;
import es.gossan.gosbilling.provision.pr.dto.AccionesProgramadasPRDTO;
import es.gossan.services.dto.telefonia.movil.BonoDTO;
import es.gossan.services.dto.telefonia.movil.LineaTelefonicaDTO;
import es.gossan.services.dto.telefonia.movil.TarifaTelefoniaDTO;

public class MasMovilNewLineBean extends BasicBean {

    private static final long serialVersionUID = -6031820362994614792L;
    private static final Logger logger = Logger.getLogger(MasMovilNewLineBean.class);

    private IMasMovilBusiness masMovilBusiness;
    private IAbonadosCCBusiness abonadosCCBusiness;
    private IClienteCCBusiness clienteCCBusiness;
    private IParamGSBusiness paramGSBusiness;
    private IAccionesProgramadasPRBusiness accionesProgramadasPRBusiness;

    private String refCliente = null;
    private ClienteCCDTO cliente = null;

    // datos para el alta de linea
    private String iccid;
    private String codTarifa;
    private String[] bonosDAT;
    private String[] bonosOPC;
    private String[] bonosVOZ;
    private String[] bonosSMS;
    private String[] bonosComp;

    // campos de seleccion
    private List<SelectItem> listaTarifas = null;
    private List<SelectItem> listaBonos = null;
    private List<SelectItem> listaBonosDatos = null;
    private List<SelectItem> listaBonosVoz = null;
    private List<SelectItem> listaBonosSMS = null;
    private List<SelectItem> listaBonosOpc = null;
    private List<SelectItem> listaBonosComp = null;

    // cache para cargar los bonos correspondientes a las tarifas
    private Map<String, TarifaTelefoniaDTO> maptarifas = null;

    @Override
    public void init() {
        refCliente = JSFUtils.instance.getParameter(AttributeEnum.ID.name().toLowerCase());
        try {
            Long codCliente = Long.parseLong(JSFUtils.instance.getParameter(AttributeEnum.COD_CLIENTE.name().toLowerCase()));
            cliente = clienteCCBusiness.findById(new ClienteCCDTO(codCliente));
        } catch (Exception ex) {
            cliente = null;
            logger.error(ex.getMessage(), ex);
        }

        if (!StringUtils.isBlank(refCliente) && cliente != null) {
            try {
                List<TarifaTelefoniaDTO> mmtarifas = masMovilBusiness.productos(refCliente, false);
                if (mmtarifas != null && !mmtarifas.isEmpty()) {
                    maptarifas = new HashMap<>();
                    Collections.sort(mmtarifas, new Comparator<TarifaTelefoniaDTO>() {

                        @Override
                        public int compare(TarifaTelefoniaDTO o1, TarifaTelefoniaDTO o2) {
                            if (o1 != o2) {
                                // nunca deben ser nulos ni el objeto ni el nombre de la tarifa.
                                return o1.getDescripcion().compareTo(o2.getDescripcion());
                            }
                            return 0;
                        }
                    });
                    listaTarifas = new ArrayList<>();
                    for (TarifaTelefoniaDTO item : mmtarifas) {
                        maptarifas.put(item.getNombreTarifa(), item);
                        listaTarifas.add(new SelectItem(item.getNombreTarifa(), item.getDescripcion()));
                    }
                    codTarifa = mmtarifas.get(0).getNombreTarifa();
                    handleBonos();
                }
            } catch (RuleException e) {
                logger.error(e.getMessage(), e);
                FacesContext.getCurrentInstance().addMessage(null,
                        new FacesMessage(FacesMessage.SEVERITY_ERROR, StringUtils.EMPTY, UtilsMessagesEnum.instance.getError(e.getMessage())));
            } catch (BusinessException e) {
                logger.debug(e.getMessage(), e);
                FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY, e.getMessage()));

            }
        }
    }

    public void handleBonos() {
        listaBonos = null;
        listaBonosDatos = null;
        listaBonosVoz = null;
        listaBonosSMS = null;
        listaBonosOpc = null;
        listaBonosComp = null;

        bonosDAT = new String[] {};
        bonosVOZ = new String[] {};
        bonosSMS = new String[] {};
        bonosOPC = new String[] {};
        bonosComp = new String[] {};

        if (!StringUtils.isBlank(codTarifa) && maptarifas != null && maptarifas.containsKey(codTarifa)) {
            TarifaTelefoniaDTO tarifa = maptarifas.get(codTarifa);
            listaBonos = new ArrayList<>();
            listaBonosDatos = new ArrayList<>();
            listaBonosVoz = new ArrayList<>();
            listaBonosSMS = new ArrayList<>();
            listaBonosOpc = new ArrayList<>();
            listaBonosComp = new ArrayList<>();

            if (tarifa.getBonosDefecto() != null && !tarifa.getBonosDefecto().isEmpty()) {
                for (BonoDTO bono : tarifa.getBonosDefecto())
                    listaBonos.add(new SelectItem(bono.getId(), bono.getNombre()));
            }

            if (tarifa.getBonosDAT() != null && !tarifa.getBonosDAT().isEmpty()) {
                for (BonoDTO bono : tarifa.getBonosDAT())
                    listaBonosDatos.add(new SelectItem(bono.getId(), bono.getNombre()));
            }

            if (tarifa.getBonosVoz() != null && !tarifa.getBonosVoz().isEmpty()) {
                for (BonoDTO bono : tarifa.getBonosVoz())
                    listaBonosVoz.add(new SelectItem(bono.getId(), bono.getNombre()));
            }

            if (tarifa.getBonosSMS() != null && !tarifa.getBonosSMS().isEmpty()) {
                for (BonoDTO bono : tarifa.getBonosSMS())
                    listaBonosSMS.add(new SelectItem(bono.getId(), bono.getNombre()));
            }

            if (tarifa.getBonosOpcionales() != null && !tarifa.getBonosOpcionales().isEmpty()) {
                for (BonoDTO bono : tarifa.getBonosOpcionales())
                    listaBonosOpc.add(new SelectItem(bono.getId(), bono.getNombre()));
            }

            if (tarifa.getBonosComp() != null && !tarifa.getBonosComp().isEmpty()) {
                for (BonoDTO bono : tarifa.getBonosComp())
                    listaBonosComp.add(new SelectItem(bono.getId(), bono.getNombre()));
            }
        }
    }

    private boolean validarLinea() {
        boolean ok = true;

        if (StringUtils.isBlank(iccid) || iccid.length() > 30) {
            ok = false;
            FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_ERROR, StringUtils.EMPTY,
                    UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.BUSINESS_MASMOVIL_ALTA_LINEA_ICCID_REQUIRED)));
        }

        if (StringUtils.isBlank(codTarifa) || !maptarifas.containsKey(codTarifa)) {
            ok = false;
            FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_ERROR, StringUtils.EMPTY,
                    UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.BUSINESS_MASMOVIL_ALTA_LINEA_TARIFA_REQUIRED)));
        }

        return ok;
    }

    public String altaLinea() {
        String outcome = null;
        if (validarLinea()) {
            try {
                LineaTelefonicaDTO lineaCreada = null;
                LineaTelefonicaDTO linea = new LineaTelefonicaDTO();
                linea.setIcc(iccid);
                linea.setSiglaTarifa(codTarifa);
                linea.setBonos(new ArrayList<BonoDTO>());
                linea.setReferenciaCliente(refCliente);

                if (listaBonos != null && !listaBonos.isEmpty()) {
                    for (SelectItem item : listaBonos) {
                        linea.getBonos().add(new BonoDTO(String.valueOf(item.getValue()), item.getLabel()));
                    }
                }

                if (bonosDAT != null && bonosDAT.length > 0) {
                    for (String id : bonosDAT)
                        linea.getBonos().add(new BonoDTO(id, null));
                }
                if (bonosVOZ != null && bonosVOZ.length > 0) {
                    for (String id : bonosVOZ)
                        linea.getBonos().add(new BonoDTO(id, null));
                }
                if (bonosSMS != null && bonosSMS.length > 0) {
                    for (String id : bonosSMS)
                        linea.getBonos().add(new BonoDTO(id, null));
                }
                if (bonosOPC != null && bonosOPC.length > 0) {
                    for (String id : bonosOPC)
                        linea.getBonos().add(new BonoDTO(id, null));
                }
                masMovilBusiness.createNewLine(linea);

                try {
                    LineaTelefonicaDTO filtro = new LineaTelefonicaDTO();
                    filtro.setReferenciaCliente(refCliente);
                    filtro.setIcc(iccid);
                    List<LineaTelefonicaDTO> lineasActivas = masMovilBusiness.findLine(filtro);
                    filtro = null;
                    if (lineasActivas != null && lineasActivas.isEmpty()) {
                        lineaCreada = lineasActivas.get(0);
                    }
                } catch (Exception ex) {
                    logger.error(ex.getMessage(), ex);
                }

                AbonadosCCDTO abonado = new AbonadosCCDTO();

                abonado.setCliente(cliente);
                if (cliente.getDirecciones() != null)
                    for (DireccionClienteCCDTO d : cliente.getDirecciones()) {
                        if (d.getDireccion() != null && d.getDireccion().getTipoDireccion() != null
                                && d.getDireccion().getTipoDireccion().getId().longValue() == TipoDireccionEnum.INSTALACION.getValor())
                            abonado.setDireccion(d.getDireccion());
                    }

                if (lineaCreada == null) {
                    abonado.setTxtTerminal("ICCID#" + linea.getIcc());
                    abonado.setTxtAlias(UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.BUSINESS_MASMOVIL_ALTA_LINEA_ABONADO_OBS));
                } else {
                    abonado.setTxtTerminal(lineaCreada.getTelefono());
                    abonado.setTxtAlias("ICCID#" + linea.getIcc());
                }
                abonado.setFecInstalacion(new Date());

                abonado.setCiclo(new CiclosBIDTO());
                ParamGSDTO param = paramGSBusiness.obtenerParametro(FinalParamGSEnum.AIRE_CICLO_ABONADO);
                if (param != null && !StringUtils.isBlank(param.getValor())) {
                    try {
                        abonado.getCiclo().setId(Long.parseLong(param.getValor()));
                    } catch (Exception ex1) {
                        abonado.getCiclo().setId(1l);
                    }
                } else {
                    abonado.getCiclo().setId(1l);
                }

                abonado.setCodProvision(ProvisionEnum.MASMOVIL.getValue());
                abonadosCCBusiness.create(abonado);

                if (lineaCreada == null) {
                    AccionesProgramadasPRDTO task = new AccionesProgramadasPRDTO();
                    task.setCodProvision(ProvisionEnum.MASMOVIL.getValue());
                    task.setFecIntro(new Date());
                    task.setFecEjecucion(new Date());
                    task.setIndAccion(TipoAccionProgramada.POST_ALTA.getId());
                    try {
                        Map<String, String> data = new HashMap<>();
                        data.put(MMDataAttributes.COD_CLIENTE.name(), String.valueOf(cliente.getId()));
                        data.put(MMDataAttributes.COD_ABONADO.name(), String.valueOf(abonado.getId()));
                        data.put(MMDataAttributes.ICCID.name(), iccid);
                        data.put(MMDataAttributes.REF_CLIENTE.name(), refCliente);
                        ObjectMapper mapper = new ObjectMapper();
                        mapper.setSerializationInclusion(JsonInclude.Include.NON_NULL);
                        task.setTxtRequest(mapper.writeValueAsString(data));
                        accionesProgramadasPRBusiness.create(task);
                    } catch (JsonProcessingException e) {
                        logger.error(e.getMessage());
                    }
                }

                try {
                    outcome = new StringBuilder(StaticRed.MASMOVIL_QUERY_NEW_LINE).append(StaticRed.JSF_STATIC_REDIRECT)
                            .append(AttributeEnum.COD_CLIENTE.name().toLowerCase()).append("=").append(cliente.getId()).append(StaticRed.AND)
                            .append(AttributeEnum.COD_ABONADO.name().toLowerCase()).append("=").append(abonado.getId()).append(StaticRed.AND)
                            .append(AttributeEnum.ID.name().toLowerCase()).append("=").append(URLEncoder.encode(refCliente, "UTF-8"))
                            .append(StaticRed.AND).append(AttributeEnum.ICCID.name().toLowerCase()).append("=")
                            .append(URLEncoder.encode(iccid, "UTF-8")).toString();
                } catch (Exception ex) {
                    logger.error(ex.getMessage(), ex);
                    outcome = StaticRed.EDITAR_ABONADO + "?faces-redirect=true&amp;id=" + String.valueOf(abonado.getId());
                }

            } catch (RuleException e) {
                logger.error(e.getMessage(), e);
                FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_ERROR, StringUtils.EMPTY, e.getMessage()));
            } catch (BusinessException e) {
                logger.debug(e.getMessage(), e);
                FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY, e.getMessage()));

            }
        }
        return outcome;
    }

    public String volver() {
        return StaticRed.SERVICIOS_CLIENTE + StaticRed.JSF_STATIC_REDIRECT + AttributeEnum.COD_CLIENTE.name().toLowerCase() + "="
                + String.valueOf(cliente.getId());
    }

    public IMasMovilBusiness getMasMovilBusiness() {
        return masMovilBusiness;
    }

    public void setMasMovilBusiness(IMasMovilBusiness masMovilBusiness) {
        this.masMovilBusiness = masMovilBusiness;
    }

    public IAbonadosCCBusiness getAbonadosCCBusiness() {
        return abonadosCCBusiness;
    }

    public void setAbonadosCCBusiness(IAbonadosCCBusiness abonadosCCBusiness) {
        this.abonadosCCBusiness = abonadosCCBusiness;
    }

    public IClienteCCBusiness getClienteCCBusiness() {
        return clienteCCBusiness;
    }

    public void setClienteCCBusiness(IClienteCCBusiness clienteCCBusiness) {
        this.clienteCCBusiness = clienteCCBusiness;
    }

    public IParamGSBusiness getParamGSBusiness() {
        return paramGSBusiness;
    }

    public void setParamGSBusiness(IParamGSBusiness paramGSBusiness) {
        this.paramGSBusiness = paramGSBusiness;
    }

    public String getRefCliente() {
        return refCliente;
    }

    public void setRefCliente(String refCliente) {
        this.refCliente = refCliente;
    }

    public ClienteCCDTO getCliente() {
        return cliente;
    }

    public void setCliente(ClienteCCDTO cliente) {
        this.cliente = cliente;
    }

    public String getIccid() {
        return iccid;
    }

    public void setIccid(String iccid) {
        this.iccid = iccid;
    }

    public String getCodTarifa() {
        return codTarifa;
    }

    public void setCodTarifa(String codTarifa) {
        this.codTarifa = codTarifa;
    }

    public String[] getBonosDAT() {
        return bonosDAT;
    }

    public void setBonosDAT(String[] bonosDAT) {
        this.bonosDAT = bonosDAT;
    }

    public String[] getBonosVOZ() {
        return bonosVOZ;
    }

    public void setBonosVOZ(String[] bonosVOZ) {
        this.bonosVOZ = bonosVOZ;
    }

    public String[] getBonosSMS() {
        return bonosSMS;
    }

    public void setBonosSMS(String[] bonosSMS) {
        this.bonosSMS = bonosSMS;
    }

    public List<SelectItem> getListaTarifas() {
        return listaTarifas;
    }

    public void setListaTarifas(List<SelectItem> listaTarifas) {
        this.listaTarifas = listaTarifas;
    }

    public List<SelectItem> getListaBonos() {
        return listaBonos;
    }

    public void setListaBonos(List<SelectItem> listaBonos) {
        this.listaBonos = listaBonos;
    }

    public List<SelectItem> getListaBonosDatos() {
        return listaBonosDatos;
    }

    public void setListaBonosDatos(List<SelectItem> listaBonosDatos) {
        this.listaBonosDatos = listaBonosDatos;
    }

    public List<SelectItem> getListaBonosVoz() {
        return listaBonosVoz;
    }

    public void setListaBonosVoz(List<SelectItem> listaBonosVoz) {
        this.listaBonosVoz = listaBonosVoz;
    }

    public List<SelectItem> getListaBonosSMS() {
        return listaBonosSMS;
    }

    public void setListaBonosSMS(List<SelectItem> listaBonosSMS) {
        this.listaBonosSMS = listaBonosSMS;
    }

    public Map<String, TarifaTelefoniaDTO> getMaptarifas() {
        return maptarifas;
    }

    public void setMaptarifas(Map<String, TarifaTelefoniaDTO> maptarifas) {
        this.maptarifas = maptarifas;
    }

    public List<SelectItem> getListaBonosOpc() {
        return listaBonosOpc;
    }

    public void setListaBonosOpc(List<SelectItem> listaBonosOpc) {
        this.listaBonosOpc = listaBonosOpc;
    }

    public String[] getBonosOPC() {
        return bonosOPC;
    }

    public void setBonosOPC(String[] bonosOPC) {
        this.bonosOPC = bonosOPC;
    }

    public IAccionesProgramadasPRBusiness getAccionesProgramadasPRBusiness() {
        return accionesProgramadasPRBusiness;
    }

    public void setAccionesProgramadasPRBusiness(IAccionesProgramadasPRBusiness accionesProgramadasPRBusiness) {
        this.accionesProgramadasPRBusiness = accionesProgramadasPRBusiness;
    }

    public String[] getBonosComp() {
        return bonosComp;
    }

    public void setBonosComp(String[] bonosComp) {
        this.bonosComp = bonosComp;
    }

    public List<SelectItem> getListaBonosComp() {
        return listaBonosComp;
    }

    public void setListaBonosComp(List<SelectItem> listaBonosComp) {
        this.listaBonosComp = listaBonosComp;
    }

}
