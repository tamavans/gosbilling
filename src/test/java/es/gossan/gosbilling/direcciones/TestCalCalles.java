package es.gossan.gosbilling.direcciones;

import java.util.List;

import junit.framework.Assert;

import org.junit.Test;
import org.junit.runner.RunWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.test.context.ContextConfiguration;
import org.springframework.test.context.junit4.SpringJUnit4ClassRunner;

import es.gossan.gosbilling.direccion.cc.business.ICallCallesCCBusiness;
import es.gossan.gosbilling.direccion.cc.dto.CallCallesCCDTO;

/**
 * test para probar rowmapper de mybatis
 * 
 * @author jmsanchezmartagon
 * 
 */
@RunWith(SpringJUnit4ClassRunner.class)
@ContextConfiguration({ "/META-INF/test-application-config.xml" })
public class TestCalCalles {

    @Autowired(required = true)
    private ICallCallesCCBusiness callCallesCCBusiness;

    private CallCallesCCDTO createElment() {
        return new CallCallesCCDTO("%");
    }

    @Test
    public void t40FindAll() {
        List<CallCallesCCDTO> list = null;
        try {
            list = callCallesCCBusiness.findAll(null);
        } catch (Exception e) {
            e.printStackTrace();
        }

        Assert.assertNotNull(list);
        Assert.assertFalse(list.isEmpty());
    }

    @Test
    public void t40Find() {
        List<CallCallesCCDTO> list = null;
        try {
            CallCallesCCDTO dto = createElment();
            dto.setName("%t%");
            list = callCallesCCBusiness.find(dto);
        } catch (Exception e) {
            e.printStackTrace();
        }

        Assert.assertNotNull(list);
        Assert.assertFalse(list.isEmpty());
    }

}
