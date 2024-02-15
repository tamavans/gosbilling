/**
 * 
 */
package es.gossan.gosbilling.param.sp.bean;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Date;
import java.util.GregorianCalendar;
import java.util.List;

import jakarta.faces.application.FacesMessage;
import jakarta.faces.context.FacesContext;
import jakarta.faces.event.ActionEvent;

import org.apache.commons.lang3.StringUtils;
import org.apache.log4j.Logger;

import es.gossan.core.bean.BasicBean;
import es.gossan.core.business.exception.BusinessException;
import es.gossan.core.business.exception.RuleException;
import es.gossan.core.jsf.utils.StaticRed;
import es.gossan.core.utils.UtilsEnum;
import es.gossan.core.utils.UtilsMessagesEnum;
import es.gossan.gosbilling.param.gs.business.IParamGSBusiness;
import es.gossan.gosbilling.param.gs.dto.FinalParamGSEnum;
import es.gossan.gosbilling.param.gs.dto.ParamGSDTO;
import es.gossan.gosbilling.param.gs.dto.TipoGSEnum;

/**
 * @author jmsanchezmartagon
 * 
 */
public class ManagerHolidaysBean extends BasicBean {

    /**
     * serial uid
     */
    private static final long serialVersionUID = 1113923026597116920L;
    private static final Logger logger = Logger.getLogger(ManagerHolidaysBean.class);

    private IParamGSBusiness paramGSBusiness;
    private List<Date> list;
    private Date day;

    @Override
    public void init() {
        try {
            list = new ArrayList<Date>();
            ParamGSDTO param = paramGSBusiness.obtenerParametro(FinalParamGSEnum.CALENDARIO_FESTIVOS);
            if (param != null && !StringUtils.isBlank(param.getValor())) {
                GregorianCalendar g = new GregorianCalendar();
                // gcalIni.setTime(UtilsEnum.instance.limpiarFecha(new Date()));
                g.setTime(new Date());
                for (String sday : StringUtils.split(param.getValor(), ",")) {
                    try {
                        g.set(GregorianCalendar.DAY_OF_YEAR, Integer.parseInt(StringUtils.trim(sday)));
                        list.add(g.getTime());
                    } catch (Exception e) {
                        logger.error(e.getMessage(), e);
                    }
                }
            }
            Collections.sort(list);
        } catch (BusinessException e) {
            logger.error(e.getMessage(), e);
            FacesContext.getCurrentInstance().addMessage(null,
                    new FacesMessage(FacesMessage.SEVERITY_ERROR, StringUtils.EMPTY, UtilsMessagesEnum.instance.getError(e.getMessage())));
        }
    }

    public void anadir(ActionEvent evt) {
        if (day != null) {
            boolean encontrado = false;
            for (Date d : list) {
                if (encontrado = UtilsEnum.instance.equalsObject(d, day))
                    break;
            }
            if (!encontrado) {
                list.add(day);
                Collections.sort(list);
            }
            day = null;
        }
    }

    public void eliminar(ActionEvent evt) {
        Date item = (Date) evt.getComponent().getAttributes().get("ele");
        if (item != null) {
            list.remove(item);
            day = null;
        }
    }

    public String guardar() {
        String outcome = null;
        StringBuilder sbuild = new StringBuilder();
        if (list != null && !list.isEmpty()) {
            GregorianCalendar g = new GregorianCalendar();
            for (Date d : list) {
                g.setTime(d);
                sbuild.append(String.valueOf(g.get(GregorianCalendar.DAY_OF_YEAR))).append(",");
            }
            try {
                ParamGSDTO p = new ParamGSDTO();
                p.setKey(FinalParamGSEnum.CALENDARIO_FESTIVOS.getKey());
                p.setValor(StringUtils.substringBeforeLast(sbuild.toString(), ","));
                p.setTipo(TipoGSEnum.SIMPLE.getValue());
                paramGSBusiness.modify(p);
                outcome = StaticRed.HOME + StaticRed.JSF_STATIC_REDIRECT;
            } catch (BusinessException e) {
                logger.error(e.getMessage(), e);
                FacesContext.getCurrentInstance().addMessage(null,
                        new FacesMessage(FacesMessage.SEVERITY_ERROR, StringUtils.EMPTY, UtilsMessagesEnum.instance.getError(e.getMessage())));
            } catch (RuleException e) {
                logger.debug(e.getMessage(), e);
                FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY, e.getMessage()));
            }
        }
        return outcome;
    }

    /**
     * @return the paramGSBusiness
     */
    public final IParamGSBusiness getParamGSBusiness() {
        return paramGSBusiness;
    }

    /**
     * @param paramGSBusiness
     *            the paramGSBusiness to set
     */
    public final void setParamGSBusiness(IParamGSBusiness paramGSBusiness) {
        this.paramGSBusiness = paramGSBusiness;
    }

    /**
     * @return the list
     */
    public final List<Date> getList() {
        return list;
    }

    /**
     * @param list
     *            the list to set
     */
    public final void setList(List<Date> list) {
        this.list = list;
    }

    /**
     * @return the day
     */
    public final Date getDay() {
        return day;
    }

    /**
     * @param day
     *            the day to set
     */
    public final void setDay(Date day) {
        this.day = day;
    }
}
