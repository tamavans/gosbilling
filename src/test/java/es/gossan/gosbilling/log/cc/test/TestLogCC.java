package es.gossan.gosbilling.log.cc.test;

import junit.framework.Assert;

import org.junit.Test;
import org.junit.runner.RunWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.test.context.ContextConfiguration;
import org.springframework.test.context.junit4.SpringJUnit4ClassRunner;

import es.gossan.gosbilling.log.cc.business.ILogCCBusiness;
import es.gossan.gosbilling.log.cc.dto.LogCCDTO;

@RunWith(SpringJUnit4ClassRunner.class)
@ContextConfiguration({ "/META-INF/test-application-config.xml" })
public class TestLogCC {

    @Autowired(required = true)
    private ILogCCBusiness logCCBusiness;

    @Test
    public void t00Create() {
        LogCCDTO item = null;
        try {
            item = new LogCCDTO();
            item.setCodCliente("999999999");
            item.setCodAbonado("888888888");
            item.setTxtOperacion(String.valueOf(System.currentTimeMillis()) + ": Operación de alta en la clase de TEST");
            item = logCCBusiness.create(item);
        } catch (Exception e) {
            e.printStackTrace();
        }

        Assert.assertNotNull(item);
        Assert.assertNotNull(item.getTxtUsuario());
        Assert.assertNotNull(item.getTxtOperacion());
    }
}
