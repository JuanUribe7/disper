package co.com.redeban.api.exceptionhandler;

import co.com.redeban.usecase.disburser.exception.CustomException;
import co.com.redeban.usecase.disburser.util.Constants;
import org.springframework.boot.web.error.ErrorAttributeOptions;
import org.springframework.boot.web.reactive.error.DefaultErrorAttributes;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.server.ServerRequest;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;
import java.util.TimeZone;

@Component
public class CustomAttributes extends DefaultErrorAttributes {

  @Override
  public Map<String, Object> getErrorAttributes(ServerRequest request, ErrorAttributeOptions options) {
    Map<String, Object> errorAttributes = new HashMap<>();
    Throwable throwable = super.getError(request);
    if(throwable instanceof CustomException customException) {
      errorAttributes.put("status", customException.getHttpStatus());
      errorAttributes.put("responseCode", customException.getCustomStatusCode());
      errorAttributes.put("message", customException.getMessage());
    } else {
      errorAttributes.put("status", 500);
      errorAttributes.put("responseCode", "INTERNAL_SERVER_ERROR");
      errorAttributes.put("message", "An unexpected error occurred");
    }
    errorAttributes.put("timestamp", LocalDateTime.now(TimeZone.getTimeZone(Constants.TIMEZONE).toZoneId()).toString());
    return errorAttributes;
  }
}
