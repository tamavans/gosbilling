/**
 * 
 */
package es.gossan.gosbilling.almacen.cc.bean;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;

import org.apache.commons.lang3.StringUtils;
import org.apache.log4j.Logger;
import org.primefaces.event.FileUploadEvent;
import org.primefaces.model.file.UploadedFile;

import es.gossan.core.bean.BasicBean;
import es.gossan.core.business.exception.BusinessException;
import es.gossan.core.business.exception.RuleException;
import es.gossan.core.jsf.utils.AttributeEnum;
import es.gossan.core.jsf.utils.JSFOutCome;
import es.gossan.core.jsf.utils.JSFUtils;
import es.gossan.core.jsf.utils.StaticRed;
import es.gossan.core.utils.UtilsMessagesEnum;
import es.gossan.gosbilling.almacen.cc.business.IIVStocksAtributosCCBusiness;
import es.gossan.gosbilling.almacen.cc.business.IIVStocksCCBusiness;
import es.gossan.gosbilling.almacen.cc.dto.IVAlmacenCCDTO;
import es.gossan.gosbilling.almacen.cc.dto.IVArticulosCCDTO;
import es.gossan.gosbilling.almacen.cc.dto.IVStocksAtributosCCDTO;
import es.gossan.gosbilling.almacen.cc.dto.IVStocksCCDTO;
import jakarta.faces.application.FacesMessage;
import jakarta.faces.context.FacesContext;
import jakarta.faces.event.ActionEvent;
import jakarta.faces.event.ValueChangeEvent;

/**
 * @author jmsanchezmartagon
 * 
 */
public class ManagerIVStockAtribCCBean extends BasicBean {

    private static final String TOKEN_IMPORT = ";";

    /**
     * 
     */
    private static final long serialVersionUID = -839405277913846248L;

    /**
     * log4classs
     */
    public static final Logger logger = Logger.getLogger(ManagerIVStockAtribCCBean.class);

    /**
     * Actualizar Stock
     */
    private IIVStocksCCBusiness ivStocksCCBusiness;
    private IIVStocksAtributosCCBusiness ivStocksAtributosCCBusiness;

    private List<String> header;
    /**
     * lista orifinal
     */
    private List<EquipoStock> listOrig;
    /**
     * lista filtrada
     */
    private IVStocksCCDTO dto;
    private List<EquipoStock> list;
    private int filter;

    private List<EquipoStock> listDel;
    /**
     * Equipo a borrar.
     */
    private EquipoStock eqDel;

    @Override
    public void init() {
        TipoStockAtrib paramTipo = TipoStockAtrib.ALL;
        try {
            paramTipo = TipoStockAtrib.inverse(Integer.parseInt(JSFUtils.instance.getParameter(AttributeEnum.TIPO.name().toLowerCase())));
        } catch (Exception ex) {
            paramTipo = TipoStockAtrib.ALL;
        }

        dto = processRequest();
        if (dto != null) {
            try {
                dto = ivStocksCCBusiness.findById(dto);
                dto.setSinRef(ivStocksCCBusiness.calcularSinReferencia(dto));
                dto.setLibre(ivStocksCCBusiness.calcularLibres(dto));
                dto.setAsignados(ivStocksCCBusiness.calcularAsignados(dto));
                dto.setTotal(ivStocksCCBusiness.calcularTotal(dto));
                listOrig = code(dto.getAtributos());
            } catch (Exception e) {
                logger.error(e.getMessage(), e);
            }

            if (paramTipo != null) {
                filter = paramTipo.getValue();
                procesarFiltroList(paramTipo);
            } else {
                filter = TipoStockAtrib.ALL.getValue();
                procesarFiltroList(TipoStockAtrib.ALL);
            }
        } else {
            dto = new IVStocksCCDTO();
        }
    }

    private IVStocksCCDTO processRequest() {
        IVStocksCCDTO item = null;
        String sid = null;

        try {
            sid = JSFUtils.instance.getParameter(AttributeEnum.ID_ALMACEN.name().toLowerCase());
            if (!StringUtils.isBlank(sid)) {
                item = new IVStocksCCDTO();
                item.setAlmacen(new IVAlmacenCCDTO());
                item.getAlmacen().setId(Long.parseLong(sid));

                sid = JSFUtils.instance.getParameter(AttributeEnum.ID_ARTICULO.name().toLowerCase());
                if (!StringUtils.isBlank(sid)) {
                    item.setArticulo(new IVArticulosCCDTO());
                    item.getArticulo().setId(Long.parseLong(sid));
                } else {
                    item = null;
                }
            }
        } catch (Exception ex) {
            item = null;
        }

        return item;
    }

