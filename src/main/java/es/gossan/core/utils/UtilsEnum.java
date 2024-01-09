package es.gossan.core.utils;

import java.io.IOException;
import java.io.Serializable;
import java.io.StringReader;
import java.io.StringWriter;
import java.lang.reflect.Field;
import java.nio.charset.StandardCharsets;
import java.security.SecureRandom;
import java.security.cert.CertificateException;
import java.security.cert.X509Certificate;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.OffsetDateTime;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.Comparator;
import java.util.Date;
import java.util.GregorianCalendar;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.TimeZone;
import java.util.concurrent.TimeUnit;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import javax.faces.model.SelectItem;
import javax.net.ssl.SSLContext;
import javax.net.ssl.SSLException;
import javax.net.ssl.SSLSession;
import javax.net.ssl.SSLSocket;
import javax.net.ssl.TrustManager;
import javax.net.ssl.X509TrustManager;
import javax.xml.bind.JAXB;

import org.apache.commons.lang3.StringUtils;
import org.apache.http.client.HttpClient;
import org.apache.http.conn.ClientConnectionManager;
import org.apache.http.conn.scheme.Scheme;
import org.apache.http.conn.scheme.SchemeRegistry;
import org.apache.http.conn.ssl.SSLSocketFactory;
import org.apache.http.conn.ssl.X509HostnameVerifier;
import org.apache.http.impl.client.DefaultHttpClient;
import org.apache.http.impl.conn.PoolingClientConnectionManager;

import es.gossan.core.dto.BasicDTO;
import es.gossan.gosbilling.param.cc.business.Constantes;
import es.gossan.gosbilling.tarificacion.ra.dto.PlanTarifRADTO;

public enum UtilsEnum {
    instance;

    public static final String TOKEN_COMA = ",";
    public static final String TOKEN_PTOCOMA = ";";
    public static final String DATE_FORMAT = "dd/MM/yyyy";
    public static final String MYEAR_FORMAT = "MM/yyyy";
    public static final String EXTEND_DATE_FORMAT = "dd/MM/yyyy HH:mm:ss";
    private static final String COMODIN_LIKE_SQL = "%";
    private static final String espacio = "qwertyuipasdfghjklzxcvbnm123456789QWERTYUIPASDFGHJKLZXCVBNM";

    public final Comparator<BasicDTO> BASIC_COMPARTATOR = new Comparator<BasicDTO>() {

        @Override
        public int compare(BasicDTO o1, BasicDTO o2) {
            if (o1 == o2)
                return 0;
            if (o1 != null && o2 == null)
                return 1;
            if (o2 != null && o1 == null)
                return -1;

            if (o1.getId() == o2.getId())
                return 0;
            if (o1.getId() != null && o2.getId() == null)
                return 1;
            if (o2.getId() != null && o1.getId() == null)
                return -1;

            return o1.getId().compareTo(o2.getId());
        }

    };

    /**
     * Transforma un listado de Basic DTO en SelectItems
     * 
     * @param list
     *            listado de DTO
     * @return listado de SelectItem
     */
    public <E extends BasicDTO> List<SelectItem> parser2SelectItem(List<E> list) {
        List<SelectItem> result = new ArrayList<SelectItem>();
        if (list != null && !list.isEmpty()) {
            for (BasicDTO dto : list) {
                result.add(new SelectItem(dto.getId(), dto.getName()));
            }
        }
        return result;
    }

    /**
     * Transforma un listado de Basic DTO en SelectItems
     * 
     * @param list
     *            listado de DTO
     * @param items
     *            listado de elementos que se pueden añadir / eliminar
     * @param operador
     *            indicador de operación true añade, false elimina
     * @return listado de SelectItem
     */
    public <E extends BasicDTO> List<SelectItem> parser2SelectItem(List<E> list, List<Long> items, boolean operador) {
        List<SelectItem> result = new ArrayList<SelectItem>();
        if (list != null && !list.isEmpty()) {
            for (BasicDTO dto : list) {
                if (!(operador ^ (items != null && items.contains(dto.getId())))) {
                    result.add(new SelectItem(dto.getId(), dto.getName()));
                }

            }
        }
        return result;
    }

