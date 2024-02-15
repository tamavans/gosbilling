package es.gossan.gosbilling.abonado.cc.business;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.apache.commons.lang3.StringUtils;
import org.apache.log4j.Logger;

import es.gossan.core.business.exception.BusinessException;
import es.gossan.core.business.exception.RuleException;
import es.gossan.core.jsf.utils.AttributeEnum;
import es.gossan.core.jsf.utils.JSFUtils;
import es.gossan.core.jsf.utils.StaticRed;
import es.gossan.core.utils.FinalKeyPropertiesEnum;
import es.gossan.core.utils.UtilsMessagesEnum;
import es.gossan.gosbilling.abonado.cc.dto.AbonadosCCDTO;
import es.gossan.gosbilling.clientes.cc.business.IClienteCCBusiness;
import es.gossan.gosbilling.clientes.cc.dto.ClienteCCDTO;
import es.gossan.gosbilling.clientes.cc.dto.DireccionClienteCCDTO;
import es.gossan.gosbilling.direccion.cc.constantes.TipoDireccionEnum;
import es.gossan.gosbilling.facturas.bi.dto.CiclosBIDTO;
import es.gossan.gosbilling.integracion.telefonia.IAireBusiness;
import es.gossan.gosbilling.param.gs.business.IParamGSBusiness;
import es.gossan.gosbilling.param.gs.dto.FinalParamGSEnum;
import es.gossan.gosbilling.param.gs.dto.ParamGSDTO;
import es.gossan.services.dto.telefonia.movil.BonoDTO;
import es.gossan.services.dto.telefonia.movil.CodDescDTO;
import es.gossan.services.dto.telefonia.movil.ErrorDTO;
import es.gossan.services.dto.telefonia.movil.LineaTelefonicaDTO;
import es.gossan.services.dto.telefonia.movil.LineaTelefonicaDTO.TIPO_ALTA;
import es.gossan.services.dto.telefonia.movil.TarifaTelefoniaDTO;
import es.gossan.services.dto.telefonia.movil.TipoBonoEnum;
import es.gossan.services.dto.telefonia.movil.TipoClienteAire;
import jakarta.faces.application.FacesMessage;
import jakarta.faces.context.FacesContext;
import jakarta.faces.model.SelectItem;

public class ManagerLineaAireBean {

    private static final Logger logger = Logger.getLogger(ManagerLineaAireBean.class);

    private IClienteCCBusiness clienteCCBusiness;
    private IAbonadosCCBusiness abonadosCCBusiness;
    private IParamGSBusiness paramGSBusiness;
    private IAireBusiness aireBusiness;

    private final String MODALIDAD_CONTRATO_PREPAGO_ID = "prepago";

    private LineaTelefonicaDTO dto;
    private String tipoAlta;

    private List<SelectItem> tarifas = null;
    private List<SelectItem> suscriberType = null;
    private List<SelectItem> modalidadPago = null;
    // private List<SelectItem> tipo = null;

    // bonos
    private Map<String, Map<String, List<BonoDTO>>> cacheBonos = null;
    private String tarifaBonos = null;
    private List<SelectItem> tipoBono = null;
    private List<SelectItem> telefonos = null;

    private List<BonoDTO> bonosVoz = null;
    private List<BonoDTO> bonosDatos = null;
    private List<BonoDTO> bonosNac = null;
    private List<BonoDTO> bonosInt = null;
    private List<BonoDTO> bonosOnnet = null;
    private String[] selectedbonosVoz = null;
    private String[] selectedbonosDatos = null;
    private String[] selectedbonosNac = null;
    private String[] selectedbonosInt = null;
    private String[] selectedbonosOnnet = null;

    private ClienteCCDTO cliente = null;
    private Long codCliente = null;
    private boolean modificarLinea = false;

    public ManagerLineaAireBean() {
    }

