package es.gossan.excel.parser.billing;

import java.text.SimpleDateFormat;
import java.util.Arrays;

import org.apache.commons.lang3.StringUtils;

import es.gossan.core.business.error.BusinessErrorCode;
import es.gossan.core.utils.Constantes;
import es.gossan.core.utils.FinalKeyPropertiesEnum;
import es.gossan.core.utils.UtilsMessagesEnum;
import es.gossan.excel.RequestExcel;
import es.gossan.excel.billing.request.RequestBuscadorAbonado;
import es.gossan.excel.dto.CeldaExcelDTO;
import es.gossan.excel.dto.FilaExcelDTO;
import es.gossan.excel.dto.HojaExcelDTO;
import es.gossan.excel.dto.LibroExcelDTO;
import es.gossan.excel.dto.TipoHojaEnum;
import es.gossan.excel.estilos.TipoEstilo;
import es.gossan.excel.exception.ParserExcelException;
import es.gossan.excel.parser.IParser;
import es.gossan.excel.parser.ParserUtils;
import es.gossan.gosbilling.abonado.cc.dto.AbonadoArticuloCCDTO;
import es.gossan.gosbilling.abonado.cc.dto.AbonadoAtributoCCDTO;
import es.gossan.gosbilling.abonado.cc.dto.AbonadosCCDTO;
import es.gossan.gosbilling.abonado.cc.dto.AbonadosDescTarifCCDTO;
import es.gossan.gosbilling.direccion.cc.converter.DireccionCCConverter;

/**
 * 
 * @author jmsanchezmartagon
 * 
 */
public class ParserBuscadorAbonado implements IParser {

    private RequestBuscadorAbonado request = null;

    private static enum FIELDS {
        identificador, alias, codCliente, nombreCliente, direccion, codigopostal, localidad, provincia, fecAlta, fecBaja, fecInstalacion,

        paquete, agrupacionDescuento, planTarifario, descuentoTarifario, ciclo, observaciones, telefono1, telefono2, mail
    }

    @Override
    public void init(RequestExcel request) throws ParserExcelException {
        if (request != null && request instanceof RequestBuscadorAbonado) {
            this.request = (RequestBuscadorAbonado) request;
        } else {
            throw new ParserExcelException(BusinessErrorCode.ILLEGAL_ARGUMENT.getCode());
        }
    }

    @Override
    public LibroExcelDTO parse() throws ParserExcelException {
        LibroExcelDTO libro = new LibroExcelDTO();
        HojaExcelDTO hojaDatos = new HojaExcelDTO();

        if (request.getList() != null && !request.getList().isEmpty()) {
            hojaDatos = volcarDatos();
        }

        libro.setTemplate(false);
        libro.setUrl(StringUtils.EMPTY);
        libro.setListaHojas(Arrays.asList(hojaDatos));
        return libro;
    }

    private void crearCabecera(HojaExcelDTO hojaDatos) {
        FilaExcelDTO fila = new FilaExcelDTO();

        for (FIELDS item : FIELDS.values()) {
            fila.addCelda(
                    new CeldaExcelDTO(UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_ABONADO_SEARCH_LIST_FIELD + item.name()),
                            TipoEstilo.CABECERA));
        }