    public String settingFilter(String value, Integer filterType) {
        if (!StringUtils.isBlank(value)) {
            if (filterType == null) {
                filterType = 1;
            }
            switch (filterType) {
                case 0:
                    value = value + COMODIN_LIKE_SQL;
                    break;
                case 1:
                    value = COMODIN_LIKE_SQL + value + COMODIN_LIKE_SQL;
                    break;
                case 2:
                    value = COMODIN_LIKE_SQL + value;
                    break;
                // Case 3: busqueda exacta, nada que hacer.
            }
        } else {
            return null;
        }
        return value;
    }

    public final boolean validarParametroNumerico(String param) {
        if (!StringUtils.isBlank(param)) {
            try {
                Long.parseLong(param);
                return true;
            } catch (NumberFormatException nfe) {
            }
        }
        return false;

    }

    @SuppressWarnings("unchecked")
    public <T extends Serializable> T clone(T jaxbObject) {
        StringWriter xml = new StringWriter();
        JAXB.marshal(jaxbObject, xml);
        StringReader reader = new StringReader(xml.toString());
        return (T) JAXB.unmarshal(reader, jaxbObject.getClass());
    }

    /*
     * 
     * public <T extends Serializable> T clone(T jaxbObject) { T object = null; ByteArrayOutputStream out = new ByteArrayOutputStream();
     * ObjectOutputStream o; try { o = new ObjectOutputStream(out); o.writeObject(jaxbObject); o.flush(); ByteArrayInputStream in = new
     * ByteArrayInputStream(out.toByteArray()); ObjectInputStream i = new ObjectInputStream(in); object = (T) i.readObject(); } catch (IOException e)
     * { // TODO Auto-generated catch block e.printStackTrace(); } catch (ClassNotFoundException e) { // TODO Auto-generated catch block
     * e.printStackTrace(); }
     * 
     * return object; }
     */

    public <T extends BasicDTO> Map<Long, T> list2Map(List<T> list) {
        Map<Long, T> mapa = new HashMap<Long, T>();
        if (list != null) {
            for (T ele : list) {
                mapa.put(ele.getId(), ele);
            }
        }
        return mapa;
    }

    /**
     * Elimina la hora, los minutos, los segundos y los milisegundos.
     * 
     * @param fecDirty
     * @return
     */
    public Date limpiarFecha(Date fecDirty) {
        if (fecDirty == null)
            return null;

        GregorianCalendar gc = new GregorianCalendar();
        gc.setTime(fecDirty);
        gc.setTimeZone(TimeZone.getDefault());
        gc.set(GregorianCalendar.MILLISECOND, 0);
        gc.set(GregorianCalendar.SECOND, 0);
        gc.set(GregorianCalendar.MINUTE, 0);
        gc.set(GregorianCalendar.HOUR_OF_DAY, 0);
        return gc.getTime();
    }

    /**
     * 
     * @param fecA
     * @param fecB
     * @return compara las fechas teniendo en cuenta que el nulo es más pequeño que el no vacío.
     */
    public int compararFechas(Date fecA, Date fecB) {
        if (fecA == fecB)
            return 0;
        if (fecA != null && fecB == null) {
            return 1;
        }
        if (fecA == null && fecB != null) {
            return -1;
        }
        return limpiarFecha(fecA).compareTo(limpiarFecha(fecB));
    }

    public String formatearFecha(Date fecha) {
        return formatearFecha(fecha, DATE_FORMAT);
    }

    public String formatearFecha(Date fecha, String formato) {
        if (fecha != null && !StringUtils.isBlank(formato)) {
            return new SimpleDateFormat(formato).format(fecha);
        }
        return null;
    }