    public void init() {
        try {

            modificarLinea = false;

            Long codAbonado = null;
            try {
                codCliente = Long.parseLong(StringUtils.trim(JSFUtils.instance.getParameter(AttributeEnum.COD_CLIENTE.name().toLowerCase())));
            } catch (Exception ex) {
                codCliente = null;
            }

            try {
                codAbonado = Long.parseLong(StringUtils.trim(JSFUtils.instance.getParameter(AttributeEnum.COD_ABONADO.name().toLowerCase())));
            } catch (Exception ex) {
                codAbonado = null;
            }

            if (codCliente != null) {
                cliente = clienteCCBusiness.findById(new ClienteCCDTO(codCliente));
                AbonadosCCDTO abonado = null;
                if (codAbonado != null)
                    abonado = abonadosCCBusiness.findById(new AbonadosCCDTO(codAbonado).setClienteObject(cliente));

                if (cliente != null) {

                    cacheBonos = new HashMap<>();

                    if (abonado != null) {
                        abonado.setCliente(cliente);
                        // actualmente no soporta la edición de línea, cuando esté habrá que discriminar entre solicitudes canceladas y solicitud/
                        // alta confirmada
                        // dto = aireBusiness.consultaLinea(abonado);
                    }

                    if (dto != null) {
                        modificarLinea = true;
                        try {
                            dto.setSuscriberType(TipoClienteAire.inverse(Integer.parseInt(dto.getSuscriberType())).name());
                        } catch (Exception ex) {
                            logger.error(ex.getMessage(), ex);
                            dto.setSuscriberType(null);
                        }

                        List<TarifaTelefoniaDTO> tarif = aireBusiness.obtenerTarifas();
                        tarifas = new ArrayList<>();
                        if (tarif != null && !tarif.isEmpty()) {
                            for (TarifaTelefoniaDTO ele : tarif) {
                                if (StringUtils.equalsIgnoreCase("ON", ele.getEstado())
                                        || StringUtils.equalsIgnoreCase(dto.getSiglaTarifa(), ele.getSiglas()))
                                    tarifas.add(new SelectItem(ele.getSiglas(), ele.getNombreTarifa()));
                            }
                        }
                        if (dto.getTarifas() != null && !dto.getTarifas().isEmpty()) {
                            dto.setSiglaTarifa(dto.getTarifas().get(0).getSiglas());
                        }

                        handleTarifa();
                        if (dto.getBonosDatos() != null && !dto.getBonosDatos().isEmpty()) {
                            List<String> bonos = new ArrayList<>();
                            for (BonoDTO b : dto.getBonosDatos()) {
                                bonos.add(b.getId());
                            }
                            selectedbonosDatos = bonos.toArray(new String[] {});
                        }
                        if (dto.getBonosVoz() != null && !dto.getBonosVoz().isEmpty()) {
                            Map<String, List<String>> mbonos = new HashMap<>();
                            List<String> bonos = null;
                            for (BonoDTO b : dto.getBonosDatos()) {
                                if (mbonos.containsKey(b.getTipoBono())) {
                                    bonos = mbonos.get(b.getTipoBono());
                                } else {
                                    bonos = new ArrayList<>();
                                    mbonos.put(b.getTipoBono(), bonos);
                                }
                                bonos.add(b.getId());
                            }

                            bonos = mbonos.get(TipoBonoEnum.VOZ.name());
                            if (bonos != null && !bonos.isEmpty()) {
                                selectedbonosVoz = bonos.toArray(new String[] {});
                            }

                            bonos = mbonos.get(TipoBonoEnum.INT.name());
                            if (bonos != null && !bonos.isEmpty()) {
                                selectedbonosInt = bonos.toArray(new String[] {});
                            }

                            bonos = mbonos.get(TipoBonoEnum.NAC.name());
                            if (bonos != null && !bonos.isEmpty()) {
                                selectedbonosNac = bonos.toArray(new String[] {});
                            }

                            bonos = mbonos.get(TipoBonoEnum.ONNET.name());
                            if (bonos != null && !bonos.isEmpty()) {
                                selectedbonosOnnet = bonos.toArray(new String[] {});
                            }
                        }
                    } else {
                        dto = new LineaTelefonicaDTO();
                        dto.setTipoAlta(TIPO_ALTA.ALTA);

                        if (abonado != null) {
                            dto.setTelefono(StringUtils.trim(abonado.getTxtTerminal()));
                            dto.setTipoAlta(TIPO_ALTA.PORTABILIDAD);
                        } else {
                            telefonos = new ArrayList<>();
                            List<CodDescDTO> auxl = aireBusiness.obtenerReservaTelefonos();
                            for (CodDescDTO c : auxl) {
                                if (StringUtils.equalsIgnoreCase("codigo_reserva", c.getId())) {
                                    dto.setCodigoReserva(Integer.parseInt(c.getDesc()));
                                } else {
                                    telefonos.add(new SelectItem(c.getDesc(), StringUtils.trim(c.getDesc())));
                                }
                            }

                        }
                        tipoAlta = dto.getTipoAlta().name();

                        dto.setFiscalId(cliente.getTxtIndfiscal());
                        dto.setNif(cliente.getTxtIndfiscal());

                        ParamGSDTO param = paramGSBusiness
                                .obtenerParametro(FinalParamGSEnum.AIRE_CAT_CLIENTE + "_" + String.valueOf(cliente.getCatCliente().getId()));
                        if (param != null && !StringUtils.isBlank(param.getValor())) {
                            try {
                                dto.setSuscriberType(param.getValor());
                            } catch (Exception ex) {
                                dto.setSuscriberType(String.valueOf(TipoClienteAire.RESIDENCIAL.getValue()));
                            }
                        } else {
                            dto.setSuscriberType(String.valueOf(TipoClienteAire.RESIDENCIAL.getValue()));
                        }
                        param = null;

                        List<CodDescDTO> listAux = aireBusiness.obtenerTipoCliente();
                        if (listAux != null && !listAux.isEmpty()) {
                            suscriberType = new ArrayList<>();
                            for (CodDescDTO ele : listAux) {
                                suscriberType.add(new SelectItem(ele.getId(), ele.getDesc()));
                            }
                        }

                        listAux = aireBusiness.obtenerModalidadContrato();
                        if (listAux != null && !listAux.isEmpty()) {
                            modalidadPago = new ArrayList<>();
                            for (CodDescDTO ele : listAux) {
                                if (StringUtils.isBlank(dto.getModalidadActual()))
                                    dto.setModalidadActual(ele.getId());
                                modalidadPago.add(new SelectItem(ele.getId(), ele.getDesc()));
                            }
                        }

                        List<TarifaTelefoniaDTO> tarif = aireBusiness.obtenerTarifas();
                        if (listAux != null && !listAux.isEmpty()) {
                            tarifas = new ArrayList<>();
                            for (TarifaTelefoniaDTO ele : tarif) {
                                if (StringUtils.equalsIgnoreCase("ON", ele.getEstado())
                                        || StringUtils.equalsIgnoreCase(dto.getSiglaTarifa(), ele.getSiglas()))
                                    tarifas.add(new SelectItem(ele.getSiglas(), ele.getNombreTarifa()));
                            }
                            if (tarifas != null && !tarifas.isEmpty()) {
                                dto.setSiglaTarifa((String) tarifas.get(0).getValue());
                                handleTarifa();
                            }
                        }

                        tipoBono = new ArrayList<>();
                        for (TipoBonoEnum t : TipoBonoEnum.values()) {
                            tipoBono.add(new SelectItem(t.name(), t.name()));
                        }
                    }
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

    public String guardar() {
        String outcome = null;
        if (validar()) {
            try {
                dto.setBonosDatos(new ArrayList<>());
                dto.setBonosVoz(new ArrayList<>());

                if (selectedbonosVoz != null && selectedbonosVoz.length > 0) {
                    for (String item : selectedbonosVoz) {
                        dto.getBonosVoz().add(getBonoObject(item, bonosVoz));
                    }
                }
                if (selectedbonosNac != null && selectedbonosNac.length > 0) {
                    for (String item : selectedbonosNac) {
                        dto.getBonosVoz().add(getBonoObject(item, bonosNac));
                    }
                }
                if (selectedbonosInt != null && selectedbonosInt.length > 0) {
                    for (String item : selectedbonosInt) {
                        dto.getBonosVoz().add(getBonoObject(item, bonosInt));
                    }
                }
                if (selectedbonosDatos != null && selectedbonosDatos.length > 0) {
                    for (String item : selectedbonosDatos) {
                        dto.getBonosDatos().add(getBonoObject(item, bonosDatos));
                    }
                }
                if (selectedbonosOnnet != null && selectedbonosOnnet.length > 0) {
                    for (String item : selectedbonosOnnet) {
                        dto.getBonosVoz().add(getBonoObject(item, bonosOnnet));
                    }
                }

                ErrorDTO e = aireBusiness.altaLinea(dto);
                if (e != null && Boolean.TRUE.equals(e.getError())) {
                    FacesContext.getCurrentInstance().addMessage(null,
                            new FacesMessage(FacesMessage.SEVERITY_ERROR, StringUtils.EMPTY, e.getMessage()));
                } else {
                    if (TIPO_ALTA.PORTABILIDAD.name().equalsIgnoreCase(tipoAlta)) {
                        outcome = StaticRed.SERVICIOS_CLIENTE + StaticRed.JSF_STATIC_REDIRECT + AttributeEnum.COD_CLIENTE.name().toLowerCase() + "="
                                + String.valueOf(codCliente);
                    } else {
                        AbonadosCCDTO abonado = new AbonadosCCDTO();
                        abonado.setCliente(cliente);
                        if (cliente.getDirecciones() != null)
                            for (DireccionClienteCCDTO d : cliente.getDirecciones()) {
                                if (d.getDireccion() != null && d.getDireccion().getTipoDireccion() != null
                                        && d.getDireccion().getTipoDireccion().getId().longValue() == TipoDireccionEnum.INSTALACION.getValor())
                                    abonado.setDireccion(d.getDireccion());
                            }
                        abonado.setTxtTerminal(dto.getTelefono());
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
                        try {
                            abonadosCCBusiness.create(abonado);
                        } catch (RuleException | BusinessException ex) {
                            logger.error(e.getMessage(), ex);
                        }
                        outcome = StaticRed.EDITAR_ABONADO + "?faces-redirect=true&amp;id=" + String.valueOf(abonado.getId());
                    }
                }
            } catch (BusinessException e) {
                logger.error(e.getMessage(), e);
                FacesContext.getCurrentInstance().addMessage(null,
                        new FacesMessage(FacesMessage.SEVERITY_ERROR, StringUtils.EMPTY, UtilsMessagesEnum.instance.getError(e.getMessage())));
            }
        }
        return outcome;
    }

    private BonoDTO getBonoObject(String id, List<BonoDTO> list) {
        if (list != null && !list.isEmpty()) {
            for (BonoDTO b : list) {
                if (id.equals(b.getId()))
                    return b;
            }
        }
        return null;
    }

    public String volver() {
        return StaticRed.SERVICIOS_CLIENTE + StaticRed.JSF_STATIC_REDIRECT + AttributeEnum.COD_CLIENTE.name().toLowerCase() + "="
                + String.valueOf(codCliente);
    }

    public void handleTarifa() {
        if (!StringUtils.equalsIgnoreCase(dto.getSiglaTarifa(), tarifaBonos)) {
            selectedbonosVoz = null;
            selectedbonosDatos = null;
            selectedbonosNac = null;
            selectedbonosInt = null;
            selectedbonosOnnet = null;
            bonosVoz = new ArrayList<>();
            bonosDatos = new ArrayList<>();
            bonosNac = new ArrayList<>();
            bonosInt = new ArrayList<>();
            bonosOnnet = new ArrayList<>();

            Map<String, List<BonoDTO>> map = null;
            if (cacheBonos.containsKey(dto.getSiglaTarifa())) {
                map = cacheBonos.get(dto.getSiglaTarifa());
            } else {
                BonoDTO b = new BonoDTO();
                b.setTarifa(dto.getSiglaTarifa());
                map = new HashMap<>();
                List<BonoDTO> auxList = null;
                for (TipoBonoEnum tb : TipoBonoEnum.values()) {
                    b.setTipoBono(tb.name());
                    try {
                        auxList = aireBusiness.obtenerBonos(b);
                    } catch (Exception ex) {
                        logger.error(ex.getMessage(), ex);
                        auxList = null;
                    }
                    if (auxList != null && !auxList.isEmpty()) {
                        map.put(tb.name(), auxList);
                    }
                }
                cacheBonos.put(dto.getSiglaTarifa(), map);
            }
            if (map != null) {
                bonosDatos = map.get(TipoBonoEnum.DATOS.name());
                bonosInt = map.get(TipoBonoEnum.INT.name());
                bonosNac = map.get(TipoBonoEnum.NAC.name());
                bonosOnnet = map.get(TipoBonoEnum.ONNET.name());
                bonosVoz = map.get(TipoBonoEnum.VOZ.name());
            }
        }
    }

    private boolean validar() {
        boolean valido = true;
        FacesContext fc = FacesContext.getCurrentInstance();

        if (StringUtils.isBlank(dto.getSiglaTarifa())) {
            valido = false;
            fc.addMessage(null, new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY,
                    UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_AIRE_CAMPO_OBL_TARIFA)));
        }
        if (StringUtils.isBlank(dto.getSuscriberType())) {
            valido = false;
            // El campo Tipo Cliente es obligatorio
            fc.addMessage(null, new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY,
                    UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_AIRE_CAMPO_OBL_TIPO)));
        }
        if (StringUtils.isBlank(dto.getIcc())) {
            valido = false;
            // El campo ICC es obligatorio
            fc.addMessage(null, new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY,
                    UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_AIRE_CAMPO_OBL_ICC)));
        }
        if (dto.getDigitoControl() == null) {
            valido = false;
            // El campo DC es obligatorio
            fc.addMessage(null, new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY,
                    UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_AIRE_CAMPO_OBL_DC)));
        }
        if (StringUtils.isBlank(dto.getTelefono())) {
            valido = false;
            // El campo telefono es obligatorio
            fc.addMessage(null, new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY,
                    UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_AIRE_CAMPO_OBL_TELEFONO)));
        }

        if (TIPO_ALTA.PORTABILIDAD.name().equals(tipoAlta)) {
            dto.setTipoAlta(TIPO_ALTA.PORTABILIDAD);

            if (dto.getModalidadActual().equalsIgnoreCase(MODALIDAD_CONTRATO_PREPAGO_ID) && StringUtils.isBlank(dto.getIcc_origen())) {
                valido = false;
                fc.addMessage(null, new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY,
                        UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_AIRE_CAMPO_OBL_ICC_ORIGEN)));
            }
            if (dto.getModalidadActual().equalsIgnoreCase(MODALIDAD_CONTRATO_PREPAGO_ID) && StringUtils.isBlank(dto.getDc_origen())) {
                valido = false;
                // El campo DC Origen es obligatorio
                fc.addMessage(null, new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY,
                        UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_AIRE_CAMPO_OBL_DC_ORIGEN)));
            }
            if (StringUtils.isBlank(dto.getModalidadActual())) {
                valido = false;
                // El campo Modalidad es obligatorio
                fc.addMessage(null, new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY,
                        UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_AIRE_CAMPO_OBL_MODALIDAD)));
            }
        } else {
            dto.setTipoAlta(TIPO_ALTA.ALTA);
        }
        return valido;
    }

    public IClienteCCBusiness getClienteCCBusiness() {
        return clienteCCBusiness;
    }

    public void setClienteCCBusiness(IClienteCCBusiness clienteCCBusiness) {
        this.clienteCCBusiness = clienteCCBusiness;
    }

    public IAbonadosCCBusiness getAbonadosCCBusiness() {
        return abonadosCCBusiness;
    }

    public void setAbonadosCCBusiness(IAbonadosCCBusiness abonadosCCBusiness) {
        this.abonadosCCBusiness = abonadosCCBusiness;
    }

    public IParamGSBusiness getParamGSBusiness() {
        return paramGSBusiness;
    }

    public void setParamGSBusiness(IParamGSBusiness paramGSBusiness) {
        this.paramGSBusiness = paramGSBusiness;
    }

    public IAireBusiness getAireBusiness() {
        return aireBusiness;
    }

    public void setAireBusiness(IAireBusiness aireBusiness) {
        this.aireBusiness = aireBusiness;
    }

    public LineaTelefonicaDTO getDto() {
        return dto;
    }

    public void setDto(LineaTelefonicaDTO dto) {
        this.dto = dto;
    }

    public String getTipoAlta() {
        return tipoAlta;
    }

    public void setTipoAlta(String tipoAlta) {
        this.tipoAlta = tipoAlta;
    }

    public List<SelectItem> getTarifas() {
        return tarifas;
    }

    public void setTarifas(List<SelectItem> tarifas) {
        this.tarifas = tarifas;
    }

    public List<SelectItem> getSuscriberType() {
        return suscriberType;
    }

    public void setSuscriberType(List<SelectItem> suscriberType) {
        this.suscriberType = suscriberType;
    }

    public List<SelectItem> getModalidadPago() {
        return modalidadPago;
    }

    public void setModalidadPago(List<SelectItem> modalidadPago) {
        this.modalidadPago = modalidadPago;
    }

    public List<BonoDTO> getBonosVoz() {
        return bonosVoz;
    }

    public void setBonosVoz(List<BonoDTO> bonosVoz) {
        this.bonosVoz = bonosVoz;
    }

    public List<BonoDTO> getBonosDatos() {
        return bonosDatos;
    }

    public void setBonosDatos(List<BonoDTO> bonosDatos) {
        this.bonosDatos = bonosDatos;
    }

    public List<BonoDTO> getBonosNac() {
        return bonosNac;
    }

    public void setBonosNac(List<BonoDTO> bonosNac) {
        this.bonosNac = bonosNac;
    }

    public List<BonoDTO> getBonosInt() {
        return bonosInt;
    }

    public void setBonosInt(List<BonoDTO> bonosInt) {
        this.bonosInt = bonosInt;
    }

    public List<BonoDTO> getBonosOnnet() {
        return bonosOnnet;
    }

    public void setBonosOnnet(List<BonoDTO> bonosOnnet) {
        this.bonosOnnet = bonosOnnet;
    }

    public String[] getSelectedbonosVoz() {
        return selectedbonosVoz;
    }

    public void setSelectedbonosVoz(String[] selectedbonosVoz) {
        this.selectedbonosVoz = selectedbonosVoz;
    }

    public String[] getSelectedbonosDatos() {
        return selectedbonosDatos;
    }

    public void setSelectedbonosDatos(String[] selectedbonosDatos) {
        this.selectedbonosDatos = selectedbonosDatos;
    }

    public String[] getSelectedbonosNac() {
        return selectedbonosNac;
    }

    public void setSelectedbonosNac(String[] selectedbonosNac) {
        this.selectedbonosNac = selectedbonosNac;
    }

    public String[] getSelectedbonosInt() {
        return selectedbonosInt;
    }

    public void setSelectedbonosInt(String[] selectedbonosInt) {
        this.selectedbonosInt = selectedbonosInt;
    }

    public String[] getSelectedbonosOnnet() {
        return selectedbonosOnnet;
    }

    public void setSelectedbonosOnnet(String[] selectedbonosOnnet) {
        this.selectedbonosOnnet = selectedbonosOnnet;
    }

    public boolean isModificarLinea() {
        return modificarLinea;
    }

    public List<SelectItem> getTelefonos() {
        return telefonos;
    }

    public void setTelefonos(List<SelectItem> telefonos) {
        this.telefonos = telefonos;
    }

    public void setModificarLinea(boolean modificarLinea) {
        this.modificarLinea = modificarLinea;
    }

}
