package es.gossan.gosbilling.process.bean;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import jakarta.faces.application.FacesMessage;
import jakarta.faces.context.FacesContext;
import jakarta.faces.event.ActionEvent;
import jakarta.faces.model.SelectItem;

import org.apache.commons.lang3.StringUtils;
import org.apache.log4j.Logger;

import es.gossan.core.bean.BasicBean;
import es.gossan.core.business.error.BusinessErrorCode;
import es.gossan.core.business.exception.BusinessException;
import es.gossan.core.jsf.file.GosStreamedContent;
import es.gossan.core.utils.SortFileEnum;
import es.gossan.core.utils.UtilsMessagesEnum;
import es.gossan.gosbilling.param.gs.business.IParamGSBusiness;
import es.gossan.gosbilling.param.gs.dto.FinalParamGSEnum;
import es.gossan.gosbilling.param.gs.dto.ParamGSDTO;
import es.gossan.gosbilling.param.gs.dto.TipoGSEnum;
import es.gossan.gosbilling.param.re.reporting.dto.FieldItemDTO;

public class MostrarProcesoImpresionFacturasBean extends BasicBean {

    /**
     * serial uid
     */
    private static final long serialVersionUID = -4746312233518813320L;
    private Logger logger = Logger.getLogger(MostrarProcesoImpresionFacturasBean.class);

    private IParamGSBusiness paramGSBusiness;

    private String nameSelected = null;
    private String selected = null;
    private List<SelectItem> comboImpresiones = null;
    private List<SelectItem> ficheros = null;
    private boolean visible = false;
    private GosStreamedContent file = null;

    @Override
    public void init() {
        visible = false;
        try {
            ParamGSDTO param = null;
            ParamGSDTO paramFile = null;
            comboImpresiones = new ArrayList<SelectItem>();
            for (int x = 0; x < 500; x++) { // condición sin significado, la uso para evitar un bucle infinito.
                param = paramGSBusiness.obtenerParametro(FinalParamGSEnum.PROCESO_GENERADOR_IMPRESION.getKey() + String.valueOf(x));
                if (param != null && !param.getTipo().equals(TipoGSEnum.MARCA_ESPECIAL)) {
                    paramFile = paramGSBusiness.obtenerParametro(FinalParamGSEnum.PROCESO_GENERADOR_IMPRESION_XML.getKey() + String.valueOf(x));
                    if (paramFile != null && !paramFile.getTipo().equals(TipoGSEnum.MARCA_ESPECIAL)) {
                        comboImpresiones.add(new SelectItem(FinalParamGSEnum.PROCESO_GENERADOR_IMPRESION_XML.getKey() + String.valueOf(x), param
                                .getValor()));
                    }
                } else {
                    break;
                }
            }

            paramFile = null;
        } catch (BusinessException be) {
            logger.error(be.getMessage(), be);
            FacesContext.getCurrentInstance().addMessage(null,
                    new FacesMessage(FacesMessage.SEVERITY_ERROR, StringUtils.EMPTY, UtilsMessagesEnum.instance.getError(be.getMessage())));
        }
    }