    /**
     * Devuelve la difernecia en dias entre las dos fechas contando los dias de los extremos [] intervalo cerrado
     * 
     * @param fecA
     * @param fecB
     * @return número de dias
     */
    public int restarFechas(Date fecA, Date fecB) {
        GregorianCalendar gcA = new GregorianCalendar();
        GregorianCalendar gcB = new GregorianCalendar();
        int result = compararFechas(fecA, fecB);

        if (result == 0) {
            return 0;
        } else {
            if (result < 0) {
                // A debe ser al menor y B la mayor
                gcA.setTime(fecA);
                gcB.setTime(fecB);
            } else {
                gcA.setTime(fecB);
                gcB.setTime(fecA);
            }
        }

        // calcula B -A = dias
        int anioA, anioB;
        anioA = gcA.get(GregorianCalendar.YEAR);
        anioB = gcB.get(GregorianCalendar.YEAR);
        if (anioA == anioB) {
            // mismo año: diferencia de dias + el actual
            result = gcB.get(GregorianCalendar.DAY_OF_YEAR) - gcA.get(GregorianCalendar.DAY_OF_YEAR) + 1;
        } else {
            // año anterior
            SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy");
            GregorianCalendar aux = new GregorianCalendar();
            result = 0;

            try {
                for (int i = anioA; i <= anioB; i++) {
                    if (i == anioA) {
                        // Ajuste a final de año, para contar años enteros. ¿Cuantos dias faltan para terminar el año?
                        aux.setTime(sdf.parse("31/12/" + String.valueOf(anioA)));
                        result += aux.get(GregorianCalendar.DAY_OF_YEAR) - gcA.get(GregorianCalendar.DAY_OF_YEAR) + 1;
                    } else {
                        if (i == anioB) {
                            // ajuste: lo que se ha consumido del año b
                            // aux.setTime(sdf.parse("01/01/" + String.valueOf(anioB)));
                            // result += gcB.get(GregorianCalendar.DAY_OF_YEAR) - aux.get(GregorianCalendar.DAY_OF_YEAR);
                            result += gcB.get(GregorianCalendar.DAY_OF_YEAR);
                        } else {
                            // aux.setTime(sdf.parse("01/01/" + String.valueOf(i)));
                            // aux2.setTime(sdf.parse("31/12/" + String.valueOf(i)));
                            // result += aux2.get(GregorianCalendar.DAY_OF_YEAR) - aux.get(GregorianCalendar.DAY_OF_YEAR);
                            aux.setTime(sdf.parse("31/12/" + String.valueOf(i)));
                            result += aux.get(GregorianCalendar.DAY_OF_YEAR);
                        }
                    }
                }
            } catch (ParseException e) {
                return -1;
            }
        }

        return result;
    }

    /**
     * intervalos cerrados
     * 
     * @param fechaInicio
     * @param fechaFin
     * @param fecha
     * @return
     */
    public boolean entre(Date fechaInicio, Date fechaFin, Date fecha) {
        return compararFechas(fechaInicio, fecha) <= 0 && (fechaFin == null || compararFechas(fechaFin, fecha) >= 0);
    }

    public boolean equalsObject(Date fecOrigen, Date fecDest) {
        if (fecOrigen == fecDest)
            return true;
        if (fecOrigen != null && fecDest == null || fecOrigen == null && fecDest != null)
            return false;
        // StringUtils.equalsIgnoreCase(formatearFecha(fecOrigen), formatearFecha(fecDest))
        return limpiarFecha(fecOrigen).equals(limpiarFecha(fecDest));
    }

    public boolean equalsObject(Integer valOrig, Integer valDest) {

        if (valOrig == valDest)
            return true;
        if (valOrig != null && valDest == null || valOrig == null && valDest != null)
            return false;
        return valOrig.intValue() == valDest.intValue();
    }

    public boolean equalsObject(Long valOrig, Long valDest) {
        if (valOrig == valDest)
            return true;
        if (valOrig != null && valDest == null || valOrig == null && valDest != null)
            return false;
        return valOrig.equals(valDest);
    }

    public boolean equalsBASICDTO(BasicDTO dto1, BasicDTO dto2) {
        if (dto1 == dto2)
            return true;
        if (dto1 == null && dto2 != null && dto2.getId() == null)
            return true;
        if (dto2 == null && dto1 != null && dto1.getId() == null)
            return true;
        if (dto1 != null && dto2 != null) {
            if (dto1.getId() == dto2.getId())
                return true;
            if (dto1.getId() != null)
                return dto1.getId().equals(dto2.getId());

        }
        return false;
    }

