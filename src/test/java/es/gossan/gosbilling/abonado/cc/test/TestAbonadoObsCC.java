/**
 * 
 */
package es.gossan.gosbilling.abonado.cc.test;

import java.util.List;

import junit.framework.Assert;

import org.junit.Test;
import org.junit.runner.RunWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.test.context.ContextConfiguration;
import org.springframework.test.context.junit4.SpringJUnit4ClassRunner;

import es.gossan.gosbilling.abonado.cc.business.IAbonadoObsCCBusiness;
import es.gossan.gosbilling.abonado.cc.dto.AbonadoObsCCDTO;
import es.gossan.gosbilling.abonado.cc.dto.AbonadosCCDTO;
import es.gossan.gosbilling.ge.dto.MotivosOperGEDTO;

/**
 * @author jmsanchezmartagon
 * 
 */

@RunWith(SpringJUnit4ClassRunner.class)
@ContextConfiguration({ "/META-INF/test-application-config.xml" })
public class TestAbonadoObsCC {

    @Autowired(required = true)
    private IAbonadoObsCCBusiness abonadoObsCCBusiness;

    @Test
    public void t00Create() {
        AbonadoObsCCDTO item = null;
        try {
            item = abonadoObsCCBusiness.create(crearItem());
        } catch (Exception e) {
            e.printStackTrace();
            Assert.assertTrue(false);
        }

        Assert.assertNotNull(item);
        Assert.assertNotNull(item.getCodSec());
    }

    @Test
    public void t40Find() {
        List<AbonadoObsCCDTO> list = null;
        try {
            AbonadoObsCCDTO filtro = new AbonadoObsCCDTO();
            filtro.setTxtOperacion("OP");
            list = abonadoObsCCBusiness.find(filtro);
        } catch (Exception e) {
            e.printStackTrace();
        }

        Assert.assertNotNull(list);
        Assert.assertFalse(list.isEmpty());
    }

    private AbonadoObsCCDTO crearItem() {
        AbonadoObsCCDTO ab = new AbonadoObsCCDTO();
        ab.setAbonado(new AbonadosCCDTO(3l));
        ab.setMotivo(new MotivosOperGEDTO());
        ab.getMotivo().setId(1l);
        ab.setTxtObservacion("Observaciones");
        ab.setTxtOperacion("OP");

        return ab;
    }
}