    public void handleCombo() {
        // carga el xml seleccionado y muestra el listado de archivos.
        if (!StringUtils.isBlank(selected)) {
            ParamGSDTO param = null;
            String directorio = "";

            for (SelectItem item : this.comboImpresiones) {
                if (StringUtils.equalsIgnoreCase((String) item.getValue(), selected)) {
                    nameSelected = item.getLabel();
                    break;
                }
            }

            try {
                param = paramGSBusiness.obtenerParametro(selected);

                List<FieldItemDTO> list = ProcesoImpresionConfig.parser.obtenerDatos(param.getValor()).getControl();
                if (list != null && !list.isEmpty()) {
                    for (FieldItemDTO item : list) {
                        if (StringUtils.equalsIgnoreCase(item.getName(), "Destino")) {
                            directorio = item.getValue();
                            break;
                        }
                    }
                }

                File[] files = null;
                if (!StringUtils.isBlank(directorio)) {
                    File d = new File(directorio);
                    ficheros = new ArrayList<SelectItem>();
                    files = d.listFiles();
                    if (files != null) {
                        Arrays.sort(files, SortFileEnum.instance.ordernarModificacionDescendente);
                        for (File f : files) {
                            if (f.isFile()) {
                                ficheros.add(new SelectItem(f, f.getName()));
                            }
                        }
                    }
                }
            } catch (BusinessException be) {
                logger.error(be.getMessage(), be);
                FacesContext.getCurrentInstance().addMessage(null,
                        new FacesMessage(FacesMessage.SEVERITY_ERROR, StringUtils.EMPTY, UtilsMessagesEnum.instance.getError(be.getMessage())));
            } catch (Exception ex) {
                logger.error(ex.getMessage(), new BusinessException(ex.getMessage(), ex));
                FacesContext.getCurrentInstance().addMessage(
                        null,
                        new FacesMessage(FacesMessage.SEVERITY_ERROR, StringUtils.EMPTY, UtilsMessagesEnum.instance
                                .getError(BusinessErrorCode.ERROR_INTERNO.getCode())));
            }
        }
    }

    public void abrir() {
        visible = true;
        if (comboImpresiones != null && !comboImpresiones.isEmpty()) {
            selected = (String) comboImpresiones.get(0).getValue();
            handleCombo();
        }
    }

    public void cerrar() {
        visible = false;
        ficheros = null;
    }

    public void descargar(ActionEvent evt) {
        SelectItem item = (SelectItem) evt.getComponent().getAttributes().get("ele");
        if (item != null) {
            try {
                File f = ((File) item.getValue());
                file = new GosStreamedContent(new FileInputStream(f), f.getName(), "application/pdf");
            } catch (FileNotFoundException e) {
                logger.error(e.getMessage(), e);
                FacesContext.getCurrentInstance().addMessage(
                        null,
                        new FacesMessage(FacesMessage.SEVERITY_ERROR, StringUtils.EMPTY, UtilsMessagesEnum.instance
                                .getError(BusinessErrorCode.ERROR_INTERNO.getCode())));
            }
        }
    }

    /**
     * @return the paramGSBusiness
     */
    public IParamGSBusiness getParamGSBusiness() {
        return paramGSBusiness;
    }

    /**
     * @param paramGSBusiness
     *            the paramGSBusiness to set
     */
    public void setParamGSBusiness(IParamGSBusiness paramGSBusiness) {
        this.paramGSBusiness = paramGSBusiness;
    }

    /**
     * @return the selected
     */
    public String getSelected() {
        return selected;
    }

    /**
     * @param selected
     *            the selected to set
     */
    public void setSelected(String selected) {
        this.selected = selected;
    }

    /**
     * @return the comboImpresiones
     */
    public List<SelectItem> getComboImpresiones() {
        return comboImpresiones;
    }

    /**
     * @param comboImpresiones
     *            the comboImpresiones to set
     */
    public void setComboImpresiones(List<SelectItem> comboImpresiones) {
        this.comboImpresiones = comboImpresiones;
    }

    /**
     * @return the ficheros
     */
    public List<SelectItem> getFicheros() {
        return ficheros;
    }

    /**
     * @param ficheros
     *            the ficheros to set
     */
    public void setFicheros(List<SelectItem> ficheros) {
        this.ficheros = ficheros;
    }

    /**
     * @return the visible
     */
    public boolean isVisible() {
        return visible;
    }

    /**
     * @param visible
     *            the visible to set
     */
    public void setVisible(boolean visible) {
        this.visible = visible;
    }

    /**
     * @return the file
     */
    public GosStreamedContent getFile() {
        return file;
    }

    /**
     * @param file
     *            the file to set
     */
    public void setFile(GosStreamedContent file) {
        this.file = file;
    }

    /**
     * @return the nameSelected
     */
    public String getNameSelected() {
        return nameSelected;
    }

    /**
     * @param nameSelected
     *            the nameSelected to set
     */
    public void setNameSelected(String nameSelected) {
        this.nameSelected = nameSelected;
    }

}
