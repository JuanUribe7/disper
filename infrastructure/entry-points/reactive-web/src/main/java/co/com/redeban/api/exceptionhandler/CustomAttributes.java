package co.com.redeban.api.exceptionhandler;

import co.com.redeban.usecase.disburser.exception.CustomException;
import org.springframework.boot.web.error.ErrorAttributeOptions;
import org.springframework.boot.web.reactive.error.DefaultErrorAttributes;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.server.ServerRequest;

import java.util.HashMap;
import java.util.Map;

@Component
public class CustomAttributes extends DefaultErrorAttributes {

  @Override
  public Map<String, Object> getErrorAttributes(ServerRequest request, ErrorAttributeOptions options) {
    Map<String, Object> errorAttributes = new HashMap<>();
    Throwable throwable = super.getError(request);
    if(throwable instanceof CustomException customException) {
      errorAttributes.put("status", customException.getHttpStatus());
      errorAttributes.put("customStatusCode", customException.getCustomStatusCode());
      errorAttributes.put("message", customException.getMessage());
    } else {
      errorAttributes.put("status", 500);
      errorAttributes.put("customStatusCode", "INTERNAL_SERVER_ERROR");
      errorAttributes.put("message", "An unexpected error occurred");
    }
    return errorAttributes;
  }
}
