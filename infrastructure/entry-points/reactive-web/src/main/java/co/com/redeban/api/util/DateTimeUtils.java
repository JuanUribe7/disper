package co.com.redeban.api.util;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.TimeZone;
import lombok.experimental.UtilityClass;

@UtilityClass
public class DateTimeUtils {

  /**
   * Metodo que retorna la fecha actual en String segun el timezone
   * @return
   */
  public static String nowLocalIsoMillis(String timezone) {
    return LocalDateTime.now(TimeZone.getTimeZone(timezone).toZoneId())
        .format(DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm:ss.SSS"));
  }

}
