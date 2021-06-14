package es.gossan.gosbilling.validaciones.cc.abonado;

import java.util.Date;

import org.apache.commons.lang3.StringUtils;

import es.gossan.core.business.exception.RuleException;
import es.gossan.core.utils.FinalKeyPropertiesEnum;
import es.gossan.core.utils.UtilsMessagesEnum;
import es.gossan.gosbilling.abonado.cc.dto.AbonadoArticuloCCDTO;
import es.gossan.gosbilling.abonado.cc.dto.AbonadoAtributoCCDTO;
import es.gossan.gosbilling.abonado.cc.dto.AbonadoServicioCCDTO;
import es.gossan.gosbilling.abonado.cc.dto.AbonadosCCDTO;
import es.gossan.gosbilling.validaciones.cc.ValidarEntidades;

public class ValidarAbonadoOnly implements ValidarEntidades<AbonadosCCDTO> {

    private static final int ATRIBUTO_COMERCIAL = 12;
    private static final int SERVICIO_BONIFICACION = 31;
    private static final int ARTICULO_ = 10004; // pendiente ver???

    @Override
    public void validar(AbonadosCCDTO dto) throws RuleException {
        if (dto != null) {
            // validarFechaPermanencia(dto);
            validarComercial(dto);
            validarFechaHastaBonificacion(dto);
            validarArticulo(dto);
        }
    }

    private void validarArticulo(AbonadosCCDTO dto) throws RuleException {
        if (dto.getArticulos() != null && !dto.getArticulos().isEmpty()) {
            for (AbonadoArticuloCCDTO item : dto.getArticulos()) {
                if (item.getArticulo() != null && item.getArticulo().getId() != null && item.getArticulo().getId() == ARTICULO_) {
                    if (!StringUtils.isBlank(item.getNumSerie()) && validarIP(item.getNumSerie())) {
                        throw new RuleException(FinalKeyPropertiesEnum.VE_ABONADO_ONLY_ARTICULO_IP);
                    }
                }
            }
        }
    }

    private boolean validarIP(String numSerie) {
        String[] ip = numSerie.split("\\.");
        boolean validar = false;
        if (ip.length == 4) {

            try {
                validar = true;
                for (int i = 0; i < 4 && validar; i++) {
                    validar = Integer.parseInt(ip[i]) < 256;
                }
            } catch (Exception e) {
                validar = false;
            }
        }
        return validar;

    }

    private void validarFechaHastaBonificacion(AbonadosCCDTO dto) throws RuleException {
        if (dto.getServicios() != null && !dto.getServicios().isEmpty()) {
            for (AbonadoServicioCCDTO item : dto.getServicios()) {
                if (item.getServicio() != null && item.getServicio().getId() == SERVICIO_BONIFICACION) {
                    if (item.getFecHasta() == null) {
                        throw new RuleException(UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.VE_ABONADO_ONLY_SERVICIO_BONIFICACION));
                    }
                    break;
                }
            }
        }
    }

    private void validarComercial(AbonadosCCDTO dto) throws RuleException {
        if (dto.getAtributos() != null && !dto.getAtributos().isEmpty()) {
            for (AbonadoAtributoCCDTO item : dto.getAtributos()) {
                if (item.getAtributo().getId() == ATRIBUTO_COMERCIAL) {
                    if (StringUtils.isBlank(item.getName())) {
                        item.setName("NO ASIGNADO");
                        item.setFecValor(new Date());
                    }
                    break;
                }
            }
        }
    }

}
