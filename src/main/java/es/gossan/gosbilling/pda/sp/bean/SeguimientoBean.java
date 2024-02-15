package es.gossan.gosbilling.pda.sp.bean;

import java.text.DecimalFormat;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

import jakarta.faces.application.FacesMessage;
import jakarta.faces.context.FacesContext;
import jakarta.faces.model.SelectItem;

import org.apache.commons.lang3.StringUtils;
import org.apache.log4j.Logger;
import org.primefaces.event.map.OverlaySelectEvent;
import org.primefaces.model.map.DefaultMapModel;
import org.primefaces.model.map.LatLng;
import org.primefaces.model.map.MapModel;
import org.primefaces.model.map.Marker;
import org.primefaces.model.map.Polyline;

import es.gossan.core.bean.BasicBean;
import es.gossan.core.business.exception.BusinessException;
import es.gossan.core.business.exception.RuleException;
import es.gossan.core.jsf.utils.AttributeEnum;
import es.gossan.core.jsf.utils.JSFUtils;
import es.gossan.core.utils.FinalResponseParamEnum;
import es.gossan.core.utils.UtilsEnum;
import es.gossan.core.utils.UtilsMessagesEnum;
import es.gossan.gosbilling.param.gs.business.IParamGSBusiness;
import es.gossan.gosbilling.param.gs.dto.FinalParamGSEnum;
import es.gossan.gosbilling.param.gs.dto.ParamGSDTO;
import es.gossan.gosbilling.param.sp.business.IAsignacionesSPBusiness;
import es.gossan.gosbilling.param.sp.dto.AsignacionesSPDTO;
import es.gossan.gosbilling.pda.sp.business.IGeoPositionPDASPBusiness;
import es.gossan.gosbilling.pda.sp.dto.GeoPositionPDASPDTO;

public class SeguimientoBean extends BasicBean {

    /**
     * serial uid
     */
    private static final long serialVersionUID = 3138584123488132766L;

    private static Logger logger = Logger.getLogger(SeguimientoBean.class);

    private IGeoPositionPDASPBusiness geoPositionPDASPBusiness;
    private IAsignacionesSPBusiness asignacionesSPBusiness;
    private IParamGSBusiness paramGSBusiness;

    private List<SelectItem> listadoFechas;
    private List<Date> indiceFechas;
    private Integer fecha;
    private AsignacionesSPDTO tecnico;
    private String center;
    private int zoom;
    private MapModel ruta;
    private boolean pintarMapa = false;
    double ER = 6366.707;
    private Marker marker;
    private String keyMap = "AIzaSyCfX7ejztxxKHe0rIqbl2wTpNBxBeo9Zw4";