    public List<IVStocksAtributosCCDTO> decode() {
        List<IVStocksAtributosCCDTO> result = new ArrayList<IVStocksAtributosCCDTO>();
        if (listOrig != null && !listOrig.isEmpty()) {
            for (EquipoStock item : listOrig) {
                for (AtributoStock att : item.getAtributo()) {
                    result.add(new IVStocksAtributosCCDTO(item.getCodSeq(), dto.getAlmacen().getId(), dto.getArticulo().getId(), att.getCodAtributo(),
                            att.getNombreAtributo(), item.getCodAbonado()));
                }
            }
        }

        if (listDel != null && !listDel.isEmpty()) {
            for (EquipoStock item : listDel) {
                for (AtributoStock att : item.getAtributo()) {
                    result.add(new IVStocksAtributosCCDTO(item.getCodSeq(), dto.getAlmacen().getId(), dto.getArticulo().getId(), att.getCodAtributo(),
                            att.getNombreAtributo(), item.getCodAbonado(), true));
                }
            }
        }
        return result;
    }

    public List<EquipoStock> code(List<IVStocksAtributosCCDTO> datos) {
        List<EquipoStock> result = new ArrayList<EquipoStock>();
        Map<Long, EquipoStock> mapa = null;
        EquipoStock ele = null;
        AtributoStock atrib = null;

        if (datos != null && !datos.isEmpty()) {
            mapa = new HashMap<Long, EquipoStock>();
            for (IVStocksAtributosCCDTO item : datos) {

                if (!mapa.containsKey(item.getCodSeq())) {
                    ele = new EquipoStock();
                    mapa.put(item.getCodSeq(), ele);
                    ele.setAtributo(new ArrayList<AtributoStock>());
                    ele.setCodAbonado(item.getCodAbonado());
                    if (!StringUtils.isBlank(item.getTxtTerminal())) {
                        ele.setTxtTerminal(
                                item.getTxtTerminal() + (item.getCliente() != null ? " [CLI: " + String.valueOf(item.getCliente()) + "]" : ""));
                    }
                    ele.setCodSeq(item.getCodSeq());
                } else {
                    ele = mapa.get(item.getCodSeq());
                }

                atrib = new AtributoStock();
                atrib.setCodAtributo(item.getCodAtributo());
                atrib.setNombreAtributo(item.getTxtAtributo());
                ele.getAtributo().add(atrib);
            }

            for (Entry<Long, EquipoStock> entry : mapa.entrySet()) {
                result.add(entry.getValue());
                if (header == null || header.isEmpty()) {
                    header = new ArrayList<String>();
                    for (int i = 0, max = entry.getValue().getAtributo().size(); i < max; i++) {
                        header.add(UtilsMessagesEnum.instance.getMessage("es.gossan.gosbilling.cc.vi.stock.field.atrib") + " " + (i + 1));
                    }
                }
            }
        }

        return result;
    }

    public void filtrarElementos(ValueChangeEvent event) {
        Integer value = (Integer) event.getNewValue();
        if (value != null) {
            procesarFiltroList(TipoStockAtrib.inverse(value.intValue()));
        }
    }

    /**
     * procesar listado y filtrar.
     * 
     * @param tipo
     */
    private void procesarFiltroList(TipoStockAtrib tipo) {
        list = new ArrayList<EquipoStock>();
        if (listOrig != null && !listOrig.isEmpty()) {
            for (EquipoStock item : listOrig) {
                if (filtro(item, tipo)) {
                    list.add(item);
                }
            }
        }
    }

    private boolean filtro(EquipoStock item, TipoStockAtrib tipo) {
        switch (tipo) {
            case ALL:
                return true;
            case REF:
                return StringUtils.isBlank(item.getAtributo().get(0).getNombreAtributo())
                        && (item.getCodAbonado() == null || item.getCodAbonado() <= 0l);
            case LOCK:
                return !StringUtils.isBlank(item.getAtributo().get(0).getNombreAtributo()) && item.getCodAbonado() != null
                        && item.getCodAbonado() > 0l;
            case UNLOCK:
                return !StringUtils.isBlank(item.getAtributo().get(0).getNombreAtributo())
                        && (item.getCodAbonado() == null || item.getCodAbonado() <= 0l);
        }
        return false;
    }

