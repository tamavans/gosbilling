package es.gossan.core.test.util;

import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;

import es.gossan.core.utils.validate.ValidateCIFNIF;

public class TestValidarCIFNIFNIE {

    private String[] CIFValidos;
    private String[] CIFIncorrectos;

    private String[] NIFValidos;
    private String[] NIFIncorrectos;

    private String[] NIEValidos;
    private String[] NIEIncorrectos;

    @Before
    public void initData() {
        CIFValidos = new String[] { "C7770783D", "J0464147H", "D60944790", "A27459817", "E13557582", "N56194566", "U9604645C", "K0746619F",
                "Q8439342J", "P6377953B" };
        CIFIncorrectos = new String[] { "asdfadsf", "1", null, ".", "*", ".*^", "79311212J", "C7770783kkkkkk", "J0464147P", "D60944790asdf" };

        NIFValidos = new String[] { "79311212J", "70482079M", "26700453Y", "86856877E", "67086231S", "02010887C", "68207333M", "77266842K",
                "06808904F", "41667608A", "85417810L", "24889905H" };
        NIFIncorrectos = new String[] { "asdfadsf", "1", null, ".", "*", ".*^", "12345678", "70482079k", "70482079ksssss",
                "000000000000000000000000000" };

        NIEValidos = new String[] { "Z7556409V", "X2283761E", "Y7766868N", "X0140448X", "Y9259865X" };
        NIEIncorrectos = new String[] { "asdfadsf", "1", null, ".", "*", ".*^", "Z75564090", "X2283761L", "X2283761Lasdfasdfasdfasdf" };
    }

    @Test
    public void t001_CIF_Valid() {
        for (String item : CIFValidos) {
            Assert.assertTrue(ValidateCIFNIF.instance.validateCif(item));
        }
    }

    @Test
    public void t002_CIF_NoValid() {
        for (String item : CIFIncorrectos) {
            Assert.assertFalse(ValidateCIFNIF.instance.validateCif(item));
        }
    }

    @Test
    public void t003_NIF_Valid() {
        for (String item : NIFValidos) {
            Assert.assertTrue(ValidateCIFNIF.instance.validarNIF(item));
        }
    }

    @Test
    public void t004_NIF_NoValid() {
        for (String item : NIFIncorrectos) {
            Assert.assertFalse(ValidateCIFNIF.instance.validarNIF(item));
        }
    }

    @Test
    public void t005_NIE_Valid() {
        for (String item : NIEValidos) {
            Assert.assertTrue("Error al validar nie --> " + item, ValidateCIFNIF.instance.validarNIE(item));
        }
    }

    @Test
    public void t006_NIE_NoValid() {
        for (String item : NIEIncorrectos) {
            Assert.assertFalse("Error nie incorrecto como valido --> " + item, ValidateCIFNIF.instance.validarNIE(item));
        }
    }
}
