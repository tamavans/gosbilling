package es.gossan.gosbilling.integracion.telefonia.bean;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

import jakarta.faces.application.FacesMessage;
import jakarta.faces.context.FacesContext;
import jakarta.faces.model.SelectItem;

import org.apache.commons.codec.binary.Base64;
import org.apache.commons.lang3.StringUtils;
import org.apache.log4j.Logger;
import org.primefaces.event.FileUploadEvent;
import org.primefaces.model.DefaultStreamedContent;
import org.primefaces.model.StreamedContent;
import org.primefaces.model.file.UploadedFile;

import es.gossan.core.bean.BasicBean;
import es.gossan.core.business.exception.BusinessException;
import es.gossan.core.business.exception.RuleException;
import es.gossan.core.jsf.utils.AttributeEnum;
import es.gossan.core.jsf.utils.JSFUtils;
import es.gossan.core.jsf.utils.StaticRed;
import es.gossan.core.primefaces.util.InputStreamSerializableSupplier;
import es.gossan.core.utils.UtilsMessagesEnum;
import es.gossan.gosbilling.abonado.cc.dto.AbonadosCCDTO;
import es.gossan.gosbilling.clientes.cc.business.IClienteCCBusiness;
import es.gossan.gosbilling.clientes.cc.business.IGestionDocumentalCCBusiness;
import es.gossan.gosbilling.clientes.cc.dto.ClienteCCDTO;
import es.gossan.gosbilling.clientes.cc.dto.GestionDocumentalCCDTO;
import es.gossan.gosbilling.integracion.telefonia.IAireBusiness;
import es.gossan.services.dto.telefonia.movil.DocumentoTelefoniaDTO;
import es.gossan.services.dto.telefonia.movil.DocumentoTelefoniaDTO.TIPO_DOCUMENTO;
import es.gossan.services.dto.telefonia.movil.LineaTelefonicaDTO;

public class AireGestionDocumentalBean extends BasicBean {

    private static final long serialVersionUID = -7048211799927112580L;

    private static final Logger logger = Logger.getLogger(AireGestionDocumentalBean.class);

    private static final String TIPO_DOCUMENTO_GESTION_DOC = "ANW_MOVIL";

    private IGestionDocumentalCCBusiness gestionDocumentalCCBusiness;
    private IClienteCCBusiness clienteCCBusiness;
    private transient IAireBusiness aireBusiness;
    private ClienteCCDTO cliente = null;
    private String telef = null;
    private transient LineaTelefonicaDTO linea;
    private List<GestionDocumentalCCDTO> listado = null;
    private String tipoDocDescarga;
    private String tipoDocSubida;
    private List<SelectItem> listTipoDocuentoDescarga;
    private List<SelectItem> listTipoDocuentoSubida;

    private transient UploadedFile ufile;
    private transient StreamedContent dfile;

