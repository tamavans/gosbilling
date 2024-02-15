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

public class MostrarCSBN19Bean extends BasicBean {

    /**
     * serial uid
     */
    private static final long serialVersionUID = -4746312233518813320L;
    private Logger logger = Logger.getLogger(MostrarCSBN19Bean.class);

    private IParamGSBusiness paramGSBusiness;

    private String nameSelected;
    private Integer selected;
    private List<SelectItem> comboCSBN19 = null;
    private List<SelectItem> ficheros = null;
    private boolean visible = false;
    private GosStreamedContent file = null;

    private String directorioGen = null;
    private String directorioRec = null;
    private String nombreFichero;
    private String nombreFicheroRecibido;

    @Override
    public void init() {
        visible = false;
        try {
            ParamGSDTO dto = paramGSBusiness.obtenerParametro(FinalParamGSEnum.CO_DIR_GENDEBITO);
            if (dto != null && !StringUtils.isBlank(dto.getValor()) && new File(dto.getValor()).isDirectory()) {
                directorioGen = dto.getValor();
            }

            dto = paramGSBusiness.obtenerParametro(FinalParamGSEnum.CO_DIR_GETDEBITO);
            if (dto != null && !StringUtils.isBlank(dto.getValor()) && new File(dto.getValor()).isDirectory()) {
                directorioRec = dto.getValor();
            }

            comboCSBN19 = new ArrayList<SelectItem>();
            nombreFichero = UtilsMessagesEnum.instance.getMessage("es.gossan.gosbilling.proc.sistema.mostrar.csb.listado.fichero.gen");
            nombreFicheroRecibido = UtilsMessagesEnum.instance.getMessage("es.gossan.gosbilling.proc.sistema.mostrar.csb.listado.fichero.recibidos");

            comboCSBN19.add(new SelectItem(new Integer(1), nombreFichero));
            comboCSBN19.add(new SelectItem(new Integer(2), nombreFicheroRecibido));

        } catch (BusinessException be) {
            logger.error(be.getMessage(), be);
            FacesContext.getCurrentInstance().addMessage(null,
                    new FacesMessage(FacesMessage.SEVERITY_ERROR, StringUtils.EMPTY, UtilsMessagesEnum.instance.getError(be.getMessage())));
        }
    }

    public void handleCombo() {

        File[] files = null;
        String directorio = "";

        if (selected != null && selected.intValue() == 1) {
            directorio = directorioGen;
            nameSelected = nombreFichero;
        } else {
            directorio = directorioRec;
            nameSelected = nombreFicheroRecibido;
        }

        if (!StringUtils.isBlank(directorio)) {
            File d = new File(directorio);
            ficheros = new ArrayList<SelectItem>();
            files = d.listFiles();
            Arrays.sort(files, SortFileEnum.instance.ordernarModificacionDescendente);
            for (File f : files) {
                if (f.isFile()) {
                    ficheros.add(new SelectItem(f, f.getName()));
                }
            }
        }
    }

    public void abrir() {
        visible = true;
        this.selected = new Integer(1);
        handleCombo();
        // Ordenamos de mayor a menor (más reciente a menos)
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
                file = new GosStreamedContent(new FileInputStream(f), f.getName(), "text/plain");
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

    /**
     * @return the selected
     */
    public Integer getSelected() {
        return selected;
    }

    /**
     * @param selected
     *            the selected to set
     */
    public void setSelected(Integer selected) {
        this.selected = selected;
    }

    /**
     * @return the comboCSBN19
     */
    public List<SelectItem> getComboCSBN19() {
        return comboCSBN19;
    }

    /**
     * @param comboCSBN19
     *            the comboCSBN19 to set
     */
    public void setComboCSBN19(List<SelectItem> comboCSBN19) {
        this.comboCSBN19 = comboCSBN19;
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

}
