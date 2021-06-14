/**
 * 
 */
package es.gossan.gosbilling.clientes.cc.test;

import java.util.List;

import junit.framework.Assert;

import org.junit.Test;
import org.junit.runner.RunWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.test.context.ContextConfiguration;
import org.springframework.test.context.junit4.SpringJUnit4ClassRunner;

import es.gossan.gosbilling.clientes.cc.business.ITipoIdentificadorCCBusiness;
import es.gossan.gosbilling.clientes.cc.dto.TipoIdentificadorCCDTO;

/**
 * @author jmsanchezmartagon
 * 
 */
@RunWith(SpringJUnit4ClassRunner.class)
@ContextConfiguration({ "/META-INF/test-application-config.xml" })
public class TestTipoIdentificador {

    @Autowired(required = true)
    private ITipoIdentificadorCCBusiness tipoIdentificadorCCBusiness;

    @Test
    public void t40FindAll() {
        List<TipoIdentificadorCCDTO> list = null;
        try {
            list = tipoIdentificadorCCBusiness.findAll(null);
        } catch (Exception e) {
            e.printStackTrace();
        }

        Assert.assertNotNull(list);
        Assert.assertFalse(list.isEmpty());
    }

    @Test
    public void t40Find() {
        List<TipoIdentificadorCCDTO> list = null;
        try {
            TipoIdentificadorCCDTO dto = new TipoIdentificadorCCDTO();
            dto.setName("%a%");
            list = tipoIdentificadorCCBusiness.find(dto);
        } catch (Exception e) {
            e.printStackTrace();
        }

        Assert.assertNotNull(list);
        Assert.assertFalse(list.isEmpty());
    }

    @Test
    public void t40FindById() {
        TipoIdentificadorCCDTO item = null;
        try {
            item = new TipoIdentificadorCCDTO(1l, null);
            item = tipoIdentificadorCCBusiness.findById(item);
        } catch (Exception e) {
            e.printStackTrace();
        }

        Assert.assertNotNull(item);
        Assert.assertNotNull(item.getId());
        Assert.assertNotNull(item.getName());
    }

}
