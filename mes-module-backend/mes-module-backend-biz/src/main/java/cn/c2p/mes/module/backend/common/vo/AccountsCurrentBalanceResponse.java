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
public class AccountsCurrentBalanceResponse {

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
        private String accountNo;
        private String accountName;
        @Setter
        private BigDecimal accountBalance;

        @JsonProperty("accountBalance")
        public BigDecimal getAccountBalance() {
            return accountBalance;
        }

    }

}
