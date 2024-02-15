package es.gossan.gosbilling.integracion.masmovil.bean;

import java.io.Serializable;
import java.text.SimpleDateFormat;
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

import es.gossan.core.business.exception.BusinessException;
import es.gossan.core.business.exception.RuleException;
import es.gossan.core.jsf.utils.AttributeEnum;
import es.gossan.core.jsf.utils.JSFUtils;
import es.gossan.core.jsf.utils.StaticRed;
import es.gossan.core.jsf.utils.StringAddressBuilder;
import es.gossan.core.utils.FinalKeyPropertiesEnum;
import es.gossan.core.utils.UtilsMessagesEnum;
import es.gossan.gosbilling.abonado.cc.business.IAbonadoAtributoCCBusiness;
import es.gossan.gosbilling.abonado.cc.business.IAbonadosCCBusiness;
import es.gossan.gosbilling.abonado.cc.dto.AbonadoAtributoCCDTO;
import es.gossan.gosbilling.abonado.cc.dto.AbonadosCCDTO;
import es.gossan.gosbilling.clientes.cc.bean.TipoIdentificacionEnum;
import es.gossan.gosbilling.clientes.cc.business.IClienteCCBusiness;
import es.gossan.gosbilling.clientes.cc.dto.ClienteCCDTO;
import es.gossan.gosbilling.clientes.cc.dto.DireccionClienteCCDTO;
import es.gossan.gosbilling.direccion.cc.constantes.TipoDireccionEnum;
import es.gossan.gosbilling.direccion.cc.dto.DireccionCCDTO;
import es.gossan.gosbilling.direccion.ge.business.ILocalidadGEBusiness;
import es.gossan.gosbilling.direccion.ge.business.IPaisGEBusiness;
import es.gossan.gosbilling.direccion.ge.business.IProvinciaGEBusiness;
import es.gossan.gosbilling.direccion.ge.dto.LocalidadGEDTO;
import es.gossan.gosbilling.direccion.ge.dto.PaisGEDTO;
import es.gossan.gosbilling.direccion.ge.dto.ProvinciaGEDTO;
import es.gossan.gosbilling.integracion.masmovil.IMasMovilBusiness;
import es.gossan.gosbilling.integracion.masmovil.dto.PortabilidadMasMovilDTO;
import es.gossan.gosbilling.param.cc.business.Constantes;
import es.gossan.gosbilling.param.cc.dto.AtributosDTO;
import es.gossan.gosbilling.param.gs.business.IParamGSBusiness;
import es.gossan.gosbilling.provision.pr.bean.ProvisionEnum;
import es.gossan.services.dto.telefonia.movil.BonoDTO;
import es.gossan.services.dto.telefonia.movil.ClienteTelfoniaDTO;
import es.gossan.services.dto.telefonia.movil.CodDescDTO;
import es.gossan.services.dto.telefonia.movil.LineaTelefonicaDTO;
import es.gossan.services.dto.telefonia.movil.TarifaTelefoniaDTO;
import es.gossan.services.dto.telefonia.movil.mm.MasMovilConstantes;

public class MasMovilPortLineaBean implements Serializable {

    /**
     * 
     */
    private static final long serialVersionUID = 9027137243654365892L;

    private static final Logger logger = Logger.getLogger(MasMovilPortLineaBean.class);

    private IMasMovilBusiness masMovilBusiness;
    private IAbonadosCCBusiness abonadosCCBusiness;
    private IAbonadoAtributoCCBusiness abonadoAtributoCCBusiness;
    private IClienteCCBusiness clienteCCBusiness;
    private IParamGSBusiness paramGSBusiness;
    private IPaisGEBusiness paisGEBusiness;
    private IProvinciaGEBusiness provinciaGEBusiness;
    private ILocalidadGEBusiness localidadGEBusiness;

    private String refCliente = null;
    private ClienteCCDTO cliente = null;

    private PortabilidadMasMovilDTO dto = null;