    public String update() {
        try {
            ivStocksAtributosCCBusiness.modifyAll(decode());
            return JSFOutCome.MENU_CC_VI_STOCK_MANAGER.name();
        } catch (BusinessException e) {
            logger.error(e.getMessage(), e);
            FacesContext.getCurrentInstance().addMessage(null,
                    new FacesMessage(FacesMessage.SEVERITY_ERROR, StringUtils.EMPTY, UtilsMessagesEnum.instance.getError(e.getMessage())));
        } catch (RuleException e) {
            logger.debug(e.getMessage(), e);
            FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY, e.getMessage()));
        }
        return null;
    }

    public void delRow() {
        if (eqDel != null) {
            list.remove(eqDel);
            listOrig.remove(eqDel);
            if (listDel == null) {
                listDel = new ArrayList<EquipoStock>();
            }
            listDel.add(eqDel);
        }
    }

    public String volver() {
        return StaticRed.BUSCAR_STOCK + StaticRed.JSF_STATIC_REDIRECT;
    }

    public void prepareDelRow(ActionEvent evt) {
        eqDel = (EquipoStock) evt.getComponent().getAttributes().get("itemEditStockList");
    }

    public void importar(FileUploadEvent event) {
        UploadedFile file = event.getFile();
        if (file != null && file.getSize() > 0) {
            try {
                BufferedReader bfr = new BufferedReader(new InputStreamReader(file.getInputStream(), "UTF-8"));
                String linea = null;
                String[] contenido = null;
                int maxcol = 0, maxrow = 0, temp = 0;
                List<String> items = null;
                List<List<String>> valores = new ArrayList<List<String>>();

                while ((linea = bfr.readLine()) != null) {
                    if (!StringUtils.isBlank(linea)) {
                        contenido = linea.split(TOKEN_IMPORT);
                        if (contenido != null && contenido.length > 0) {
                            items = new ArrayList<String>();
                            temp = 0;
                            for (String sval : contenido) {
                                if (!StringUtils.isBlank(sval)) {
                                    items.add(sval);
                                    temp++;
                                }
                            }
                            if (temp > 0) {
                                valores.add(items);
                                maxrow++;
                                if (temp > maxcol) {
                                    maxcol = temp;
                                }
                            }
                        }
                    }
                }
                items = null;

                if (maxrow > 0) {
                    // validamos q el fichero entra en los libres.
                    boolean valido = true;
                    temp = 0;
                    for (EquipoStock e : list) {
                        if (e.getAtributo() != null && !e.getAtributo().isEmpty()) {
                            if (e.getAtributo().size() < maxcol) {
                                valido = false;
                                break;
                            }
                            if (StringUtils.isBlank(e.getAtributo().get(0).getNombreAtributo())) {
                                temp++;
                            }
                        }
                    }

                    if (valido && temp >= maxrow) {
                        int i = 0; // contador de equipos
                        int j = 0; // contador de atributos
                        List<AtributoStock> atribs = null;
                        for (List<String> ele : valores) {
                            // hay q tener en cuenta que debe avanzar hasta encontrar el hueco
                            while (!(atribs != null && !atribs.isEmpty() && StringUtils.isBlank(atribs.get(0).getNombreAtributo()))) {
                                atribs = list.get(i).getAtributo();
                                i++;
                            }
                            j = 0;
                            for (String sval : ele) {
                                atribs.get(j).setNombreAtributo(sval.trim());
                                j++;
                            }
                        }
                    } else {
                        // Error no hay huecos suficientes para volcar los datos del fichero
                    }
                }
            } catch (Exception ex) {

            }
        } else {
            // Antes de importar, debe seleccionar un fichero
        }
    }

    /**
     * @return the ivStocksCCBusiness
     */
    public IIVStocksCCBusiness getIvStocksCCBusiness() {
        return ivStocksCCBusiness;
    }

    /**
     * @param ivStocksCCBusiness
     *            the ivStocksCCBusiness to set
     */
    public void setIvStocksCCBusiness(IIVStocksCCBusiness ivStocksCCBusiness) {
        this.ivStocksCCBusiness = ivStocksCCBusiness;
    }

    /**
     * @return the ivStocksAtributosCCBusiness
     */
    public IIVStocksAtributosCCBusiness getIvStocksAtributosCCBusiness() {
        return ivStocksAtributosCCBusiness;
    }

    /**
     * @param ivStocksAtributosCCBusiness
     *            the ivStocksAtributosCCBusiness to set
     */
    public void setIvStocksAtributosCCBusiness(IIVStocksAtributosCCBusiness ivStocksAtributosCCBusiness) {
        this.ivStocksAtributosCCBusiness = ivStocksAtributosCCBusiness;
    }

    /**
     * @return the dto
     */
    public IVStocksCCDTO getDto() {
        return dto;
    }

    /**
     * @param dto
     *            the dto to set
     */
    public void setDto(IVStocksCCDTO dto) {
        this.dto = dto;
    }

    /**
     * @return the filter
     */
    public int getFilter() {
        return filter;
    }

    /**
     * @param filter
     *            the filter to set
     */
    public void setFilter(int filter) {
        this.filter = filter;
    }

    /**
     * @return the list
     */
    public List<EquipoStock> getList() {
        return list;
    }

    /**
     * @param list
     *            the list to set
     */
    public void setList(List<EquipoStock> list) {
        this.list = list;
    }

    /**
     * @return the header
     */
    public List<String> getHeader() {
        return header;
    }

    /**
     * @param header
     *            the header to set
     */
    public void setHeader(List<String> header) {
        this.header = header;
    }

}
