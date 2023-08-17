package es.gossan.gosbilling.cobros.devoluciones.co.business;

import java.io.IOException;

import org.apache.log4j.Logger;

import com.fasterxml.jackson.annotation.JsonInclude.Include;
import com.fasterxml.jackson.databind.ObjectMapper;

import es.gossan.core.business.exception.BusinessException;
import es.gossan.core.business.exception.RuleException;
import es.gossan.gosbilling.cobros.devoluciones.co.dto.DevolucionDTO;
import es.gossan.gosbilling.facturas.bi.dto.ErroresRecepcionCSBDTO;
import es.gossan.gosbilling.integration.mq.business.IMessageMQBusiness;
import es.gossan.gosbilling.integration.mq.dto.ConstantesMQ;
import es.gossan.gosbilling.integration.mq.dto.MessageMQDTO;
import es.gossan.gosbilling.integration.mq.dto.QueueMQDTO;
import es.gossan.gosbilling.integration.mq.dto.message.MessageDevolucionDTO;
import es.gossan.gosbilling.param.gs.business.IParamGSBusiness.Filters;
import es.gossan.gosbilling.param.gs.dto.FinalParamGSEnum;

public class MqDevolucionDecorator extends DevolucionAbstractDecorator {

    private static final Logger logger = Logger.getLogger(MqDevolucionDecorator.class);

    private IMessageMQBusiness messageMQBusiness;

    ObjectMapper mapper;

    public void init() {
        try {
            mapper = new ObjectMapper();
            mapper.setSerializationInclusion(Include.NON_NULL);

            cargarSeriesFacturacionListaNegra(FinalParamGSEnum.GESTIONDEUDA_MQ_SERIES_FACTURACION_LISTA_NEGRA);
        } catch (Exception ex) {
            logger.error(ex.getMessage(), ex);
        }
    }

    @Override
    protected ErroresRecepcionCSBDTO aplicarDevolucionDecorador(DevolucionDTO dto) throws BusinessException, RuleException {
        try {
            MessageDevolucionDTO messageDevolucion = new MessageDevolucionDTO();
            messageDevolucion.setDevolucion(dto);

            messageMQBusiness.create(new MessageMQDTO(mapper.writeValueAsString(messageDevolucion), new QueueMQDTO(ConstantesMQ.Queues.DEVOLUCION)));
        } catch (IOException ex) {
            logger.error(ex.getMessage(), ex);
        }

        return null;
    }

    @Override
    protected void cargarParametros(Filters paramFilters) {
        // No existen parámetros a caggar
    }

    public void setMessageMQBusiness(IMessageMQBusiness messageMQBusiness) {
        this.messageMQBusiness = messageMQBusiness;
    }
}
