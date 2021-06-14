package es.gossan.gosbilling.param.cc.test;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

import junit.framework.Assert;

import org.junit.Test;
import org.junit.runner.RunWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.test.context.ContextConfiguration;
import org.springframework.test.context.junit4.SpringJUnit4ClassRunner;

import es.gossan.gosbilling.param.cc.business.IAtributosBusiness;
import es.gossan.gosbilling.param.cc.dto.AtributosDTO;

/**
 * test para probar rowmapper de mybatis
 * 
 * @author jmsanchezmartagon
 * 
 */
@RunWith(SpringJUnit4ClassRunner.class)
@ContextConfiguration({ "/META-INF/test-application-config.xml" })
public class TestAtributos {

    @Autowired(required = true)
    private IAtributosBusiness atributosCCBusiness;

    @Test
    public void t00Create() {
        AtributosDTO item = null;
        try {
            item = atributosCCBusiness.create(new AtributosDTO(0L, "TestPrueba" + (new Date()).toString(), 0, 1));
        } catch (Exception e) {
            e.printStackTrace();
        }

        Assert.assertNotNull(item);
        Assert.assertNotNull(item.getId());
        Assert.assertNotNull(item.getName());
    }

    @Test
    public void t10Update() {
        AtributosDTO item = null;
        try {
            item = atributosCCBusiness.create(new AtributosDTO(0L, "Antes de Actualizar_" + (new Date()).toString(), 0, 1));
            item.setHistorico(1);
            item.setTipo(2);
            item.setName("Despues de actualizar" + (new Date()).toString());
            item = atributosCCBusiness.modify(item);
        } catch (Exception e) {
            e.printStackTrace();
        }

        Assert.assertNotNull(item);
        Assert.assertNotNull(item.getId());
        Assert.assertNotNull(item.getName());
    }

    @Test
    public void t20Delete() {
        AtributosDTO item = null;
        try {
            item = atributosCCBusiness.create(new AtributosDTO(0L, "TO DEL " + (new Date()).toString(), 0, 1));
            atributosCCBusiness.delete(item);
        } catch (Exception e) {
            e.printStackTrace();
        }

        Assert.assertNotNull(item);
    }

    @Test
    public void t40FindAll() {
        List<AtributosDTO> list = null;
        try {
            list = atributosCCBusiness.findAll(null);
        } catch (Exception e) {
            e.printStackTrace();
        }

        Assert.assertNotNull(list);
        Assert.assertFalse(list.isEmpty());
    }

    @Test
    public void t40Find() {
        List<AtributosDTO> list = null;
        try {
            AtributosDTO filtro = new AtributosDTO(null, "%t%", null, null);
            filtro.setExcluir(new ArrayList<Long>());
            list = atributosCCBusiness.find(filtro);
        } catch (Exception e) {
            e.printStackTrace();
        }

        Assert.assertNotNull(list);
        Assert.assertFalse(list.isEmpty());
    }

    @Test
    public void t40FindById() {
        AtributosDTO item = null;
        AtributosDTO searchit = null;
        try {
            item = atributosCCBusiness.create(new AtributosDTO(0L, "SEARCH BY ID " + (new Date()).toString(), 0, 1));

            searchit = atributosCCBusiness.findById(new AtributosDTO(item.getId(), null, null, null));
        } catch (Exception e) {
            e.printStackTrace();
        }

        Assert.assertNotNull(searchit);
        Assert.assertNotNull(searchit.getId());
        Assert.assertNotNull(searchit.getName());
        Assert.assertNotNull(searchit.getHistorico());
        Assert.assertNotNull(searchit.getTipo());

        Assert.assertTrue(searchit.getId().equals(item.getId()));
        Assert.assertTrue(searchit.getName().equals(item.getName()));
        Assert.assertTrue(searchit.getHistorico().equals(item.getHistorico()));
        Assert.assertTrue(searchit.getTipo().equals(item.getTipo()));

    }

}