    public boolean equalsBASICDTO(PlanTarifRADTO dto1, PlanTarifRADTO dto2) {
        if (dto1 == dto2)
            return true;
        if (dto1 == null && dto2 != null && dto2.getCodPlantarif() == null)
            return true;
        if (dto2 == null && dto1 != null && dto1.getCodPlantarif() == null)
            return true;
        if (dto1 != null && dto2 != null) {
            if (dto1.getCodPlantarif() == dto2.getCodPlantarif())
                return true;
            if (dto1.getCodPlantarif() != null)
                return dto1.getCodPlantarif().equals(dto2.getCodPlantarif());

        }
        return false;
    }

    public boolean equalsObject(Double valOrig, Double valDest) {
        if (valOrig == valDest)
            return true;
        if (valOrig != null && valDest == null || valOrig == null && valDest != null)
            return false;
        return valOrig.equals(valDest);
    }

    public HttpClient createHTTPSSLClient() throws Exception {
        return createHTTPSSLClient(443);
    }

    public HttpClient createHTTPSSLClient(int sport) throws Exception {
        SSLContext sslContext = SSLContext.getInstance("SSL");

        sslContext.init(null, new TrustManager[] { new X509TrustManager() {

            @Override
            public void checkClientTrusted(java.security.cert.X509Certificate[] chain, String authType) throws CertificateException {
            }

            @Override
            public void checkServerTrusted(java.security.cert.X509Certificate[] chain, String authType) throws CertificateException {
            }

            @Override
            public java.security.cert.X509Certificate[] getAcceptedIssuers() {
                return new java.security.cert.X509Certificate[] { null };
            }

        } }, new SecureRandom());

        // SSLSocketFactory sf = new SSLSocketFactory(sslContext, SSLSocketFactory.ALLOW_ALL_HOSTNAME_VERIFIER);
        // saltar err peer not auth (valid hostname fails)...
        SSLSocketFactory sf = new SSLSocketFactory(sslContext, new X509HostnameVerifier() {

            @Override
            public boolean verify(String arg0, SSLSession arg1) {
                return true;
            }

            @Override
            public void verify(String host, String[] cns, String[] subjectAlts) throws SSLException {

            }

            @Override
            public void verify(String host, X509Certificate cert) throws SSLException {
            }

            @Override
            public void verify(String host, SSLSocket ssl) throws IOException {
            }
        });

        Scheme httpsScheme = new Scheme("https", sport, sf);
        SchemeRegistry schemeRegistry = new SchemeRegistry();
        schemeRegistry.register(httpsScheme);

        ClientConnectionManager cm = new PoolingClientConnectionManager(schemeRegistry);
        return new DefaultHttpClient(cm);

    }

    public <E extends BasicDTO> String toStringObject(E o) {
        return toStringObject(o, false);
    }

    public <E extends BasicDTO> String toStringObject(E o, boolean showNull) {
        return toStringObject(o, showNull, new ArrayList<Object>());
    }

    /**
     * Hace un toString de un objeto no soporta mapas, ni listas anidadas. los objetos tienen que ser BasicDTO
     * 
     * @param o
     * @return
     */
    public <E extends BasicDTO> String toStringObject(E o, boolean showNull, List<Object> procesados) {
        StringBuilder sbuild = new StringBuilder();
        if (o != null) {
            try {
                Field[] campos = o.getClass().getDeclaredFields();
                if (o instanceof BasicDTO) {
                    if (campos == null) {
                        campos = o.getClass().getSuperclass().getDeclaredFields();
                    } else {
                        List<Field> al = new ArrayList<Field>(Arrays.asList(o.getClass().getSuperclass().getDeclaredFields()));
                        al.addAll(Arrays.asList(campos));
                        campos = al.toArray(new Field[] {});
                    }
                }
                if (campos != null) {
                    Object value = null;
                    for (Field item : campos) {
                        if (item.getModifiers() == 2) {
                            item.setAccessible(true);
                            value = item.get(o);

                            if (value != null) {
                                if (value instanceof BasicDTO) {
                                    if (!containsObject(procesados, value)) {
                                        procesados.add(value);
                                        sbuild.append(item.getName()).append(": {").append(toStringObject((BasicDTO) value, showNull, procesados))
                                                .append("};");
                                    }
                                } else {
                                    if (value instanceof Collection<?>) {
                                        sbuild.append(item.getName()).append(": [");
                                        for (Object ele : (Collection<?>) value) {
                                            if (ele instanceof BasicDTO) {
                                                sbuild.append(item.getName()).append(": {")
                                                        .append(toStringObject((BasicDTO) ele, showNull, procesados)).append("},");
                                            } else {
                                                sbuild.append(item.getName()).append(":").append(ele.toString()).append(",");
                                            }
                                        }
                                        sbuild.append("EOA");// End of Array
                                        sbuild.append("];");
                                    } else {
                                        sbuild.append(item.getName()).append(":").append(value.toString()).append(";");
                                    }
                                }
                            } else {
                                if (showNull) {
                                    sbuild.append(item.getName()).append(":null; ");
                                }
                            }
                        }
                    }
                }
            } catch (Exception e) {
                sbuild.append("### Error toStringObject: " + e.getMessage());
            }

        }

        return sbuild.toString();
    }

