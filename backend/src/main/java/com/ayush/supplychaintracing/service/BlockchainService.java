package com.ayush.supplychaintracing.service;

import com.ayush.supplychaintracing.entity.*;
import com.ayush.supplychaintracing.repository.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.web3j.abi.DefaultFunctionReturnDecoder;
import org.web3j.abi.EventEncoder;
import org.web3j.abi.TypeReference;
import org.web3j.abi.datatypes.*;
import org.web3j.abi.datatypes.Event;
import org.web3j.protocol.Web3j;
import org.web3j.protocol.core.methods.request.EthFilter;
import org.web3j.protocol.core.methods.response.EthCall;
import org.web3j.protocol.core.methods.response.EthLog;
import org.web3j.protocol.core.methods.response.Log;
import org.web3j.protocol.core.DefaultBlockParameter;

import java.math.BigInteger;
import java.util.Arrays;
import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
public class BlockchainService {

    private final Web3j web3j;
    private final BatchRepository batchRepository;
    private final TransferRepository transferRepository;
    private final AuditRepository auditRepository;
    private final IndexStateRepository indexStateRepository;

    @Value("${app.contract-address}")
    private String contractAddress;

    private static final String LAST_BLOCK_KEY = "last_indexed_block";

    private static final Event BATCH_REGISTERED = new Event("BatchRegistered",
        Arrays.asList(
            new TypeReference<Address>(true) {},
            new TypeReference<Utf8String>(false) {},
            new TypeReference<Utf8String>(false) {},
            new TypeReference<Utf8String>(false) {}
        ));

    private static final Event BATCH_TRANSFERRED = new Event("BatchTransferred",
        Arrays.asList(
            new TypeReference<Address>(true) {},
            new TypeReference<Address>(true) {},
            new TypeReference<Utf8String>(false) {}
        ));

    private static final Event BATCH_DELIVERED = new Event("BatchDelivered",
        Arrays.asList(
            new TypeReference<Utf8String>(false) {},
            new TypeReference<Address>(true) {}
        ));

    private static final Event BATCH_RECALLED = new Event("BatchRecalled",
        Arrays.asList(
            new TypeReference<Utf8String>(false) {},
            new TypeReference<Address>(true) {}
        ));

    private static final Event AUDIT_SUBMITTED = new Event("AuditSubmitted",
        Arrays.asList(
            new TypeReference<Address>(true) {},
            new TypeReference<Utf8String>(false) {},
            new TypeReference<Bool>(false) {}
        ));

    @Scheduled(fixedDelay = 5000, initialDelay = 2000)
    public void pollEvents() {
        try {
            long lastBlock = indexStateRepository.findById(LAST_BLOCK_KEY)
                .map(IndexState::getValue)
                .orElse(0L);

            long currentBlock = web3j.ethBlockNumber().send().getBlockNumber().longValue();

            if (lastBlock >= currentBlock) {
                return;
            }

            log.info("Indexing blocks {} to {}", lastBlock + 1, currentBlock);

            processEvent(BATCH_REGISTERED, lastBlock + 1, currentBlock, this::handleBatchRegistered);
            processEvent(BATCH_TRANSFERRED, lastBlock + 1, currentBlock, this::handleBatchTransferred);
            processEvent(BATCH_DELIVERED, lastBlock + 1, currentBlock, this::handleBatchDelivered);
            processEvent(BATCH_RECALLED, lastBlock + 1, currentBlock, this::handleBatchRecalled);
            processEvent(AUDIT_SUBMITTED, lastBlock + 1, currentBlock, this::handleAuditSubmitted);

            indexStateRepository.save(IndexState.builder()
                .key(LAST_BLOCK_KEY)
                .value(currentBlock)
                .build());

            log.info("Indexing complete up to block {}", currentBlock);
        } catch (Exception e) {
            log.error("Error polling events", e);
        }
    }

    @FunctionalInterface
    private interface LogHandler {
        void handle(Log logEntry, List<Type<?>> indexed, List<Type<?>> nonIndexed);
    }

    @SuppressWarnings({"unchecked", "rawtypes"})
    private void processEvent(Event event, long fromBlock, long toBlock, LogHandler handler) {
        try {
            String eventSignature = EventEncoder.encode(event);

            EthFilter filter = new EthFilter(
                DefaultBlockParameter.valueOf(BigInteger.valueOf(fromBlock)),
                DefaultBlockParameter.valueOf(BigInteger.valueOf(toBlock)),
                contractAddress
            ).addOptionalTopics(eventSignature);

            EthLog ethLog = web3j.ethGetLogs(filter).send();

            for (EthLog.LogResult result : ethLog.getLogs()) {
                Log logEntry = (Log) result.get();
                List<String> topics = logEntry.getTopics();

                if (topics.isEmpty() || !topics.get(0).equals(eventSignature)) {
                    continue;
                }

                List indexedTypes = event.getIndexedParameters();
                List<Type<?>> indexedValues = new java.util.ArrayList<>();
                for (int i = 0; i < indexedTypes.size() && i + 1 < topics.size(); i++) {
                    java.util.List singleType = java.util.Arrays.asList(indexedTypes.get(i));
                    List<Type<?>> decoded = (List<Type<?>>) (List) DefaultFunctionReturnDecoder.decode(
                        topics.get(i + 1), singleType);
                    if (!decoded.isEmpty()) {
                        indexedValues.add(decoded.get(0));
                    }
                }

                List nonIndexedTypes = event.getNonIndexedParameters();
                List<Type<?>> nonIndexedValues = (List<Type<?>>) (List) DefaultFunctionReturnDecoder.decode(
                    logEntry.getData(), nonIndexedTypes);

                handler.handle(logEntry, indexedValues, nonIndexedValues);
            }
        } catch (Exception e) {
            log.error("Error processing event {}", event.getName(), e);
        }
    }

