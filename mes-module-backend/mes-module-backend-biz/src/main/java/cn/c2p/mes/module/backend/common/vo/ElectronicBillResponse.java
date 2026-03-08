package cn.c2p.mes.module.backend.common.vo;


import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;
import lombok.Setter;

import java.math.BigDecimal;
import java.util.List;

/**
 * @author A
 */
@Data
public class ElectronicBillResponse {

    private String code;
    private Data data;
    private String msg;

    @lombok.Data
    public static class Data {
        private int endRow;
        private boolean hasNextPage;
        private boolean hasPreviousPage;
        private boolean isFirstPage;
        private boolean isLastPage;
        private List<Item> list;

    }
    @lombok.Data
    public static class Item {
        private String accountName;
        private String bucketFileName;
        private String printInstanceNumber;
        private String settleBusinessReferenceCode;
        private BigDecimal transactionAmount;
        private String oppositeAccount;
        private String oppositeAccountName;
        private String oppositeOpeningBank;
        private Long transactionDate;
        private String checkCode;
        private String bankSerialNumber;
        @Setter
        private String bucketFileUrl;

        @JsonProperty("bucketFileUrl")
        public String getBucketFileUrl() {
            return bucketFileUrl;
        }

    }

}