    @Override
    public void init() {
        String codCliente = JSFUtils.instance.getParameter(AttributeEnum.COD_CLIENTE.name().toLowerCase());
        telef = JSFUtils.instance.getParameter(AttributeEnum.TELEFONO.name().toLowerCase());

        if (!StringUtils.isBlank(codCliente) && !StringUtils.isBlank(telef)) {
            try {
                cliente = clienteCCBusiness.clienteBasicoPorID(new ClienteCCDTO(Long.parseLong(codCliente)));
                linea = aireBusiness.consultaLinea(new AbonadosCCDTO().setClienteObject(cliente).setTxtTerminalObject(telef));
                if (Boolean.TRUE.equals(linea.getSolicitud()) && !StringUtils.isBlank(linea.getCod())) {

                    listTipoDocuentoDescarga = new ArrayList<>();
                    listTipoDocuentoDescarga.add(new SelectItem(TIPO_DOCUMENTO.CONTRATO.name(), TIPO_DOCUMENTO.CONTRATO.name()));
                    listTipoDocuentoDescarga.add(new SelectItem(TIPO_DOCUMENTO.PORTABILIDAD.name(), TIPO_DOCUMENTO.PORTABILIDAD.name()));

                    listTipoDocuentoSubida = new ArrayList<>();
                    listTipoDocuentoSubida.add(new SelectItem(TIPO_DOCUMENTO.DOCUMENTO.name(), TIPO_DOCUMENTO.DOCUMENTO.name()));
                    listTipoDocuentoSubida.add(new SelectItem(TIPO_DOCUMENTO.CONTRATO.name(), TIPO_DOCUMENTO.CONTRATO.name()));
                    listTipoDocuentoSubida.add(new SelectItem(TIPO_DOCUMENTO.PORTABILIDAD.name(), TIPO_DOCUMENTO.PORTABILIDAD.name()));
                    listTipoDocuentoSubida.add(new SelectItem(TIPO_DOCUMENTO.OTROS.name(), TIPO_DOCUMENTO.OTROS.name()));

                    listado = gestionDocumentalCCBusiness
                            .find(new GestionDocumentalCCDTO().setCodClienteObject(cliente.getId()).setTipoObject(TIPO_DOCUMENTO_GESTION_DOC));
                } else {
                    linea = null;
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
    }

    public void handleFileUpload(FileUploadEvent event) {
        ufile = event.getFile();
    }

    public void upload() {
        if (ufile != null) {
            try {

                byte[] byteFile = ufile.getContent();
                DocumentoTelefoniaDTO doc = new DocumentoTelefoniaDTO();
                doc.setCodigoSolicitud(linea.getCod());
                doc.setDocumento(Base64.encodeBase64String(byteFile));
                doc.setTipoDocumento(TIPO_DOCUMENTO.inverse(this.tipoDocSubida));
                doc.setSuscriberType(Integer.parseInt(linea.getSuscriberType()));
                doc.setNifCliente(cliente.getTxtIndfiscal());
                doc.setDocumentoName(Base64.encodeBase64String(ufile.getFileName().getBytes()));

                aireBusiness.subirDocumento(doc);
                // Hacer la dos llamadas al api (subida y bajada de doc)
                // metodo de bajada de doc + atribu
                // Preparar pantalla.

                GestionDocumentalCCDTO docGest = new GestionDocumentalCCDTO();
                docGest.setCodCliente(cliente.getId());
                docGest.setFecFichero(new Date());
                docGest.setTipo(TIPO_DOCUMENTO_GESTION_DOC);
                docGest.setName(ufile.getFileName());
                docGest.setBinFichero(byteFile);

                gestionDocumentalCCBusiness.create(docGest);
                // refrescamos
                listado = gestionDocumentalCCBusiness
                        .find(new GestionDocumentalCCDTO().setCodClienteObject(cliente.getId()).setTipoObject(TIPO_DOCUMENTO_GESTION_DOC));

            } catch (BusinessException e) {
                logger.error(e.getMessage(), e);
                FacesContext.getCurrentInstance().addMessage(null,
                        new FacesMessage(FacesMessage.SEVERITY_ERROR, StringUtils.EMPTY, UtilsMessagesEnum.instance.getError(e.getMessage())));
            } catch (RuleException e) {
                logger.debug(e.getMessage(), e);
                FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY, e.getMessage()));
            }
        }
    }

    public void download() {
        dfile = null;
        if (!StringUtils.isBlank(tipoDocDescarga)) {
            try {
                DocumentoTelefoniaDTO doc = new DocumentoTelefoniaDTO();
                doc.setCodigoSolicitud(linea.getCod());
                doc.setTipoDocumento(TIPO_DOCUMENTO.inverse(tipoDocDescarga));
                doc = aireBusiness.descargaDocumento(doc);

                if (doc != null && !StringUtils.isBlank(doc.getDocumento())) {
                    dfile = DefaultStreamedContent.builder().name(tipoDocDescarga + "_" + telef + ".PDF").contentType("application/pdf")
                            .stream(new InputStreamSerializableSupplier(Base64.decodeBase64(doc.getDocumento()))).build();
                }
            } catch (BusinessException e) {
                logger.error(e.getMessage(), e);
                FacesContext.getCurrentInstance().addMessage(null,
                        new FacesMessage(FacesMessage.SEVERITY_ERROR, StringUtils.EMPTY, UtilsMessagesEnum.instance.getError(e.getMessage())));
            }
        }
    }

    public String volver() {
        return StaticRed.SERVICIOS_CLIENTE + StaticRed.JSF_STATIC_REDIRECT + AttributeEnum.COD_CLIENTE.name().toLowerCase() + "=" + cliente.getId();
    }

    public void setGestionDocumentalCCBusiness(IGestionDocumentalCCBusiness gestionDocumentalCCBusiness) {
        this.gestionDocumentalCCBusiness = gestionDocumentalCCBusiness;
    }

    public void setClienteCCBusiness(IClienteCCBusiness clienteCCBusiness) {
        this.clienteCCBusiness = clienteCCBusiness;
    }

    public void setAireBusiness(IAireBusiness aireBusiness) {
        this.aireBusiness = aireBusiness;
    }

    public ClienteCCDTO getCliente() {
        return cliente;
    }

    public void setCliente(ClienteCCDTO cliente) {
        this.cliente = cliente;
    }

    public String getTelef() {
        return telef;
    }

    public void setTelef(String telef) {
        this.telef = telef;
    }

    public LineaTelefonicaDTO getLinea() {
        return linea;
    }

    public void setLinea(LineaTelefonicaDTO linea) {
        this.linea = linea;
    }

    public List<GestionDocumentalCCDTO> getListado() {
        return listado;
    }

    public void setListado(List<GestionDocumentalCCDTO> listado) {
        this.listado = listado;
    }

    public String getTipoDocDescarga() {
        return tipoDocDescarga;
    }

    public void setTipoDocDescarga(String tipoDocDescarga) {
        this.tipoDocDescarga = tipoDocDescarga;
    }

    public String getTipoDocSubida() {
        return tipoDocSubida;
    }

    public void setTipoDocSubida(String tipoDocSubida) {
        this.tipoDocSubida = tipoDocSubida;
    }

    public List<SelectItem> getListTipoDocuentoDescarga() {
        return listTipoDocuentoDescarga;
    }

    public void setListTipoDocuentoDescarga(List<SelectItem> listTipoDocuentoDescarga) {
        this.listTipoDocuentoDescarga = listTipoDocuentoDescarga;
    }

    public List<SelectItem> getListTipoDocuentoSubida() {
        return listTipoDocuentoSubida;
    }

    public void setListTipoDocuentoSubida(List<SelectItem> listTipoDocuentoSubida) {
        this.listTipoDocuentoSubida = listTipoDocuentoSubida;
    }

    public UploadedFile getUfile() {
        return ufile;
    }

    public void setUfile(UploadedFile ufile) {
        this.ufile = ufile;
    }

    public StreamedContent getDfile() {
        return dfile;
    }

    public void setDfile(StreamedContent dfile) {
        this.dfile = dfile;
    }

}