    private void handleBatchRegistered(Log logEntry, List<Type<?>> indexed, List<Type<?>> nonIndexed) {
        String manufacturer = (String) indexed.get(0).getValue();
        String batchId = (String) nonIndexed.get(0).getValue();
        String drugName = (String) nonIndexed.get(1).getValue();
        String ipfsCID = (String) nonIndexed.get(2).getValue();

        if (batchRepository.existsByBatchId(batchId)) {
            return;
        }

        batchRepository.save(BatchEntity.builder()
            .batchId(batchId)
            .drugName(drugName)
            .ipfsCID(ipfsCID)
            .manufacturer(manufacturer)
            .currentOwner(manufacturer)
            .status(0)
            .isAudited(false)
            .isCompliant(false)
            .blockNumber(logEntry.getBlockNumber().longValue())
            .txHash(logEntry.getTransactionHash())
            .build());

        log.info("Indexed BatchRegistered: {}", batchId);
    }

    private void handleBatchTransferred(Log logEntry, List<Type<?>> indexed, List<Type<?>> nonIndexed) {
        String from = (String) indexed.get(0).getValue();
        String to = (String) indexed.get(1).getValue();
        String batchId = (String) nonIndexed.get(0).getValue();

        transferRepository.save(TransferEntity.builder()
            .batchId(batchId)
            .fromAddress(from)
            .toAddress(to)
            .timestamp(fetchBlockTimestamp(logEntry.getBlockNumber()))
            .blockNumber(logEntry.getBlockNumber().longValue())
            .txHash(logEntry.getTransactionHash())
            .build());

        batchRepository.findByBatchId(batchId).ifPresent(batch -> {
            batch.setCurrentOwner(to);
            batch.setStatus(1);
            batchRepository.save(batch);
        });

        log.info("Indexed BatchTransferred: {} {} -> {}", batchId, from, to);
    }

    private void handleBatchDelivered(Log logEntry, List<Type<?>> indexed, List<Type<?>> nonIndexed) {
        String batchId = (String) nonIndexed.get(0).getValue();

        batchRepository.findByBatchId(batchId).ifPresent(batch -> {
            batch.setStatus(2);
            batchRepository.save(batch);
        });

        log.info("Indexed BatchDelivered: {}", batchId);
    }

    private void handleBatchRecalled(Log logEntry, List<Type<?>> indexed, List<Type<?>> nonIndexed) {
        String batchId = (String) nonIndexed.get(0).getValue();

        batchRepository.findByBatchId(batchId).ifPresent(batch -> {
            batch.setStatus(3);
            batchRepository.save(batch);
        });

        log.info("Indexed BatchRecalled: {}", batchId);
    }

    private void handleAuditSubmitted(Log logEntry, List<Type<?>> indexed, List<Type<?>> nonIndexed) {
        String auditor = (String) indexed.get(0).getValue();
        String batchId = (String) nonIndexed.get(0).getValue();
        Boolean isCompliant = (Boolean) nonIndexed.get(1).getValue();

        auditRepository.save(AuditEntity.builder()
            .batchId(batchId)
            .auditor(auditor)
            .isCompliant(isCompliant)
            .timestamp(fetchBlockTimestamp(logEntry.getBlockNumber()))
            .blockNumber(logEntry.getBlockNumber().longValue())
            .txHash(logEntry.getTransactionHash())
            .build());

        batchRepository.findByBatchId(batchId).ifPresent(batch -> {
            batch.setIsAudited(true);
            batch.setIsCompliant(isCompliant);
            batchRepository.save(batch);
        });

        log.info("Indexed AuditSubmitted: {} compliant={}", batchId, isCompliant);
    }

    private long fetchBlockTimestamp(BigInteger blockNumber) {
        try {
            return web3j.ethGetBlockByNumber(
                org.web3j.protocol.core.DefaultBlockParameter.valueOf(blockNumber), false
            ).send().getBlock().getTimestamp().longValue();
        } catch (Exception e) {
            log.warn("Could not fetch block timestamp for {}: {}", blockNumber, e.getMessage());
            return System.currentTimeMillis() / 1000;
        }
    }
}
