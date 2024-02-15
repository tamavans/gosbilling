package es.gossan.gosbilling.integracion.masmovil.bean;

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

import es.gossan.core.bean.BasicBean;
import es.gossan.core.business.exception.BusinessException;
import es.gossan.core.business.exception.RuleException;
import es.gossan.core.jsf.utils.AttributeEnum;
import es.gossan.core.jsf.utils.JSFUtils;
import es.gossan.core.jsf.utils.StaticRed;
import es.gossan.core.utils.FinalKeyPropertiesEnum;
import es.gossan.core.utils.UtilsMessagesEnum;
import es.gossan.gosbilling.integracion.masmovil.IMasMovilBusiness;
import es.gossan.services.dto.telefonia.movil.BonoDTO;
import es.gossan.services.dto.telefonia.movil.LineaTelefonicaDTO;
import es.gossan.services.dto.telefonia.movil.TarifaTelefoniaDTO;

public class MasMovilUpdateLineBean extends BasicBean {

    /**
     * serial uid
     */
    private static final long serialVersionUID = 7562129199145971777L;

    private static final Logger logger = Logger.getLogger(MasMovilUpdateLineBean.class);

    private IMasMovilBusiness masMovilBusiness;

    private LineaTelefonicaDTO dto = null;
    private Date fechaCambio;
    private String codTarifa;
    private String[] bonosDAT;
    private String[] bonosOPC;
    private String[] bonosComp;
    private String[] bonosVOZ;
    private String[] bonosSMS;

    // campos de seleccion
    private List<SelectItem> listaTarifas = null;
    private List<SelectItem> listaBonos = null;
    private List<SelectItem> listaBonosDatos = null;
    private List<SelectItem> listaBonosVoz = null;
    private List<SelectItem> listaBonosSMS = null;
    private List<SelectItem> listaBonosOpc = null;
    private List<SelectItem> listaBonosComp = null;

    private String refCliente;
    private String codCliente;
    private String codAbonado;
    private String msisdn;

    // cache para cargar los bonos correspondientes a las tarifas
    private Map<String, TarifaTelefoniaDTO> maptarifas = null;