    // campos de seleccion
    private List<SelectItem> listaTarifas = null;
    private List<SelectItem> listaBonos = null;
    private List<SelectItem> listaBonosDatos = null;
    private List<SelectItem> listaBonosVoz = null;
    private List<SelectItem> listaBonosSMS = null;
    private List<SelectItem> listaBonosOpc = null;
    private List<SelectItem> listaBonosComp = null;
    private List<SelectItem> tiposIdFiscal = null;
    private List<SelectItem> operadores;

    private List<PaisGEDTO> paises = null;
    private List<ProvinciaGEDTO> provincias = null;
    private List<LocalidadGEDTO> localidades = null;

    // cache para cargar los bonos correspondientes a las tarifas
    private Map<String, TarifaTelefoniaDTO> maptarifas = null;

    public MasMovilPortLineaBean() {
    }

    public void init() {

        dto = new PortabilidadMasMovilDTO();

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
                List<TarifaTelefoniaDTO> mmtarifas = masMovilBusiness.productos(refCliente, true);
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
                    dto.setCodTarifa(mmtarifas.get(0).getNombreTarifa());
                    handleBonos();
                }

                operadores = new ArrayList<>();
                List<CodDescDTO> auxList = masMovilBusiness.listadoOperadores(refCliente);
                if (auxList != null && !auxList.isEmpty()) {
                    for (CodDescDTO item : auxList) {
                        operadores.add(new SelectItem(item.getId(), item.getDesc()));
                    }
                }

                paises = paisGEBusiness.findAll(null);

                dto.setPrepago(Boolean.FALSE);
                dto.setEmail(cliente.getTxtEmail());
                dto.setPhone(cliente.getTxtNumtelf1());
                dto.setFechaPortabilidad(new Date());
                dto.setIdentificadorFiscal(cliente.getTxtIndfiscal());
                dto.setName(cliente.getTxtNombre());
                dto.setLastName1(cliente.getTxtApellido());
                dto.setLastName2(cliente.getTxtLastApellido());

                if (cliente.getNacionalidad() != null && cliente.getNacionalidad().getId() != null) {
                    dto.setNacionalidad(cliente.getNacionalidad().getId());
                }

                TipoIdentificacionEnum tipoIdFiscal = TipoIdentificacionEnum.inverse(cliente.getTipoIdentificador().getId());
                switch (tipoIdFiscal) {
                    case NIE:
                        dto.setTipoIdentificador(MasMovilConstantes.TipoDocumentoPortabilidadMasMovil.NIE.name());
                        break;
                    case CIF:
                        dto.setTipoIdentificador(MasMovilConstantes.TipoDocumentoPortabilidadMasMovil.CIF.name());
                        break;
                    case PASAPORTE:
                        dto.setTipoIdentificador(MasMovilConstantes.TipoDocumentoPortabilidadMasMovil.PAS.name());
                        break;
                    case TARJETA_RESIDENCIA:
                        dto.setTipoIdentificador(MasMovilConstantes.TipoDocumentoPortabilidadMasMovil.TAR.name());
                        break;

                    default:
                        dto.setTipoIdentificador(MasMovilConstantes.TipoDocumentoPortabilidadMasMovil.NIF.name());
                        break;
                }
                dto.setTipoIdentificador(tipoIdFiscal.name());

                tiposIdFiscal = new ArrayList<>();
                for (MasMovilConstantes.TipoDocumentoPortabilidadMasMovil t : MasMovilConstantes.TipoDocumentoPortabilidadMasMovil.values()) {
                    tiposIdFiscal.add(new SelectItem(t.name(), t.name()));
                }