    private static boolean containsObject(List<Object> procesados, Object ref) {
        if (procesados != null && ref != null && !procesados.isEmpty()) {
            for (Object o : procesados) {
                if (o == ref) {
                    return true;
                }
            }
        }
        return false;
    }

    public String generarCadenaAleatoria(int longitud) {
        Random r = new Random();
        int max = espacio.length();
        String cadena = "";
        for (int j = 0; j < longitud; j++) {
            cadena += espacio.charAt(r.nextInt(max));
        }
        return cadena;
    }

    public boolean validarMAC(String mac) {
        if (StringUtils.isBlank(mac)) {
            return false;
        }

        mac = StringUtils.trim(mac);
        if (StringUtils.length(mac) == 12) {
            Pattern p = Pattern.compile("^([0-9A-F]{12})$");
            Matcher m = p.matcher(StringUtils.upperCase(mac));
            return m.matches();
        } else {
            mac = StringUtils.upperCase(StringUtils.replace(mac, " ", ""));
            Pattern p = Pattern.compile("^([0-9A-F]{2}[:-]){5}([0-9A-F]{2})$");
            Matcher m = p.matcher(mac);
            return m.matches();
        }
    }

    public String limpiarTexto(String cadena) {
        int len = cadena.length();
        StringBuilder sb = new StringBuilder(len);
        int val = 0;
        for (int i = 0; i < len; i++) {
            val = cadena.charAt(i);

            if ((val >= 48 && val <= 57) || (val >= 65 && val <= 90) || (val >= 97 && val <= 122)) {
                sb.append((char) val);
            }
        }
        return sb.toString();
    }

    public String comodinUnico(String cadena) {
        if (cadena != null && StringUtils.contains(cadena, "%%")) {
            return comodinUnico(StringUtils.replace(cadena, "%%", "%"));
        }
        return cadena;
    }

    public boolean esNumero(String n) {
        if (!StringUtils.isBlank(n)) {
            try {
                Long.parseLong(n);
                return true;
            } catch (Exception ex) {
            }
        }
        return false;
    }

    public boolean esTelefono(String telef) {
        return esTelefonoFijo(telef) || esTelefonoMovil(telef);
    }

    public boolean esTelefonoFijo(String telef) {
        if (telef == null || StringUtils.isBlank(telef))
            return false;
        telef = StringUtils.deleteWhitespace(telef);

        if (StringUtils.startsWith(telef, "+34") || !"+".equals(String.valueOf(telef.charAt(0)))) {
            telef = StringUtils.replace(telef, "+34", "");
            if (telef.length() != 9)
                return false;

            try {
                Long.parseLong(telef);
                return StringUtils.startsWith(telef, "9") || StringUtils.startsWith(telef, "8");
            } catch (Exception ex) {
            }
        } else {
            if ("+".equals(String.valueOf(telef.charAt(0)))) {
                return esNumero(StringUtils.replace(StringUtils.substring(telef, 1), "-", ""));
            }
        }
        return false;
    }