    @Override
    public void init() {
        try {
            refCliente = JSFUtils.instance.getParameter(AttributeEnum.ID.name().toLowerCase());
            codCliente = JSFUtils.instance.getParameter(AttributeEnum.COD_CLIENTE.name().toLowerCase());
            codAbonado = JSFUtils.instance.getParameter(AttributeEnum.COD_ABONADO.name().toLowerCase());
            msisdn = JSFUtils.instance.getParameter(AttributeEnum.TELEFONO.name().toLowerCase());

            fechaCambio = new Date();

            LineaTelefonicaDTO filter = new LineaTelefonicaDTO();
            filter.setReferenciaCliente(refCliente);
            filter.setTelefono(msisdn);
            List<LineaTelefonicaDTO> list = masMovilBusiness.findLine(filter);
            filter = null;

            if (list != null && !list.isEmpty()) {
                // 1 recuperamos tarifas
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
                }

                dto = list.get(0);
                codTarifa = dto.getSiglaTarifa();

                if (!maptarifas.containsKey(codTarifa)) {
                    TarifaTelefoniaDTO titem = new TarifaTelefoniaDTO();
                    titem.setNombreTarifa(dto.getSiglaTarifa());
                    titem.setDescripcion(dto.getSiglaTarifa());
                    titem.setBonosDefecto(new ArrayList<>());
                    if (dto.getBonos() != null && !dto.getBonos().isEmpty()) {
                        titem.setBonosDefecto(dto.getBonos());
                    }
                    maptarifas.put(codTarifa, titem);
                    listaTarifas.add(0, new SelectItem(dto.getSiglaTarifa(), dto.getSiglaTarifa()));
                }

                if (dto.getBonos() != null && !dto.getBonos().isEmpty()) {
                    List<String> sbonos = new ArrayList<>();
                    for (BonoDTO item : dto.getBonos())
                        sbonos.add(item.getId());
                    handleBonos(sbonos);
                } else {
                    handleBonos();
                }

            }
        } catch (BusinessException e) {
            logger.error(e.getMessage(), e);
            FacesContext.getCurrentInstance().addMessage(null,
                    new FacesMessage(FacesMessage.SEVERITY_ERROR, StringUtils.EMPTY, UtilsMessagesEnum.instance.getError(e.getMessage())));
        } catch (RuleException e) {
            logger.debug(e.getMessage(), e);
            FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY, e.getMessage()));
        }
    }

    public void handleBonos() {
        handleBonos(null);
    }

    public void handleBonos(List<String> preSelect) {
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
                List<String> selected = new ArrayList<String>();
                for (BonoDTO bono : tarifa.getBonosDAT()) {
                    listaBonosDatos.add(new SelectItem(bono.getId(), bono.getNombre()));
                    if (preSelect != null && preSelect.contains(bono.getId()))
                        selected.add(bono.getId());
                }
                if (!selected.isEmpty())
                    bonosDAT = selected.toArray(new String[] {});
            }

            if (tarifa.getBonosVoz() != null && !tarifa.getBonosVoz().isEmpty()) {
                List<String> selected = new ArrayList<String>();
                for (BonoDTO bono : tarifa.getBonosVoz()) {
                    listaBonosVoz.add(new SelectItem(bono.getId(), bono.getNombre()));
                    if (preSelect != null && preSelect.contains(bono.getId()))
                        selected.add(bono.getId());
                }
                if (!selected.isEmpty())
                    bonosVOZ = selected.toArray(new String[] {});
            }

            if (tarifa.getBonosSMS() != null && !tarifa.getBonosSMS().isEmpty()) {
                List<String> selected = new ArrayList<String>();
                for (BonoDTO bono : tarifa.getBonosSMS()) {
                    listaBonosSMS.add(new SelectItem(bono.getId(), bono.getNombre()));
                    if (preSelect != null && preSelect.contains(bono.getId()))
                        selected.add(bono.getId());
                }
                if (!selected.isEmpty())
                    bonosSMS = selected.toArray(new String[] {});
            }

            if (tarifa.getBonosOpcionales() != null && !tarifa.getBonosOpcionales().isEmpty()) {
                List<String> selected = new ArrayList<String>();
                for (BonoDTO bono : tarifa.getBonosOpcionales()) {
                    listaBonosOpc.add(new SelectItem(bono.getId(), bono.getNombre()));
                    if (preSelect != null && preSelect.contains(bono.getId()))
                        selected.add(bono.getId());
                }
                if (!selected.isEmpty())
                    bonosOPC = selected.toArray(new String[] {});
            }

            if (tarifa.getBonosComp() != null && !tarifa.getBonosComp().isEmpty()) {
                List<String> selected = new ArrayList<String>();
                for (BonoDTO bono : tarifa.getBonosComp()) {
                    listaBonosComp.add(new SelectItem(bono.getId(), bono.getNombre()));
                    if (preSelect != null && preSelect.contains(bono.getId()))
                        selected.add(bono.getId());
                }
                if (!selected.isEmpty())
                    bonosComp = selected.toArray(new String[] {});
            }
        }
    }

    public String volver() {
        return StaticRed.SERVICIOS_CLIENTE + StaticRed.JSF_STATIC_REDIRECT + AttributeEnum.COD_CLIENTE.name().toLowerCase() + "=" + codCliente;
    }

    private boolean validarLinea() {
        boolean ok = true;

        if (StringUtils.isBlank(codTarifa) || !maptarifas.containsKey(codTarifa)) {
            ok = false;
            FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_ERROR, StringUtils.EMPTY,
                    UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.BUSINESS_MASMOVIL_ALTA_LINEA_TARIFA_REQUIRED)));
        }

        return ok;
    }

    public String update() {
        String outcome = null;
        if (validarLinea()) {
            try {
                LineaTelefonicaDTO linea = new LineaTelefonicaDTO();
                linea.setSiglaTarifa(codTarifa);
                linea.setBonos(new ArrayList<BonoDTO>());
                linea.setReferenciaCliente(refCliente);
                linea.setTelefono(dto.getTelefono());
                linea.setFecIntro(fechaCambio);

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
                if (bonosComp != null && bonosComp.length > 0) {
                    for (String id : bonosComp)
                        linea.getBonos().add(new BonoDTO(id, null));
                }
                masMovilBusiness.updateLine(linea);

                outcome = new StringBuilder(StaticRed.EDITAR_ABONADO).append(StaticRed.JSF_STATIC_REDIRECT)
                        .append(AttributeEnum.ID.name().toLowerCase()).append("=").append(codAbonado).toString();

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

    public IMasMovilBusiness getMasMovilBusiness() {
        return masMovilBusiness;
    }

    public void setMasMovilBusiness(IMasMovilBusiness masMovilBusiness) {
        this.masMovilBusiness = masMovilBusiness;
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

    public String[] getBonosOPC() {
        return bonosOPC;
    }

    public void setBonosOPC(String[] bonosOPC) {
        this.bonosOPC = bonosOPC;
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

    public List<SelectItem> getListaBonosOpc() {
        return listaBonosOpc;
    }

    public void setListaBonosOpc(List<SelectItem> listaBonosOpc) {
        this.listaBonosOpc = listaBonosOpc;
    }

    public Map<String, TarifaTelefoniaDTO> getMaptarifas() {
        return maptarifas;
    }

    public void setMaptarifas(Map<String, TarifaTelefoniaDTO> maptarifas) {
        this.maptarifas = maptarifas;
    }

    public Date getFechaCambio() {
        return fechaCambio;
    }

    public void setFechaCambio(Date fechaCambio) {
        this.fechaCambio = fechaCambio;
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
