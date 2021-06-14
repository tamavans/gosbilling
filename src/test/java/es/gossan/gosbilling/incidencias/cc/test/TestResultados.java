package es.gossan.gosbilling.incidencias.cc.test;

import java.util.Date;
import java.util.List;
import java.util.UUID;

import junit.framework.Assert;

import org.junit.Test;
import org.junit.runner.RunWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.test.context.ContextConfiguration;
import org.springframework.test.context.junit4.SpringJUnit4ClassRunner;

import es.gossan.gosbilling.incidencias.sp.business.IResultadoFinalSPBusiness;
import es.gossan.gosbilling.incidencias.sp.dto.ResultadoFinalSPDTO;

@RunWith(SpringJUnit4ClassRunner.class)
@ContextConfiguration({ "/META-INF/test-application-config.xml" })
public class TestResultados {

    @Autowired(required = true)
    private IResultadoFinalSPBusiness resultadoFinalSPBusiness;

    private ResultadoFinalSPDTO createDTO() {
        String name = UUID.randomUUID().toString();
        ResultadoFinalSPDTO res = new ResultadoFinalSPDTO();
        res.setName(name.length() > 250 ? name.substring(0, 250) : name);
        return res;
    }

    @Test
    public void t00Create() {
        ResultadoFinalSPDTO item = null;
        try {
            item = resultadoFinalSPBusiness.create(createDTO());
        } catch (Exception e) {
            e.printStackTrace();
        }

        Assert.assertNotNull(item);
        Assert.assertNotNull(item.getId());
        Assert.assertNotNull(item.getName());
    }

    @Test
    public void t10Update() {
        ResultadoFinalSPDTO item = null;
        try {
            item = resultadoFinalSPBusiness.create(createDTO());
            item.setName("Despues de actualizar" + (new Date()).toString());
            item = resultadoFinalSPBusiness.modify(item);
        } catch (Exception e) {
            e.printStackTrace();
        }

        Assert.assertNotNull(item);
        Assert.assertNotNull(item.getId());
        Assert.assertNotNull(item.getName());
    }

    @Test
    public void t20Delete() {
        ResultadoFinalSPDTO item = null;
        try {
            item = resultadoFinalSPBusiness.create(createDTO());
            resultadoFinalSPBusiness.delete(item);
        } catch (Exception e) {
            e.printStackTrace();
        }

        Assert.assertNotNull(item);
    }

    @Test
    public void t40FindAll() {
        List<ResultadoFinalSPDTO> list = null;
        try {
            list = resultadoFinalSPBusiness.findAll(null);
        } catch (Exception e) {
            e.printStackTrace();
        }

        Assert.assertNotNull(list);
        Assert.assertFalse(list.isEmpty());
    }

    @Test
    public void t40Find() {
        List<ResultadoFinalSPDTO> list = null;
        try {
            list = resultadoFinalSPBusiness.find(new ResultadoFinalSPDTO(null, "%a%"));
        } catch (Exception e) {
            e.printStackTrace();
        }

        Assert.assertNotNull(list);
        Assert.assertFalse(list.isEmpty());
    }

    @Test
    public void t40FindById() {
        ResultadoFinalSPDTO item = null;
        ResultadoFinalSPDTO searchit = null;
        try {
            item = resultadoFinalSPBusiness.create(createDTO());

            searchit = resultadoFinalSPBusiness.findById(new ResultadoFinalSPDTO(item.getId(), null));
        } catch (Exception e) {
            e.printStackTrace();
        }

        Assert.assertNotNull(searchit);
        Assert.assertNotNull(searchit.getId());
        Assert.assertNotNull(searchit.getName());

        Assert.assertTrue(searchit.getId().equals(item.getId()));
        Assert.assertTrue(searchit.getName().equals(item.getName()));

    }
}
