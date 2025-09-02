package co.com.redeban.dynamodb.mapper;


import co.com.redeban.dynamodb.entity.CreditorEntity;
import co.com.redeban.model.disbursementmessage.Creditor;
import lombok.experimental.UtilityClass;

@UtilityClass
public class CreditorMapper {

    public static CreditorEntity toEntity(Creditor creditor) {
        return new CreditorEntity(
                creditor.getAmount(),
                creditor.getKey(),
                creditor.getSerial(),
                creditor.getTaxRate(),
                creditor.getCurrency(),
                creditor.getTip()
        );
    }


}
