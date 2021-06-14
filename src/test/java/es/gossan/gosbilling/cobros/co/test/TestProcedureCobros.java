package es.gossan.gosbilling.cobros.co.test;

import org.junit.Assert;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.test.context.ContextConfiguration;
import org.springframework.test.context.junit4.SpringJUnit4ClassRunner;

import es.gossan.gosbilling.cobros.co.business.ICollectionCOBusiness;
import es.gossan.gosbilling.cobros.co.dto.CollectionsCODTO;

@RunWith(SpringJUnit4ClassRunner.class)
@ContextConfiguration({ "/META-INF/test-application-config.xml" })
public class TestProcedureCobros {

    @Autowired(required = true)
    private ICollectionCOBusiness collectionCOBusiness;

    @Test
    public void t50Procedures() {
        Integer result = null;
        try {
            CollectionsCODTO dto = new CollectionsCODTO();

            result = collectionCOBusiness.bfnDesAplicarPago(dto);
            Assert.assertNotNull(result);
        } catch (Exception e) {
            e.printStackTrace();
            Assert.assertTrue(false);
        }
    }

}