    public boolean esTelefonoMovil(String telef) {
        if (telef == null || StringUtils.isBlank(telef))
            return false;
        telef = StringUtils.deleteWhitespace(telef);

        if (StringUtils.startsWith(telef, "+34") || !"+".equals(String.valueOf(telef.charAt(0)))) {
            telef = StringUtils.replace(telef, "+34", "");
            if (telef.length() != 9)
                return false;

            try {
                Long.parseLong(telef);
                return (StringUtils.startsWith(telef, "6") || StringUtils.startsWith(telef, "7"));
            } catch (Exception ex) {
            }
        } else {
            if ("+".equals(String.valueOf(telef.charAt(0)))) {
                return esNumero(StringUtils.replace(StringUtils.substring(telef, 1), "-", ""));
            }
        }
        return false;
    }

    public <E> boolean contains(Collection<E> collection, E element, Comparator<E> comparator) {
        if (collection != null && element != null) {
            for (E item : collection) {
                if (comparator.compare(item, element) == 0) {
                    return true;
                }
            }
        }
        return false;
    }

    public <E> E findSecuencial(Collection<E> collection, E element, Comparator<E> comparator) {
        if (collection != null && element != null) {
            for (E item : collection) {
                if (comparator.compare(item, element) == 0) {
                    return item;
                }
            }
        }
        return null;
    }

    public <E extends BasicDTO> E findSecuencial(Collection<E> collection, E element) {
        if (collection != null && element != null) {
            for (E item : collection) {
                if (BASIC_COMPARTATOR.compare(item, element) == 0) {
                    return item;
                }
            }
        }
        return null;
    }

    public String[] tokenizer(String value) {
        if (value != null && !StringUtils.isBlank(value)) {
            return StringUtils.split(StringUtils.replace(value, TOKEN_COMA, TOKEN_PTOCOMA), TOKEN_PTOCOMA);
        }

        return new String[] {};
    }

    public boolean esConfirmacionPositiva(String value) {
        for (String afirmacion : Constantes.Values.CONFIRMACION_POSITIVA) {
            if (StringUtils.equalsIgnoreCase(afirmacion, value))
                return true;
        }
        return false;
    }

    public void sleep(long millis) {
        try {
            Thread.sleep(millis);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }

    /**
     * Método estático que devuelve el número de dias entre dos fechas
     * 
     * @url https://masqueprogramar.wordpress.com/2016/11/23/funcion-numero-de-dias-entre-dos-fechas-en-java/
     * @param fecha1
     *            primera fecha para el cálculo
     * @param fecha2
     *            segunda fecha para el cálculo
     * @return un valor entero con el número de días entre ambas fechas
     */
    public int numeroDiasEntreDosFechas(Date fecha1, Date fecha2) {
        long startTime = fecha1.getTime();
        long endTime = fecha2.getTime();
        long diffTime = endTime - startTime;
        return (int) TimeUnit.DAYS.convert(diffTime, TimeUnit.MILLISECONDS);
    }

    /**
     * Devuelve el tamaño de una cadena en UTF_8
     * 
     * @param value
     *            Cadena de la que queremos obtener el tamaño
     * @return Tamaño de la cadena en UTF_8
     */
    public int stringLengthUTF8(String value) {
        return (value != null) ? value.getBytes(StandardCharsets.UTF_8).length : 0;
    }

    /**
     * Transforma un tipo de dato LocalDateTime a Date tomando como Zona la zona del sistema.
     * 
     * @param localDateTime
     * @return
     */
    public Date localDateTimeToDate(LocalDateTime localDateTime) {
        return Date.from(localDateTime.toInstant(OffsetDateTime.now().getOffset()));
    }

    /**
     * Transforma un tipo de dato Date a LocalDateTime tomando como Zona la zona del sistema.
     * 
     * @param date
     * @return
     */
    public LocalDateTime dateToLocalDateTime(Date date) {
        return Instant.ofEpochMilli(date.getTime()).atZone(ZoneId.systemDefault()).toLocalDateTime();
    }

    /**
     * Convierte una cadena en un entero, en caso de error devuelve el valor por defecto.
     * 
     * @param s
     *            Cadena de texto a convertir a entero.
     * @param byDefault
     *            Valor que se devolvera en caso de error.
     * @return El entero representado en la cadena o el valor por defecto en caso de error.
     */
    public Integer parseIntDefault(String s, Integer byDefault) {
        try {
            return Integer.parseInt(s);
        } catch (Exception e) {
            return byDefault;
        }
    }
}
