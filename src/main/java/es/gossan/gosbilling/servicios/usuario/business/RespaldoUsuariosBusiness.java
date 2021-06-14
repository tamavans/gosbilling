package es.gossan.gosbilling.servicios.usuario.business;

import org.apache.commons.lang3.StringUtils;
import org.apache.log4j.Logger;

import es.gossan.core.business.AdapterBasicBusiness;
import es.gossan.gosbilling.servicios.usuario.dto.UsuarioUSDTO;
import es.gossan.gosbilling.servicios.usuario.mapper.UsuarioUSMapper;

public class RespaldoUsuariosBusiness extends AdapterBasicBusiness<UsuarioUSDTO, UsuarioUSMapper> implements IRespaldoUsuariosBusiness {

    /**
     * serial uid
     */
    private static final long serialVersionUID = -1307132528575561239L;

    private static final Logger logger = Logger.getLogger(RespaldoUsuariosBusiness.class);

    @Override
    public void init() {
    }

    public void save(UsuarioUSDTO dto) {
        if (dto != null && !StringUtils.isBlank(dto.getName()) && !StringUtils.isBlank(dto.getPasswd())) {
            try {
                Long count = getDao().exists(dto);
                if (count != null && count.longValue() > 0) {
                    getDao().update(dto);
                } else {
                    getDao().save(dto);
                }
            } catch (Exception ex) {
                logger.error(ex.getMessage(), ex);
            }
        }
    }

}
