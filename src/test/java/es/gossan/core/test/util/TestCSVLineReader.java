package es.gossan.core.test.util;

import org.apache.commons.lang3.StringUtils;
import org.junit.Assert;
import org.junit.Test;

import es.gossan.core.utils.CSVLine;

public class TestCSVLineReader {

    private final char SEPARATOR = ';';

    @Test
    public void t001() {
        String line = new StringBuilder().append(SEPARATOR).append(SEPARATOR).append(SEPARATOR).toString();

        String[] result = CSVLine.reader.match(line, SEPARATOR);
        Assert.assertNotNull(result);
        Assert.assertTrue(result.length == 4);

        for (String s : result) {
            Assert.assertTrue(s, StringUtils.isBlank(s));
        }
    }

    @Test
    public void t002() {
        String line = "" + SEPARATOR + "ab" + SEPARATOR + "" + SEPARATOR + "abcd";

        String[] result = CSVLine.reader.match(line, SEPARATOR);
        Assert.assertNotNull(result);
        Assert.assertTrue(result.length == 4);

        String s = result[0];
        Assert.assertTrue(s, StringUtils.isBlank(s));
        s = result[1];
        Assert.assertTrue(s, !StringUtils.isBlank(s));
        s = result[2];
        Assert.assertTrue(s, StringUtils.isBlank(s));
        s = result[3];
        Assert.assertTrue(s, !StringUtils.isBlank(s));
    }

    @Test
    public void t003() {
        String line = "" + SEPARATOR + "ab" + SEPARATOR + "" + SEPARATOR + "abcd";

        String[] result = CSVLine.reader.match(line, SEPARATOR);
        Assert.assertNotNull(result);
        Assert.assertTrue(result.length == 4);

        String s = result[0];
        Assert.assertTrue(s, StringUtils.isBlank(s));
        s = result[1];
        Assert.assertTrue(s, !StringUtils.isBlank(s));
        s = result[2];
        Assert.assertTrue(s, StringUtils.isBlank(s));
        s = result[3];
        Assert.assertTrue(s, !StringUtils.isBlank(s));
    }

    @Test
    public void t004() {
        String line = "";

        String[] result = CSVLine.reader.match(line, SEPARATOR);
        Assert.assertNull(result);
    }

    @Test
    public void t005() {
        String line = "'" + SEPARATOR + "asdf" + SEPARATOR + "asdf";

        String[] result = CSVLine.reader.match(line, SEPARATOR);
        Assert.assertNotNull(result);
        Assert.assertTrue(result.length == 1);
    }

    @Test
    public void t006() {
        String line = "'" + SEPARATOR + "asdf\"" + SEPARATOR + "asdf";

        String[] result = CSVLine.reader.match(line, SEPARATOR);
        Assert.assertNotNull(result);
        Assert.assertTrue(result.length == 1);
    }

    @Test
    public void t007() {
        String line = "'" + SEPARATOR + "asd'f" + SEPARATOR + "asdf";

        String[] result = CSVLine.reader.match(line, SEPARATOR);
        Assert.assertNotNull(result);
        Assert.assertTrue(result.length == 2);
        String s = result[0];
        Assert.assertTrue(s, !StringUtils.isBlank(s));
        Assert.assertTrue(s, s.length() == 5);
        s = result[1];
        Assert.assertTrue(s, !StringUtils.isBlank(s));
        Assert.assertTrue(s, s.length() == 4);
    }

    @Test
    public void t008() {
        String line = "'" + SEPARATOR + "a\"s\"d'" + SEPARATOR + "asdf" + SEPARATOR + "\"asd'f\"";

        String[] result = CSVLine.reader.match(line, SEPARATOR);
        Assert.assertNotNull(result);
        Assert.assertTrue(result.length == 3);
        String s = result[0];
        Assert.assertTrue(s, !StringUtils.isBlank(s));
        Assert.assertTrue(s, s.length() == 6);
        s = result[1];
        Assert.assertTrue(s, !StringUtils.isBlank(s));
        Assert.assertTrue(s, s.length() == 4);
        s = result[2];
        Assert.assertTrue(s, !StringUtils.isBlank(s));
        Assert.assertTrue(s, s.length() == 5);
    }

    @Test
    public void t009() {
        String line = "1" + SEPARATOR + "2" + SEPARATOR + "3";

        String[] result = CSVLine.reader.match(line, null);
        Assert.assertNotNull(result);
        Assert.assertTrue(result.length == 1);
        String s = result[0];
        Assert.assertTrue(s, !StringUtils.isBlank(s));
        Assert.assertTrue(s, s.length() == 5);
    }

