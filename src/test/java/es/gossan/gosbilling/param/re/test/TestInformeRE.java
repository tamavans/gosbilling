/**
 * 
 */
package es.gossan.gosbilling.param.re.test;

import java.io.IOException;
import java.io.InputStream;
import java.util.Date;
import java.util.List;

import junit.framework.Assert;

import org.apache.commons.io.IOUtils;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.test.context.ContextConfiguration;
import org.springframework.test.context.junit4.SpringJUnit4ClassRunner;

import es.gossan.gosbilling.param.re.business.IInformesREBusiness;
import es.gossan.gosbilling.param.re.dto.InformesREDTO;

/**
 * test para probar rowmapper de mybatis
 * 
 * @author jmsanchezmartagon
 * 
 */
@RunWith(SpringJUnit4ClassRunner.class)
@ContextConfiguration({ "/META-INF/test-application-config.xml" })
public class TestInformeRE {

    private static final String INF_NAME = "reportTest.xml";

    @Autowired(required = true)
    private IInformesREBusiness informesREBusiness;

    /**
     * obtiene el archivo de para subirlo a bbdd
     * 
     * @return
     */
    private String obtenerFichero() {
        try {
            InputStream is = this.getClass().getResourceAsStream(INF_NAME);
            return IOUtils.toString(is);
        } catch (IOException e) {
            return null;
        }
    }

    @Test
    public void t00Create() {
        InformesREDTO item = null;
        try {
            item = informesREBusiness.create(crearObjeto());
        } catch (Exception e) {
            e.printStackTrace();
        }

        Assert.assertNotNull(item);
        Assert.assertNotNull(item.getFichero());
        Assert.assertNotNull(item.getTipo());
    }

    /**
     * @return
     */
    private InformesREDTO crearObjeto() {
        return new InformesREDTO("NAME_NO_RepeAT" + System.nanoTime(), "TestPrueba" + (new Date()).toString(), obtenerFichero(), 1, 0l);
    }

    @Test
    public void t10Update() {
        InformesREDTO item = null;
        try {
            item = informesREBusiness.create(crearObjeto());
            item.setIndDescatalogado(0);
            item = informesREBusiness.modify(item);
        } catch (Exception e) {
            e.printStackTrace();
        }

        Assert.assertNotNull(item);
        Assert.assertNotNull(item.getFichero());
        Assert.assertNotNull(item.getTipo());
        Assert.assertNotNull(item.getIndDescatalogado());
    }

    @Test
    public void t20Delete() {
        InformesREDTO item = null;
        try {
            item = informesREBusiness.create(crearObjeto());
            informesREBusiness.delete(item);
        } catch (Exception e) {
            e.printStackTrace();
        }

        Assert.assertNotNull(item);
    }

    @Test
    public void t40FindAll() {
        List<InformesREDTO> list = null;
        try {
            list = informesREBusiness.findAll(null);
        } catch (Exception e) {
            e.printStackTrace();
        }

        Assert.assertNotNull(list);
        Assert.assertFalse(list.isEmpty());
    }

    @Test
    public void t40Find() {
        List<InformesREDTO> list = null;
        try {
            list = informesREBusiness.find(new InformesREDTO(null, "%t%"));
        } catch (Exception e) {
            e.printStackTrace();
        }

        Assert.assertNotNull(list);
        Assert.assertFalse(list.isEmpty());
    }

    @Test
    public void t40FindById() {
        InformesREDTO item = null;
        InformesREDTO searchit = null;
        try {
            item = informesREBusiness.create(crearObjeto());
            searchit = informesREBusiness.findById(new InformesREDTO(item.getFichero(), null));

        } catch (Exception e) {
            e.printStackTrace();
        }

        Assert.assertNotNull(searchit);
        Assert.assertNotNull(searchit.getFichero());
        Assert.assertNotNull(searchit.getDescription());

        Assert.assertTrue(searchit.getFichero().equals(item.getFichero()));
        Assert.assertTrue(searchit.getDescription().equals(item.getDescription()));

    }

    /**
     * @return the informesREBusiness
     */
    public IInformesREBusiness getInformesREBusiness() {
        return informesREBusiness;
    }

    /**
     * @param informesREBusiness
     *            the informesREBusiness to set
     */
    public void setInformesREBusiness(IInformesREBusiness informesREBusiness) {
        this.informesREBusiness = informesREBusiness;
    }

}
