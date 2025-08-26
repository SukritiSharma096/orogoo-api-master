package com.tuespotsolutions.models.phonepe;

import lombok.Data;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
public class PaymentStatusResponse {
        private boolean success;
        private String code;
        private String message;
        private Data data;

    @Getter
    @Setter
    @NoArgsConstructor
        public static class Data {
            private String merchantId;
            private String merchantTransactionId;
            private String transactionId;
            private int amount;
            private String state;
            private String responseCode;
            private PaymentInstrument paymentInstrument;

        @Getter
        @Setter
        @NoArgsConstructor
            public static class PaymentInstrument {
                private String type;
                private String utr;
                private String cardNetwork;
                private String accountType;
            }
        }
        }

