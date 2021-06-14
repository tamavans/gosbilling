package es.gossan.gosbilling.abonado.cc.bean;

import java.util.ArrayList;
import java.util.List;

import javax.faces.application.FacesMessage;
import javax.faces.context.FacesContext;

import org.apache.commons.lang3.StringUtils;

import es.gossan.core.utils.FinalKeyPropertiesEnum;
import es.gossan.core.utils.UtilsEnum;
import es.gossan.core.utils.UtilsMessagesEnum;
import es.gossan.gosbilling.abonado.cc.dto.AbonadoArticuloCCDTO;

public class ValidarArticuloAbonado {

    public static final String SUFIJO = "#";

    public static final String PREFIJO = "#";

    private boolean genCargoExtra = false;

    public static final ValidarArticuloAbonado newInstance(boolean genCargoExtra) {
        return new ValidarArticuloAbonado(genCargoExtra);
    }

    public ValidarArticuloAbonado(boolean genCargoExtra) {
        this.genCargoExtra = genCargoExtra;
    }

    public boolean validar(FacesContext fc, List<AbonadoArticuloCCDTO> list) {
        boolean valido = true;

        // v auxiliar para anotar todas las referencias y controlar que no se repitan.
        List<String> referencias = new ArrayList<String>();

        if (list != null && !list.isEmpty()) {
            for (AbonadoArticuloCCDTO item : list) {
                if (item.getArticulo() == null || item.getArticulo().getId() == null) {

                    valido = false;
                    fc.addMessage(
                            null,
                            new FacesMessage(FacesMessage.SEVERITY_ERROR, StringUtils.EMPTY, UtilsMessagesEnum.instance
                                    .getMessage(FinalKeyPropertiesEnum.MESSAGE_ABONADO_VALIDAR_ARTICULO)));
                    break;
                } else {
                    if (item.getArticulo().getNumAtributos() != null && item.getArticulo().getNumAtributos().longValue() > 0) {
                        if (StringUtils.isBlank(item.getRefArticulo())
                                || (StringUtils.startsWith(item.getRefArticulo(), PREFIJO) && StringUtils.endsWith(item.getRefArticulo(), SUFIJO))) {
                            valido = false;
                            fc.addMessage(
                                    null,
                                    new FacesMessage(FacesMessage.SEVERITY_ERROR, StringUtils.EMPTY, UtilsMessagesEnum.instance
                                            .getMessage(FinalKeyPropertiesEnum.MESSAGE_ABONADO_VALIDAR_ARTICULO)));
                            break;
                        }
                    }
                }

                if (item.getFecDesinst() == null && !StringUtils.isBlank(item.getRefArticulo())) {
                    if (item.getArticulo().getNumAtributos() != null && item.getArticulo().getNumAtributos().intValue() > 0) {
                        if (referencias.contains(item.getRefArticulo())) {
                            valido = false;
                            fc.addMessage(
                                    null,
                                    new FacesMessage(FacesMessage.SEVERITY_ERROR, StringUtils.EMPTY, UtilsMessagesEnum.instance
                                            .getMessage(FinalKeyPropertiesEnum.MESSAGE_ABONADO_VALIDAR_REFERENCIAS)));
                            break;
                        } else {
                            referencias.add(item.getRefArticulo());
                        }
                    }
                }

                if (item.getFecInst() == null && item.getFecDesinst() != null) {
                    fc.addMessage(
                            null,
                            new FacesMessage(FacesMessage.SEVERITY_ERROR, StringUtils.EMPTY, UtilsMessagesEnum.instance
                                    .getMessage(FinalKeyPropertiesEnum.MESSAGE_ABONADO_VALIDAR_FECHA_DESINSTALACION)));
                    valido = false;
                    break;
                }

                if (item.getFecInst() != null
                        && item.getFecDesinst() != null
                        && !(item.getFecInst().before(item.getFecDesinst()) || UtilsEnum.instance.equalsObject(item.getFecInst(),
                                item.getFecDesinst()))) {
                    FacesContext.getCurrentInstance().addMessage(
                            null,
                            new FacesMessage(FacesMessage.SEVERITY_ERROR, StringUtils.EMPTY, UtilsMessagesEnum.instance
                                    .getMessage(FinalKeyPropertiesEnum.MESSAGE_ABONADO_VALIDAR_FECHAS_INSTAL_DESINSTAL)));
                    valido = false;
                    break;
                }

                if (genCargoExtra && item.getArticulo().getIndGenCargoExtra() != null && item.getArticulo().getIndGenCargoExtra() == 1
                        && item.getArticulo().getImpVenta() != null && (item.getCargosExtra() == null || item.getCargosExtra().getId() == null)) {

                    if ((item.getNumUnidades() == null || item.getNumUnidades().intValue() < 1)) {
                        fc.addMessage(
                                null,
                                new FacesMessage(FacesMessage.SEVERITY_ERROR, StringUtils.EMPTY, UtilsMessagesEnum.instance
                                        .getMessage(FinalKeyPropertiesEnum.MESSAGE_ABONADO_VALIDAR_NUM_UNIDADES)));
                        valido = false;
                        break;
                    }
                }
            }
        }

        return valido;
    }
}