                initAddress();
            } catch (RuleException e) {
                logger.error(e.getMessage(), e);
                FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_ERROR, StringUtils.EMPTY, e.getMessage()));
            } catch (BusinessException e) {
                logger.debug(e.getMessage(), e);
                FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY, e.getMessage()));

            }
        }
    }

    private void initAddress() throws BusinessException, RuleException {
        if (cliente.getDirecciones() != null && !cliente.getDirecciones().isEmpty()) {
            DireccionCCDTO direccion = null;
            for (DireccionClienteCCDTO item : cliente.getDirecciones()) {
                if (item.getDireccion().getTipoDireccion() != null && item.getDireccion().getTipoDireccion().getId() != null
                        && item.getDireccion().getTipoDireccion().getId() == TipoDireccionEnum.FACTURACION.getValor()) {
                    direccion = item.getDireccion();
                    dto.setAddressCountry(direccion.getLocalidad().getPaisGEDTO().getId());
                    dto.setAddressPostalTown(direccion.getLocalidad().getProvinciaGEDTO().getId());
                    dto.setAddressTown(direccion.getLocalidad().getId());
                    dto.setAddressPostalCode(direccion.getCodPostal());
                    dto.setAddressStreet(direccion.getTxtCalle());
                    dto.setAddressNum(direccion.getTxtNumero());

                    dto.setAddressPiso(new StringAddressBuilder(direccion).addOthers().build());
                }
            }
        }

        if (dto.getAddressCountry() == null)
            dto.setAddressCountry(paises.get(0).getId());

        ProvinciaGEDTO filtroProv = new ProvinciaGEDTO();
        filtroProv.setPaisGEDTO(new PaisGEDTO());
        filtroProv.getPaisGEDTO().setId(dto.getAddressCountry());
        provincias = provinciaGEBusiness.find(filtroProv);
        filtroProv = null;

        if (dto.getAddressPostalTown() == null && !provincias.isEmpty()) {
            dto.setAddressCountry(provincias.get(0).getId());
        }

        if (dto.getAddressPostalTown() != null) {
            LocalidadGEDTO filtroLoc = new LocalidadGEDTO();
            filtroLoc.setProvinciaGEDTO(new ProvinciaGEDTO());
            filtroLoc.setPaisGEDTO(new PaisGEDTO());
            filtroLoc.getProvinciaGEDTO().setId(dto.getAddressPostalTown());
            filtroLoc.getPaisGEDTO().setId(dto.getAddressCountry());
            localidades = localidadGEBusiness.find(filtroLoc);
            filtroLoc = null;
        }
    }

    public void handleBonos() {
        listaBonos = null;
        listaBonosDatos = null;
        listaBonosVoz = null;
        listaBonosSMS = null;
        listaBonosOpc = null;
        listaBonosComp = null;

        if (!StringUtils.isBlank(dto.getCodTarifa()) && maptarifas != null && maptarifas.containsKey(dto.getCodTarifa())) {
            TarifaTelefoniaDTO tarifa = maptarifas.get(dto.getCodTarifa());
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

    public void handleProvincia() {
        dto.setAddressPostalTown(null);
        dto.setAddressTown(null);
        provincias = null;
        localidades = null;

        if (dto.getAddressCountry() != null) {
            try {
                ProvinciaGEDTO filtro = new ProvinciaGEDTO();
                filtro.setPaisGEDTO(new PaisGEDTO());
                filtro.getPaisGEDTO().setId(dto.getAddressCountry());
                provincias = provinciaGEBusiness.find(filtro);
                filtro = null;
            } catch (RuleException e) {
                logger.error(e.getMessage(), e);
                FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_ERROR, StringUtils.EMPTY, e.getMessage()));
            } catch (BusinessException e) {
                logger.debug(e.getMessage(), e);
                FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY, e.getMessage()));
            }
        }
    }

    public void handleLocalidad() {
        dto.setAddressTown(null);
        localidades = null;

        if (dto.getAddressCountry() != null && dto.getAddressPostalTown() != null) {
            try {
                LocalidadGEDTO filtro = new LocalidadGEDTO();
                filtro.setProvinciaGEDTO(new ProvinciaGEDTO());
                filtro.setPaisGEDTO(new PaisGEDTO());
                filtro.getProvinciaGEDTO().setId(dto.getAddressPostalTown());
                filtro.getPaisGEDTO().setId(dto.getAddressCountry());
                localidades = localidadGEBusiness.find(filtro);
                filtro = null;
            } catch (RuleException e) {
                logger.error(e.getMessage(), e);
                FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_ERROR, StringUtils.EMPTY, e.getMessage()));
            } catch (BusinessException e) {
                logger.debug(e.getMessage(), e);
                FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY, e.getMessage()));
            }
        }
    }

    public boolean checkTelefono() {
        boolean valido = true;
        try {
            if (!StringUtils.isBlank(dto.getTelefono())) {
                AbonadosCCDTO filtro = new AbonadosCCDTO();
                filtro.setTxtTerminal(dto.getTelefono());
                filtro.setCliente(new ClienteCCDTO(cliente.getId()));
                List<AbonadosCCDTO> listado = abonadosCCBusiness.find(filtro);

                AbonadosCCDTO abonado = null;
                if (listado != null && !listado.isEmpty()) {
                    for (AbonadosCCDTO item : listado) {
                        if (item.getFecBaja() == null && item.getTxtTerminal().equalsIgnoreCase(dto.getTelefono())) {
                            // si no está de baja y no tiene fecha de instalacion es correcto
                            abonado = item;
                            if (item.getFecInstalacion() != null) {
                                valido = false;
                                FacesContext.getCurrentInstance().addMessage(null,
                                        new FacesMessage(FacesMessage.SEVERITY_ERROR, StringUtils.EMPTY, UtilsMessagesEnum.instance
                                                .getMessage(FinalKeyPropertiesEnum.BUSINESS_MASMOVIL_PORTABILIDAD_LINEA_INSTALADA)));
                            }
                            break;
                        }
                    }
                }

                if (abonado == null) {
                    filtro = new AbonadosCCDTO();
                    filtro.setTxtTerminal(dto.getTelefono());
                    if (abonadosCCBusiness.existeTxtTerminal(filtro)) {
                        FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_ERROR, StringUtils.EMPTY,
                                UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.BUSINESS_MASMOVIL_PORTABILIDAD_LINEA_OTRO_CLIENTE)));
                        valido = false;
                    }
                }
            }
        } catch (RuleException e) {
            valido = false;
            logger.error(e.getMessage(), e);
            FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_ERROR, StringUtils.EMPTY, e.getMessage()));
        } catch (BusinessException e) {
            valido = false;
            logger.debug(e.getMessage(), e);
            FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY, e.getMessage()));
        }
        return valido;

    }

    public String altaPortabilidad() {
        // peticion de alta, recuperamos el id transacción.
        String outcome = null;
        String contratoId = null;
        if (checkTelefono()) {

            try {
                LineaTelefonicaDTO linea = new LineaTelefonicaDTO();
                linea.setTitular(new ClienteTelfoniaDTO());
                linea.setReferenciaCliente(refCliente);
                linea.setIcc(dto.getIccid());
                if (Boolean.TRUE.equals(dto.getPrepago())) {
                    linea.setIcc_origen(dto.getIccidDonante());
                    linea.setTipo(MasMovilConstantes.TipoTarjeta.PREPAGO); // prepago
                } else {
                    linea.setTipo(MasMovilConstantes.TipoTarjeta.POSPAGO); // postpago
                }
                linea.setTelefono(dto.getTelefono());
                linea.setOperadorDonante(dto.getOperadorDonante());
                linea.setFechaAlta(new SimpleDateFormat(MasMovilConstantes.Formatos.FECHA_PORTABILIDAD).format(dto.getFechaPortabilidad()));
                linea.setSiglaTarifa(dto.getCodTarifa());
                linea.setBonos(new ArrayList<BonoDTO>());

                if (listaBonos != null && !listaBonos.isEmpty()) {
                    for (SelectItem item : listaBonos) {
                        linea.getBonos().add(new BonoDTO(String.valueOf(item.getValue()), item.getLabel()));
                    }
                }

                if (dto.getBonosDAT() != null) {
                    for (String b : dto.getBonosDAT()) {
                        linea.getBonos().add(new BonoDTO(b, b));
                    }
                }
                if (dto.getBonosOPC() != null) {
                    for (String b : dto.getBonosOPC()) {
                        linea.getBonos().add(new BonoDTO(b, b));
                    }
                }
                if (dto.getBonosSMS() != null) {
                    for (String b : dto.getBonosSMS()) {
                        linea.getBonos().add(new BonoDTO(b, b));
                    }
                }
                if (dto.getBonosVOZ() != null) {
                    for (String b : dto.getBonosVOZ()) {
                        linea.getBonos().add(new BonoDTO(b, b));
                    }
                }
                if (dto.getBonosComp() != null) {
                    for (String b : dto.getBonosComp()) {
                        linea.getBonos().add(new BonoDTO(b, b));
                    }
                }
                linea.getTitular().setName(dto.getName());
                if (!MasMovilConstantes.TipoDocumentoPortabilidadMasMovil.CIF.name().equalsIgnoreCase(dto.getTipoIdentificador())) {
                    if (!StringUtils.isBlank(dto.getLastName1()))
                        linea.getTitular().setContactFamilyName1(dto.getLastName1());
                    if (!StringUtils.isBlank(dto.getLastName2()))
                        linea.getTitular().setContactFamilyName2(dto.getLastName2());
                }
                linea.getTitular().setContactDocumentType(dto.getTipoIdentificador());
                linea.getTitular().setContactFiscalId(dto.getIdentificadorFiscal());

                if (!StringUtils.isBlank(dto.getEmail()))
                    linea.getTitular().setEmailAddress(dto.getEmail());
                if (!StringUtils.isBlank(dto.getPhone()))
                    linea.getTitular().setContactPhone(dto.getPhone());

                if (dto.getNacionalidad() != null) {
                    for (PaisGEDTO p : paises) {
                        if (p.getId().equals(dto.getNacionalidad())) {
                            linea.getTitular().setNationality(p.getCodIso());
                            break;
                        }
                    }
                }

                // direccion:
                if (dto.getAddressCountry() != null) {
                    for (PaisGEDTO p : paises) {
                        if (p.getId().equals(dto.getAddressCountry())) {
                            linea.getTitular().setAddressCountry(p.getName());
                            break;
                        }
                    }
                }
                if (dto.getAddressPostalTown() != null) {
                    for (ProvinciaGEDTO p : provincias) {
                        if (p.getId().equals(dto.getAddressPostalTown())) {
                            linea.getTitular().setAddressProvince(p.getName());
                            break;
                        }
                    }
                }
                if (dto.getAddressTown() != null) {
                    for (LocalidadGEDTO p : localidades) {
                        if (p.getId().equals(dto.getAddressTown())) {
                            linea.getTitular().setAddressCity(p.getName());
                            break;
                        }
                    }
                }
                linea.getTitular().setAddressPostalCode(dto.getAddressPostalCode());
                linea.getTitular().setAddressStreet(dto.getAddressStreet());
                linea.getTitular().setAddressNumber(dto.getAddressNum());
                linea.getTitular().setAddressPiso(dto.getAddressPiso());

                contratoId = masMovilBusiness.createPortLine(linea);

                AbonadosCCDTO abonado = new AbonadosCCDTO();
                abonado.setCliente(new ClienteCCDTO(cliente.getId()));
                abonado.setTxtTerminal(dto.getTelefono());
                List<AbonadosCCDTO> alist = abonadosCCBusiness.find(abonado);
                if (alist != null && alist.size() == 1) {
                    abonado = alist.get(0);
                } else {
                    abonado = null;
                }

                if (abonado != null) {
                    abonadoAtributoCCBusiness.persistir(
                            new AbonadoAtributoCCDTO(abonado, new AtributosDTO(Constantes.ATRIBUTO_MASMOVIL_CONTRATO_PORTABILIDAD, contratoId)));
                    abonadoAtributoCCBusiness
                            .persistir(new AbonadoAtributoCCDTO(abonado, new AtributosDTO(Constantes.ATRIBUTO_MASMOVIL_PORTABILIDAD_EN_CURSO, "1")));
                } else {
                    abonado = new AbonadosCCDTO();
                    abonado.setCliente(cliente);
                    if (cliente.getDirecciones() != null)
                        for (DireccionClienteCCDTO d : cliente.getDirecciones()) {
                            if (d.getDireccion() != null && d.getDireccion().getTipoDireccion() != null
                                    && d.getDireccion().getTipoDireccion().getId().longValue() == TipoDireccionEnum.INSTALACION.getValor())
                                abonado.setDireccion(d.getDireccion());
                        }

                    abonado.setTxtTerminal(dto.getTelefono());
                    abonado.setAtributos(new ArrayList<>());
                    abonado.setCodProvision(ProvisionEnum.MASMOVIL.getValue());
                    AbonadoAtributoCCDTO atributo = new AbonadoAtributoCCDTO();
                    atributo.setAbonado(abonado);
                    atributo.setAtributo(new AtributosDTO(Constantes.ATRIBUTO_MASMOVIL_CONTRATO_PORTABILIDAD));
                    atributo.setName(contratoId);

                    abonado.getAtributos().add(atributo);

                    atributo = new AbonadoAtributoCCDTO();
                    atributo.setAbonado(abonado);
                    atributo.setAtributo(new AtributosDTO(Constantes.ATRIBUTO_MASMOVIL_PORTABILIDAD_EN_CURSO));
                    atributo.setName("1");
                    abonado.getAtributos().add(atributo);

                    abonadosCCBusiness.create(abonado);
                }

                outcome = StaticRed.EDITAR_ABONADO + "?faces-redirect=true&amp;id=" + String.valueOf(abonado.getId());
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

    public PortabilidadMasMovilDTO getDto() {
        return dto;
    }

    public void setDto(PortabilidadMasMovilDTO dto) {
        this.dto = dto;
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

    public IPaisGEBusiness getPaisGEBusiness() {
        return paisGEBusiness;
    }

    public void setPaisGEBusiness(IPaisGEBusiness paisGEBusiness) {
        this.paisGEBusiness = paisGEBusiness;
    }

    public IProvinciaGEBusiness getProvinciaGEBusiness() {
        return provinciaGEBusiness;
    }

    public void setProvinciaGEBusiness(IProvinciaGEBusiness provinciaGEBusiness) {
        this.provinciaGEBusiness = provinciaGEBusiness;
    }

    public ILocalidadGEBusiness getLocalidadGEBusiness() {
        return localidadGEBusiness;
    }

    public void setLocalidadGEBusiness(ILocalidadGEBusiness localidadGEBusiness) {
        this.localidadGEBusiness = localidadGEBusiness;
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

    public List<SelectItem> getTiposIdFiscal() {
        return tiposIdFiscal;
    }

    public void setTiposIdFiscal(List<SelectItem> tiposIdFiscal) {
        this.tiposIdFiscal = tiposIdFiscal;
    }

    public List<SelectItem> getOperadores() {
        return operadores;
    }

    public void setOperadores(List<SelectItem> operadores) {
        this.operadores = operadores;
    }

    public List<PaisGEDTO> getPaises() {
        return paises;
    }

    public void setPaises(List<PaisGEDTO> paises) {
        this.paises = paises;
    }

    public List<ProvinciaGEDTO> getProvincias() {
        return provincias;
    }

    public void setProvincias(List<ProvinciaGEDTO> provincias) {
        this.provincias = provincias;
    }

    public List<LocalidadGEDTO> getLocalidades() {
        return localidades;
    }

    public void setLocalidades(List<LocalidadGEDTO> localidades) {
        this.localidades = localidades;
    }

    public Map<String, TarifaTelefoniaDTO> getMaptarifas() {
        return maptarifas;
    }

    public void setMaptarifas(Map<String, TarifaTelefoniaDTO> maptarifas) {
        this.maptarifas = maptarifas;
    }

    public IAbonadoAtributoCCBusiness getAbonadoAtributoCCBusiness() {
        return abonadoAtributoCCBusiness;
    }

    public void setAbonadoAtributoCCBusiness(IAbonadoAtributoCCBusiness abonadoAtributoCCBusiness) {
        this.abonadoAtributoCCBusiness = abonadoAtributoCCBusiness;
    }

    public List<SelectItem> getListaBonosComp() {
        return listaBonosComp;
    }

    public void setListaBonosComp(List<SelectItem> listaBonosComp) {
        this.listaBonosComp = listaBonosComp;
    }

}