    @Test
    public void t010() {
        String line = "" + SEPARATOR + "2" + SEPARATOR + "3'";

        String[] result = CSVLine.reader.match(line, SEPARATOR);
        Assert.assertNotNull(result);
        Assert.assertTrue(result.length == 3);
        String s = result[0];
        Assert.assertTrue(s, StringUtils.isBlank(s));
        s = result[1];
        Assert.assertTrue(s, !StringUtils.isBlank(s));
        Assert.assertTrue(s, s.length() == 1);
        s = result[2];
        Assert.assertTrue(s, !StringUtils.isBlank(s));
        Assert.assertTrue(s, s.length() == 2);
    }

    @Test
    public void t011() {
        String line = "\"asdfadsf\"" + SEPARATOR + "2" + SEPARATOR + "3" + SEPARATOR + "";

        String[] result = CSVLine.reader.match(line, SEPARATOR);
        Assert.assertNotNull(result);
        Assert.assertTrue(result.length == 4);
        String s = result[0];
        Assert.assertTrue(s, !StringUtils.isBlank(s));
        Assert.assertTrue(s, s.length() == 8);
        s = result[1];
        Assert.assertTrue(s, !StringUtils.isBlank(s));
        Assert.assertTrue(s, s.length() == 1);
        s = result[2];
        Assert.assertTrue(s, !StringUtils.isBlank(s));
        Assert.assertTrue(s, s.length() == 1);
        s = result[3];
        Assert.assertTrue(s, StringUtils.isBlank(s));
    }

    @Test
    public void t012() {
        String line = "" + SEPARATOR + "2" + SEPARATOR + "3\"";

        String[] result = CSVLine.reader.match(line, SEPARATOR);
        Assert.assertNotNull(result);
        Assert.assertTrue(result.length == 3);
        String s = result[0];
        Assert.assertTrue(s, StringUtils.isBlank(s));
        s = result[1];
        Assert.assertTrue(s, !StringUtils.isBlank(s));
        Assert.assertTrue(s, s.length() == 1);
        s = result[2];
        Assert.assertTrue(s, !StringUtils.isBlank(s));
        Assert.assertTrue(s, s.length() == 2);
    }

    @Test
    public void t013() {
        String line = "\"::::::\"" + SEPARATOR + "2" + SEPARATOR + "3\"";

        String[] result = CSVLine.reader.match(line, SEPARATOR);
        Assert.assertNotNull(result);
        Assert.assertTrue(result.length == 3);
        String s = result[0];
        Assert.assertTrue(s, !StringUtils.isBlank(s));
        Assert.assertTrue(s, s.length() == 6);
        s = result[1];
        Assert.assertTrue(s, !StringUtils.isBlank(s));
        Assert.assertTrue(s, s.length() == 1);
        s = result[2];
        Assert.assertTrue(s, !StringUtils.isBlank(s));
        Assert.assertTrue(s, s.length() == 2);
    }

    @Test
    public void t014() {
        String line = "\":::':::\"" + SEPARATOR + "2" + SEPARATOR + "3\"";

        String[] result = CSVLine.reader.match(line, SEPARATOR);
        Assert.assertNotNull(result);
        Assert.assertTrue(result.length == 3);
        String s = result[0];
        Assert.assertTrue(s, !StringUtils.isBlank(s));
        Assert.assertTrue(s, s.length() == 7);
        s = result[1];
        Assert.assertTrue(s, !StringUtils.isBlank(s));
        Assert.assertTrue(s, s.length() == 1);
        s = result[2];
        Assert.assertTrue(s, !StringUtils.isBlank(s));
        Assert.assertTrue(s, s.length() == 2);
    }

    @Test
    public void t015() {
        String line = "\":::'::':\"" + SEPARATOR + "2" + SEPARATOR + "3\"";

        String[] result = CSVLine.reader.match(line, SEPARATOR);
        Assert.assertNotNull(result);
        Assert.assertTrue(result.length == 3);
        String s = result[0];
        Assert.assertTrue(s, !StringUtils.isBlank(s));
        Assert.assertTrue(s, s.length() == 8);
        s = result[1];
        Assert.assertTrue(s, !StringUtils.isBlank(s));
        Assert.assertTrue(s, s.length() == 1);
        s = result[2];
        Assert.assertTrue(s, !StringUtils.isBlank(s));
        Assert.assertTrue(s, s.length() == 2);
    }
}
