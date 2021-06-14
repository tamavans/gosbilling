package es.gossan.gosbilling.validaciones.cc.abonado;

import java.util.ArrayList;
import java.util.Date;

import org.apache.commons.lang3.StringUtils;

import es.gossan.core.business.exception.RuleException;
import es.gossan.core.utils.UtilsEnum;
import es.gossan.gosbilling.abonado.cc.dto.AbonadoAtributoCCDTO;
import es.gossan.gosbilling.abonado.cc.dto.AbonadosCCDTO;
import es.gossan.gosbilling.param.cc.dto.AtributosDTO;
import es.gossan.gosbilling.validaciones.cc.ValidarEntidades;

public class ValidarAbonadoWikiker implements ValidarEntidades<AbonadosCCDTO> {

    public static final long ATR_RADIUS = 1;
    public static final long ATR_PASSWD_RADIUS = 2;

    @Override
    public void validar(AbonadosCCDTO dto) throws RuleException {
        anadirAtributosRadius(dto);
    }

    /**
     * @param dto
     */
    private void anadirAtributosRadius(AbonadosCCDTO dto) {
        if (dto.getAtributos() != null && !dto.getAtributos().isEmpty()) {
            boolean encontradoRadius = false;
            boolean encontradoPassRadius = false;
            for (AbonadoAtributoCCDTO item : dto.getAtributos()) {
                if (item.getAtributo() != null && item.getAtributo().getId() != null) {
                    if (item.getAtributo().getId().longValue() == ATR_RADIUS) {
                        encontradoRadius = true;
                        if (StringUtils.isBlank(item.getName())) {
                            item.setName(UtilsEnum.instance.generarCadenaAleatoria(8));
                        }
                    } else {
                        if (item.getAtributo().getId().longValue() == ATR_PASSWD_RADIUS) {
                            encontradoPassRadius = true;
                            if (StringUtils.isBlank(item.getName())) {
                                item.setName(UtilsEnum.instance.generarCadenaAleatoria(10));
                            }
                        }
                    }
                }

                if (encontradoPassRadius && encontradoRadius) {
                    break;
                }
            }

            if (!encontradoRadius) {
                crearAtributoAleatorio(dto, ATR_RADIUS, UtilsEnum.instance.generarCadenaAleatoria(8));
            }
            if (!encontradoPassRadius) {
                crearAtributoAleatorio(dto, ATR_PASSWD_RADIUS, UtilsEnum.instance.generarCadenaAleatoria(10));
            }
        } else {
            crearAtributoAleatorio(dto, ATR_RADIUS, UtilsEnum.instance.generarCadenaAleatoria(8));
            crearAtributoAleatorio(dto, ATR_PASSWD_RADIUS, UtilsEnum.instance.generarCadenaAleatoria(10));
        }
    }

    /**
     * @param dto
     */
    private void crearAtributoAleatorio(AbonadosCCDTO dto, long idAtributo, String valor) {
        AbonadoAtributoCCDTO atributos = null;
        if (dto.getAtributos() == null) {
            dto.setAtributos(new ArrayList<AbonadoAtributoCCDTO>());
        }
        atributos = new AbonadoAtributoCCDTO();
        atributos.setAbonado(dto);
        atributos.setFecValor(new Date());
        atributos.setAtributo(new AtributosDTO(idAtributo, null));
        atributos.setName(valor);
        dto.getAtributos().add(atributos);
    }

}
