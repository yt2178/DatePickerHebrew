package com.yt.hebrew;

import org.junit.Test;
import static org.junit.Assert.*;

import com.kosherjava.zmanim.util.GeoLocation;
import java.util.Date;
import java.util.TimeZone;

public class ZmanimUtilTest {

    @Test
    public void testInitialization() {
        GeoLocation location = new GeoLocation("New York", 40.669, -73.943, TimeZone.getTimeZone("America/New_York"));
        ZmanimUtil zmanimUtil = new ZmanimUtil(location);
        assertNotNull("ZmanimUtil should be initialized", zmanimUtil);
    }

    @Test
    public void testGetSunrise() {
        GeoLocation location = new GeoLocation("New York", 40.669, -73.943, TimeZone.getTimeZone("America/New_York"));
        ZmanimUtil zmanimUtil = new ZmanimUtil(location);

        Date sunrise = zmanimUtil.getSunrise();
        assertNotNull("Sunrise date should not be null", sunrise);
    }

    @Test
    public void testGetSunset() {
        GeoLocation location = new GeoLocation("New York", 40.669, -73.943, TimeZone.getTimeZone("America/New_York"));
        ZmanimUtil zmanimUtil = new ZmanimUtil(location);

        Date sunset = zmanimUtil.getSunset();
        assertNotNull("Sunset date should not be null", sunset);
    }
}
