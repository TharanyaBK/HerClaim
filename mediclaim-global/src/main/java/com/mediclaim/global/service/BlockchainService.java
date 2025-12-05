package com.mediclaim.global.service;

import org.web3j.crypto.RawTransaction;
import org.web3j.crypto.TransactionEncoder;
import org.web3j.utils.Numeric;
import org.web3j.protocol.core.DefaultBlockParameterName;
import org.web3j.utils.Convert;
import java.math.BigDecimal;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.web3j.crypto.Credentials;
import org.web3j.protocol.Web3j;
import org.web3j.protocol.http.HttpService;
import org.web3j.protocol.core.methods.response.EthSendTransaction;


import java.math.BigInteger;
import java.security.MessageDigest;

@Service
public class BlockchainService {

    private final Web3j web3j;
    private final Credentials credentials;

    public BlockchainService(@Value("${web3j.node}") String nodeUrl,
                             @Value("${web3j.private-key}") String privateKey) {
        this.web3j = Web3j.build(new HttpService(nodeUrl));
        this.credentials = Credentials.create(privateKey);
    }

    public String storeHash(String data) throws Exception {
        String hash = sha256(data);  // returns "0x..."

        BigInteger nonce = web3j.ethGetTransactionCount(
                credentials.getAddress(),
                DefaultBlockParameterName.PENDING
        ).send().getTransactionCount();
    // Get current network gas price (safer than hard-coding)
    BigInteger gasPrice = web3j.ethGasPrice().send().getGasPrice();
    BigInteger gasLimit = BigInteger.valueOf(100_000L);

    // Check account balance and compare with estimated tx cost
    BigInteger balance = web3j.ethGetBalance(credentials.getAddress(), DefaultBlockParameterName.LATEST)
        .send().getBalance();
    BigInteger txCost = gasPrice.multiply(gasLimit); // value is zero here

    if (balance.compareTo(txCost) < 0) {
        // human-friendly message with ETH amounts
        String balEth = Convert.fromWei(new BigDecimal(balance), Convert.Unit.ETHER).toPlainString();
        String reqEth = Convert.fromWei(new BigDecimal(txCost), Convert.Unit.ETHER).toPlainString();
        String msg = String.format("Blockchain error: insufficient funds for gas (address=%s): balance %s ETH, tx cost %s ETH, need additional %s ETH",
            credentials.getAddress(), balEth, reqEth,
            Convert.fromWei(new BigDecimal(txCost.subtract(balance)), Convert.Unit.ETHER).toPlainString());
        System.err.println(msg);
        throw new RuntimeException(msg);
    }

    RawTransaction rawTx = RawTransaction.createTransaction(
        nonce,
        gasPrice,
        gasLimit,         // gas limit
        null,             // to: null
        BigInteger.ZERO,  // value
        hash              // data
    );
        byte[] signed = TransactionEncoder.signMessage(rawTx, credentials);
        String hex = Numeric.toHexString(signed);

        EthSendTransaction response = web3j.ethSendRawTransaction(hex).send();

        if (response.hasError()) {
            String err = response.getError().getMessage();
            System.err.println("TX FAILED: " + err);
            throw new RuntimeException("Blockchain error: " + err);
        }

        String txHash = response.getTransactionHash();
        if (txHash == null || txHash.isEmpty()) {
            throw new RuntimeException("TX hash is null");
        }

        System.out.println("TX SUCCESS: " + txHash);
        return txHash;
    }

    private String sha256(String input) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] hashBytes = digest.digest(input.getBytes("UTF-8"));
            StringBuilder hex = new StringBuilder();
            for (byte b : hashBytes) {
                String h = Integer.toHexString(0xff & b);
                if (h.length() == 1) hex.append('0');
                hex.append(h);
            }
            return "0x" + hex.toString();
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }
}