        if (this.request.isImprimirArticulos()) {
            fila.addCelda(
                    new CeldaExcelDTO(UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_ABONADO_SEARCH_LIST_FIELD + "articulos"),
                            TipoEstilo.CABECERA));
        }

        if (this.request.isImprimirAtributos()) {
            fila.addCelda(
                    new CeldaExcelDTO(UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_ABONADO_SEARCH_LIST_FIELD + "atributos"),
                            TipoEstilo.CABECERA));
        }

        hojaDatos.addFila(fila);
    }

    private HojaExcelDTO volcarDatos() {
        HojaExcelDTO hojaDatos = new HojaExcelDTO();
        FilaExcelDTO fila = null;

        DireccionCCConverter dconv = new DireccionCCConverter();
        SimpleDateFormat sdf = new SimpleDateFormat(Constantes.DateFormat.SHORT);

        hojaDatos.setTipo(TipoHojaEnum.DECORADOR_RESULTADOS);
        crearCabecera(hojaDatos);
        hojaDatos.setNombre(UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.EXCEL_DATOS));

        String descuentoTarifario = null;
        for (AbonadosCCDTO item : request.getList()) {
            fila = new FilaExcelDTO();

            ParserUtils.instance.insertarCelda(fila, item.getTxtTerminal());
            ParserUtils.instance.insertarCelda(fila, item.getTxtAlias());

            if (item.getCliente() != null && item.getCliente().getId() != null) {
                ParserUtils.instance.insertarCelda(fila, item.getCliente().getId());
            } else {
                ParserUtils.instance.insertarCelda(fila, null);
            }

            if (item.getCliente() != null) {
                ParserUtils.instance.insertarCelda(fila,
                        (!StringUtils.isBlank(item.getCliente().getTxtNombre()) ? item.getCliente().getTxtNombre() + " " : "")
                                + (!StringUtils.isBlank(item.getCliente().getTxtApellido()) ? item.getCliente().getTxtApellido() + " " : "")
                                + (!StringUtils.isBlank(item.getCliente().getTxtLastApellido()) ? item.getCliente().getTxtLastApellido() : ""));
            } else {
                ParserUtils.instance.insertarCelda(fila, null);
            }

            if (item.getDireccion() != null) {
                ParserUtils.instance.insertarCelda(fila, DireccionCCConverter.generarCalle(item.getDireccion()));
                ParserUtils.instance.insertarCelda(fila, item.getDireccion().getCodPostal());
                ParserUtils.instance.insertarCelda(fila, item.getDireccion().getLocalidad().getName());
                ParserUtils.instance.insertarCelda(fila, item.getDireccion().getLocalidad().getProvinciaGEDTO().getName());
            } else {
                ParserUtils.instance.insertarCelda(fila, null);
            }

            if (item.getFecAlta() != null) {
                ParserUtils.instance.insertarCelda(fila, sdf.format(item.getFecAlta()));
            } else {
                ParserUtils.instance.insertarCelda(fila, null);
            }

            if (item.getFecBaja() != null) {
                ParserUtils.instance.insertarCelda(fila, sdf.format(item.getFecBaja()));
            } else {
                ParserUtils.instance.insertarCelda(fila, null);
            }

            if (item.getFecInstalacion() != null) {
                ParserUtils.instance.insertarCelda(fila, sdf.format(item.getFecInstalacion()));
            } else {
                ParserUtils.instance.insertarCelda(fila, null);
            }

            if (item.getPaquete() != null) {
                ParserUtils.instance.insertarCelda(fila, item.getPaquete().getName());
            } else {
                ParserUtils.instance.insertarCelda(fila, null);
            }
            // ParserUtils.instance.insertarCelda(fila, item.getServicios());
            if (item.getAgrupaciones() != null) {
                ParserUtils.instance.insertarCelda(fila, item.getAgrupaciones().getName());
            } else {
                ParserUtils.instance.insertarCelda(fila, null);
            }
            if (item.getPlanTarifario() != null) {
                ParserUtils.instance.insertarCelda(fila, item.getPlanTarifario().getName());
            } else {
                ParserUtils.instance.insertarCelda(fila, null);
            }

            descuentoTarifario = "";
            if (item.getDescuentosTarif() != null && !item.getDescuentosTarif().isEmpty()) {
                for (AbonadosDescTarifCCDTO tar : item.getDescuentosTarif()) {
                    if (!StringUtils.isBlank(tar.getDescuento().getName())) {
                        descuentoTarifario += tar.getDescuento().getName() + ", ";
                    }
                }

                if (!StringUtils.isBlank(descuentoTarifario)) {
                    descuentoTarifario = descuentoTarifario.substring(0, descuentoTarifario.length() - 2);
                }
            }

            if (!StringUtils.isBlank(descuentoTarifario)) {
                ParserUtils.instance.insertarCelda(fila, descuentoTarifario);
            } else {
                if (item.getDescuentoTarifario() != null && !StringUtils.isBlank(item.getDescuentoTarifario().getName())) {
                    ParserUtils.instance.insertarCelda(fila, item.getDescuentoTarifario().getName());
                } else {
                    ParserUtils.instance.insertarCelda(fila, null);
                }
            }

            if (item.getCiclo() != null) {
                ParserUtils.instance.insertarCelda(fila, item.getCiclo().getName());
            } else {
                ParserUtils.instance.insertarCelda(fila, null);
            }

            ParserUtils.instance.insertarCelda(fila, item.getTxtObservaciones());

            if (item.getCliente() != null && !StringUtils.isBlank(item.getCliente().getTxtNumtelf1())) {
                ParserUtils.instance.insertarCelda(fila, item.getCliente().getTxtNumtelf1());
            } else {
                ParserUtils.instance.insertarCelda(fila, null);
            }

            if (item.getCliente() != null && !StringUtils.isBlank(item.getCliente().getTxtNumtelf2())) {
                ParserUtils.instance.insertarCelda(fila, item.getCliente().getTxtNumtelf2());
            } else {
                ParserUtils.instance.insertarCelda(fila, null);
            }

            if (this.request.isImprimirArticulos()) {
                if (item.getArticulos() != null && !item.getArticulos().isEmpty()) {
                    StringBuilder sbuild = new StringBuilder();
                    for (AbonadoArticuloCCDTO ele : item.getArticulos()) {
                        sbuild.append(ele.getArticulo().getName()).append(" (")
                                .append(StringUtils.isBlank(ele.getRefArticulo()) ? "" : StringUtils.trim(ele.getRefArticulo())).append("), ");
                    }
                    ParserUtils.instance.insertarCelda(fila, StringUtils.removeEnd(sbuild.toString(), ", "));
                } else {
                    ParserUtils.instance.insertarCelda(fila, null);
                }
            }

            if (this.request.isImprimirAtributos()) {
                if (item.getAtributos() != null && !item.getAtributos().isEmpty()) {
                    StringBuilder sbuild = new StringBuilder();
                    for (AbonadoAtributoCCDTO ele : item.getAtributos()) {
                        sbuild.append(ele.getAtributo().getName()).append(" : ")
                                .append(StringUtils.isBlank(ele.getName()) ? "" : StringUtils.trim(ele.getName())).append(", ");
                    }
                    ParserUtils.instance.insertarCelda(fila, StringUtils.removeEnd(sbuild.toString(), ", "));
                } else {
                    ParserUtils.instance.insertarCelda(fila, null);
                }
            }

            if (item.getCliente() != null && !StringUtils.isBlank(item.getCliente().getTxtEmail())) {
                ParserUtils.instance.insertarCelda(fila, item.getCliente().getTxtEmail());
            } else {
                ParserUtils.instance.insertarCelda(fila, null);
            }

            hojaDatos.addFila(fila);
        }

        return hojaDatos;
    }

}
