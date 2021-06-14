package es.gossan.gosbilling.test.location;

import java.util.List;

import junit.framework.Assert;

import org.junit.Test;
import org.junit.runner.RunWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.test.context.ContextConfiguration;
import org.springframework.test.context.junit4.SpringJUnit4ClassRunner;

import es.gossan.gosbilling.direccion.ge.business.ILocalidadGEBusiness;
import es.gossan.gosbilling.direccion.ge.dto.LocalidadGEDTO;

/**
 * test para probar rowmapper de mybatis
 * 
 * @author jmsanchezmartagon
 * 
 */
@RunWith(SpringJUnit4ClassRunner.class)
@ContextConfiguration({ "/META-INF/test-application-config.xml" })
public class TestLocalidad {

    @Autowired(required = true)
    private ILocalidadGEBusiness localidadGEBusiness;

    @Test
    public void find() {
        List<LocalidadGEDTO> list = null;
        try {
            LocalidadGEDTO filtro = new LocalidadGEDTO();
            filtro.setName("%a%");
            list = localidadGEBusiness.obtenerCombo(filtro);
        } catch (Exception e) {
            e.printStackTrace();
            Assert.assertTrue(false);
        }

        Assert.assertNotNull(list);
        Assert.assertFalse(!list.isEmpty());
    }
}
