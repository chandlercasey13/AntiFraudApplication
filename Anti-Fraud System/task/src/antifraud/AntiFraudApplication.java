package antifraud;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.http.HttpStatus;

import java.util.Map;


@SpringBootApplication
public class AntiFraudApplication {

    public static void main(String[] args) {
        SpringApplication.run(AntiFraudApplication.class, args);
    }

    public static class TransactionRequest {
        private int amount;

        public int getAmount() {
            return amount;
        }

        public int setAmount(int amount) {
            this.amount = amount;
            return amount;
        }
    }

    enum TransactionResult {ALLOWED, MANUAL_PROCESSING, PROHIBITED}

    @RestController
    public class AmountController {
        private static final int ALLOWED_MAX = 200;
        private static final int MANUAL_MAX = 1500;

        public String TransactionStatus(TransactionRequest transactionRequest) {
            if (transactionRequest.getAmount() <= ALLOWED_MAX) {
                return TransactionResult.ALLOWED.toString();
            } else if (transactionRequest.getAmount() > ALLOWED_MAX && transactionRequest.getAmount() <= MANUAL_MAX) {
                return TransactionResult.MANUAL_PROCESSING.toString();
            } else {
                return TransactionResult.PROHIBITED.toString();
            }
        }

        public Boolean isValidTransaction(TransactionRequest transactionRequest) {
            Boolean isValid = transactionRequest.getAmount() > 0 ? true : false;
            return isValid;
        }

        @PostMapping("/api/antifraud/transaction")
        public ResponseEntity<Map> processTransaction(@RequestBody TransactionRequest transaction) {
            if (isValidTransaction(transaction)) {
                return ResponseEntity.status(HttpStatus.OK).body(Map.of("result", TransactionStatus(transaction)));
            }
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(Map.of("result", TransactionStatus(transaction)));
        }

    }


}