    @Override
    public void init() {
        ruta = new DefaultMapModel();
        zoom = 15;
        pintarMapa = false;
        listadoFechas = new ArrayList<SelectItem>();
        String sid = JSFUtils.instance.getParameter(AttributeEnum.ID.name().toLowerCase());
        try {
            if (StringUtils.isBlank(sid)) {
                generarPuntos();
            } else {
                try {
                    tecnico = asignacionesSPBusiness.findById(new AsignacionesSPDTO(Long.parseLong(sid)));
                } catch (NumberFormatException nfe) {
                    tecnico = null;
                }

                if (tecnico != null) {
                    List<Date> tecDate = geoPositionPDASPBusiness.comboFecha(new GeoPositionPDASPDTO(tecnico.getId()));
                    if (tecDate != null && !tecDate.isEmpty()) {
                        indiceFechas = new ArrayList<Date>();
                        fecha = 0;
                        SimpleDateFormat sdf = new SimpleDateFormat(UtilsEnum.instance.DATE_FORMAT);
                        int i = 0;
                        for (Date f : tecDate) {
                            listadoFechas.add(new SelectItem(i, sdf.format(f)));
                            indiceFechas.add(f);
                            i++;
                        }
                        generarPoliLinea();
                    }
                }
            }

            ParamGSDTO p = paramGSBusiness.obtenerParametro(FinalParamGSEnum.BUSINESS_GOOGLE_MAPS_KEY);
            if (p != null && !StringUtils.isBlank(p.getValor()))
                keyMap = p.getValor();
        } catch (BusinessException e) {
            logger.error(e.getMessage(), e);
            FacesContext.getCurrentInstance().addMessage(null,
                    new FacesMessage(FacesMessage.SEVERITY_ERROR, StringUtils.EMPTY, UtilsMessagesEnum.instance.getError(e.getMessage())));
        } catch (RuleException e) {
            logger.debug(e.getMessage(), e);
            FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY, e.getMessage()));
        }

    }

    private void generarPuntos() throws RuleException, BusinessException {
        List<GeoPositionPDASPDTO> plist = geoPositionPDASPBusiness.obtenerPosicionTecnicos();
        if (plist != null && !plist.isEmpty()) {
            ruta.getPolylines().clear();
            ruta.getMarkers().clear();

            DecimalFormat df = new DecimalFormat("#0.000000");

            Double minLat = null;
            Double maxLat = null;
            Double minLong = null;
            Double maxLong = null;

            for (GeoPositionPDASPDTO item : plist) {
                if (minLat == null) {
                    minLat = item.getNumLatitud();
                } else {
                    minLat = item.getNumLatitud() < minLat ? item.getNumLatitud() : minLat;
                }
                if (maxLat == null) {
                    maxLat = item.getNumLatitud();
                } else {
                    maxLat = item.getNumLatitud() > maxLat ? item.getNumLatitud() : maxLat;
                }
                if (minLong == null) {
                    minLong = item.getNumLongitud();
                } else {
                    minLong = item.getNumLongitud() < minLong ? item.getNumLongitud() : minLong;
                }
                if (maxLong == null) {
                    maxLong = item.getNumLongitud();
                } else {
                    maxLong = item.getNumLongitud() > maxLong ? item.getNumLongitud() : maxLong;
                }
                ruta.addOverlay(new Marker(new LatLng(item.getNumLatitud(), item.getNumLongitud()),
                        item.getTecnico().getName() + " ; Mail:" + item.getTecnico().getEmail()));
            }

            center = StringUtils.replace(df.format(minLat + (maxLat - minLat) / 2), ",", ".") + " , "
                    + StringUtils.replace(df.format(minLong + (maxLong - minLong) / 2), ",", ".");

            // GeometryFactory gfactory = new GeometryFactory();
            // DistanceOp.distance(gfactory.createPoint(new Coordinate(minLong, minLat)),
            // gfactory.createPoint(new Coordinate(maxLong, maxLat)));
            zoom = calculateZoom(distanciaEntrePuntos(minLat, minLong, maxLat, maxLong));
            JSFUtils.instance.addResponseParam(FinalResponseParamEnum.SUCCESS, true);
            JSFUtils.instance.addResponseParam("minlat", StringUtils.replace(df.format(minLat), ",", "."));
            JSFUtils.instance.addResponseParam("minlong", StringUtils.replace(df.format(minLong), ",", "."));
            JSFUtils.instance.addResponseParam("maxlat", StringUtils.replace(df.format(maxLat), ",", "."));
            JSFUtils.instance.addResponseParam("maxlong", StringUtils.replace(df.format(maxLong), ",", "."));
            pintarMapa = true;

        }
    }

    public void handleDates() {
        if (indiceFechas != null && fecha != null && fecha.intValue() >= 0 && fecha.intValue() < indiceFechas.size()) {
            try {
                generarPoliLinea();
            } catch (BusinessException e) {
                logger.error(e.getMessage(), e);
                FacesContext.getCurrentInstance().addMessage(null,
                        new FacesMessage(FacesMessage.SEVERITY_ERROR, StringUtils.EMPTY, UtilsMessagesEnum.instance.getError(e.getMessage())));
            } catch (RuleException e) {
                logger.debug(e.getMessage(), e);
                FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY, e.getMessage()));
            }
        }
    }

    private void generarPoliLinea() throws RuleException, BusinessException {
        pintarMapa = false;

        if (fecha != null) {
            List<GeoPositionPDASPDTO> posicionamiento = geoPositionPDASPBusiness
                    .find(new GeoPositionPDASPDTO(indiceFechas.get(fecha), tecnico.getId()));

            ruta.getPolylines().clear();
            ruta.getMarkers().clear();

            if (posicionamiento != null && !posicionamiento.isEmpty()) {
                Polyline polyline = new Polyline();

                DecimalFormat df = new DecimalFormat("#0.000000");
                SimpleDateFormat sdf = new SimpleDateFormat("HH:mm");

                Double minLat = null;
                Double maxLat = null;
                Double minLong = null;
                Double maxLong = null;

                for (GeoPositionPDASPDTO item : posicionamiento) {
                    if (minLat == null) {
                        minLat = item.getNumLatitud();
                    } else {
                        minLat = item.getNumLatitud() < minLat ? item.getNumLatitud() : minLat;
                    }
                    if (maxLat == null) {
                        maxLat = item.getNumLatitud();
                    } else {
                        maxLat = item.getNumLatitud() > maxLat ? item.getNumLatitud() : maxLat;
                    }
                    if (minLong == null) {
                        minLong = item.getNumLongitud();
                    } else {
                        minLong = item.getNumLongitud() < minLong ? item.getNumLongitud() : minLong;
                    }
                    if (maxLong == null) {
                        maxLong = item.getNumLongitud();
                    } else {
                        maxLong = item.getNumLongitud() > maxLong ? item.getNumLongitud() : maxLong;
                    }
                    polyline.getPaths().add(new LatLng(item.getNumLatitud(), item.getNumLongitud()));
                    ruta.addOverlay(new Marker(new LatLng(item.getNumLatitud(), item.getNumLongitud()), sdf.format(item.getFecFecha())));
                }

                polyline.setStrokeWeight(7);
                polyline.setStrokeColor("#FF9900");
                polyline.setStrokeOpacity(0.7);
                polyline.setId("tecnico");
                ruta.addOverlay(polyline);

                center = StringUtils.replace(df.format(minLat + (maxLat - minLat) / 2), ",", ".") + " , "
                        + StringUtils.replace(df.format(minLong + (maxLong - minLong) / 2), ",", ".");

                // GeometryFactory gfactory = new GeometryFactory();
                // DistanceOp.distance(gfactory.createPoint(new Coordinate(minLong, minLat)),
                // gfactory.createPoint(new Coordinate(maxLong, maxLat)));
                zoom = calculateZoom(distanciaEntrePuntos(minLat, minLong, maxLat, maxLong));
                JSFUtils.instance.addResponseParam(FinalResponseParamEnum.SUCCESS, true);
                JSFUtils.instance.addResponseParam("minlat", StringUtils.replace(df.format(minLat), ",", "."));
                JSFUtils.instance.addResponseParam("minlong", StringUtils.replace(df.format(minLong), ",", "."));
                JSFUtils.instance.addResponseParam("maxlat", StringUtils.replace(df.format(maxLat), ",", "."));
                JSFUtils.instance.addResponseParam("maxlong", StringUtils.replace(df.format(maxLong), ",", "."));
                pintarMapa = true;

            }
        }
    }

    public void onMarkerSelect(OverlaySelectEvent event) {
        marker = (Marker) event.getOverlay();
    }

    private double distanciaEntrePuntos(double pto1lat, double pto1long, double pto2lat, double pto2long) {
        return Math.acos(Math.sin(Math.toRadians(pto1lat)) * Math.sin(Math.toRadians(pto2lat)) + Math.cos(Math.toRadians(pto1lat))
                * Math.cos(Math.toRadians(pto2lat)) * Math.cos(Math.toRadians(pto2long) - Math.toRadians(pto1long))) * ER * 1000;
    }

    /*
     * 20 : 1128.497220
     * 
     * 19 : 2256.994440
     * 
     * 18 : 4513.988880
     * 
     * 17 : 9027.977761
     * 
     * 16 : 18055.955520
     * 
     * 15 : 36111.911040
     * 
     * 14 : 72223.822090
     * 
     * 13 : 144447.644200
     * 
     * 12 : 288895.288400
     * 
     * 11 : 577790.576700
     * 
     * 10 : 1155581.153000
     * 
     * 9 : 2311162.307000
     * 
     * 8 : 4622324.614000
     * 
     * 7 : 9244649.227000
     * 
     * 6 : 18489298.450000
     * 
     * 5 : 36978596.910000
     * 
     * 4 : 73957193.820000
     * 
     * 3 : 147914387.600000
     * 
     * 2 : 295828775.300000
     * 
     * 1 : 591657550.500000
     */
    private int calculateZoom(double distancia) {
        if (distancia <= 500f) {
            return 20;
        } else {
            if (distancia <= 1000f) {
                return 19;
            } else {
                if (distancia <= 2000f) {
                    return 18;
                } else {
                    if (distancia <= 4000f) {
                        return 17;
                    } else {
                        if (distancia <= 8000f) {
                            return 16;
                        } else {
                            if (distancia <= 16000f) {
                                return 15;
                            } else {
                                if (distancia <= 32000f) {
                                    return 14;
                                } else {
                                    if (distancia <= 640000f) {
                                        return 13;
                                    } else {
                                        if (distancia <= 288895.288f) {
                                            return 12;
                                        } else {
                                            if (distancia <= 577790.5767f) {
                                                return 11;
                                            } else {
                                                if (distancia <= 1155581.153f) {
                                                    return 10;
                                                } else {
                                                    if (distancia <= 2311162.307f) {
                                                        return 9;
                                                    } else {
                                                        if (distancia <= 4622324.614f) {
                                                            return 8;
                                                        } else {
                                                            if (distancia <= 9244649.227f) {
                                                                return 7;
                                                            } else {
                                                                if (distancia <= 18489298.45f) {
                                                                    return 6;
                                                                } else {
                                                                    if (distancia <= 36978596.91f) {
                                                                        return 5;
                                                                    } else {
                                                                        if (distancia <= 73957193.82f) {
                                                                            return 4;
                                                                        } else {
                                                                            if (distancia <= 147914387.6f) {
                                                                                return 3;
                                                                            } else {
                                                                                if (distancia <= 295828775.3f) {
                                                                                    return 2;
                                                                                } else {
                                                                                    return 1;
                                                                                }
                                                                            }
                                                                        }
                                                                    }
                                                                }
                                                            }
                                                        }
                                                    }
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    /**
     * @return the geoPositionPDASPBusiness
     */
    public IGeoPositionPDASPBusiness getGeoPositionPDASPBusiness() {
        return geoPositionPDASPBusiness;
    }

    /**
     * @param geoPositionPDASPBusiness
     *            the geoPositionPDASPBusiness to set
     */
    public void setGeoPositionPDASPBusiness(IGeoPositionPDASPBusiness geoPositionPDASPBusiness) {
        this.geoPositionPDASPBusiness = geoPositionPDASPBusiness;
    }

    /**
     * @return the asignacionesSPBusiness
     */
    public IAsignacionesSPBusiness getAsignacionesSPBusiness() {
        return asignacionesSPBusiness;
    }

    /**
     * @param asignacionesSPBusiness
     *            the asignacionesSPBusiness to set
     */
    public void setAsignacionesSPBusiness(IAsignacionesSPBusiness asignacionesSPBusiness) {
        this.asignacionesSPBusiness = asignacionesSPBusiness;
    }

    /**
     * @return the listadoFechas
     */
    public List<SelectItem> getListadoFechas() {
        return listadoFechas;
    }

    /**
     * @param listadoFechas
     *            the listadoFechas to set
     */
    public void setListadoFechas(List<SelectItem> listadoFechas) {
        this.listadoFechas = listadoFechas;
    }

    /**
     * @return the fecha
     */
    public Integer getFecha() {
        return fecha;
    }

    /**
     * @param fecha
     *            the fecha to set
     */
    public void setFecha(Integer fecha) {
        this.fecha = fecha;
    }

    /**
     * @return the tecnico
     */
    public AsignacionesSPDTO getTecnico() {
        return tecnico;
    }

    /**
     * @param tecnico
     *            the tecnico to set
     */
    public void setTecnico(AsignacionesSPDTO tecnico) {
        this.tecnico = tecnico;
    }

    /**
     * @return the center
     */
    public String getCenter() {
        return center;
    }

    /**
     * @param center
     *            the center to set
     */
    public void setCenter(String center) {
        this.center = center;
    }

    /**
     * @return the ruta
     */
    public MapModel getRuta() {
        return ruta;
    }

    /**
     * @param ruta
     *            the ruta to set
     */
    public void setRuta(MapModel ruta) {
        this.ruta = ruta;
    }

    /**
     * @return the pintarMapa
     */
    public boolean isPintarMapa() {
        return pintarMapa;
    }

    /**
     * @param pintarMapa
     *            the pintarMapa to set
     */
    public void setPintarMapa(boolean pintarMapa) {
        this.pintarMapa = pintarMapa;
    }

    /**
     * @return the zoom
     */
    public int getZoom() {
        return zoom;
    }

    /**
     * @param zoom
     *            the zoom to set
     */
    public void setZoom(int zoom) {
        this.zoom = zoom;
    }

    /**
     * @return the marker
     */
    public Marker getMarker() {
        return marker;
    }

    /**
     * @param marker
     *            the marker to set
     */
    public void setMarker(Marker marker) {
        this.marker = marker;
    }

    public IParamGSBusiness getParamGSBusiness() {
        return paramGSBusiness;
    }

    public void setParamGSBusiness(IParamGSBusiness paramGSBusiness) {
        this.paramGSBusiness = paramGSBusiness;
    }

    public String getKeyMap() {
        return keyMap;
    }

    public void setKeyMap(String keyMap) {
        this.keyMap = keyMap;
    }
}
